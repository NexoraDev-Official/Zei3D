package com.zei3d.app

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import kotlin.math.max
import kotlin.math.min

class ZeiViewport(context: Context) : GLSurfaceView(context) {
    private val sceneRenderer = SceneRenderer()
    private var lastX = 0f
    private var lastY = 0f
    private var lastDistance = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(sceneRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
        setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { lastX = event.x; lastY = event.y; true }
                MotionEvent.ACTION_POINTER_DOWN -> { lastDistance = spacing(event); true }
                MotionEvent.ACTION_MOVE -> {
                    if (event.pointerCount >= 2) {
                        val distance = spacing(event)
                        if (lastDistance > 0f && distance > 0f) sceneRenderer.zoomBy((lastDistance - distance) * 0.012f)
                        lastDistance = distance
                    } else {
                        sceneRenderer.orbitBy((event.x - lastX) * 0.45f, (event.y - lastY) * 0.45f)
                    }
                    lastX = event.x; lastY = event.y; true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> { lastDistance = 0f; true }
                else -> true
            }
        }
    }

    private fun spacing(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f
        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    fun setObjectTransform(x: Float, y: Float, z: Float, rx: Float, ry: Float, rz: Float, sx: Float, sy: Float, sz: Float) {
        queueEvent { sceneRenderer.setObjectTransform(x, y, z, rx, ry, rz, sx, sy, sz) }
    }

    fun resetView() { queueEvent { sceneRenderer.resetView() } }
}

private class SceneRenderer : GLSurfaceView.Renderer {
    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var mvpHandle = 0
    private var cubeVertices = FloatArray(0)
    private var cubeIndices = IntArray(0)
    private var gridVertices = FloatArray(0)
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val vp = FloatArray(16)
    private val mvp = FloatArray(16)
    private val translation = FloatArray(3)
    private val rotation = FloatArray(3)
    private val scale = floatArrayOf(1f, 1f, 1f)
    @Volatile private var yaw = 35f
    @Volatile private var pitch = 24f
    @Volatile private var distance = 7f
    private var width = 1
    private var height = 1

    override fun onSurfaceCreated(gl: javax.microedition.khronos.opengles.GL10?, config: javax.microedition.khronos.egl.EGLConfig?) {
        GLES20.glClearColor(0.22f, 0.22f, 0.22f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        val vs = compile(GLES20.GL_VERTEX_SHADER, "attribute vec3 aPosition; uniform mat4 uMvp; void main(){ gl_Position=uMvp*vec4(aPosition,1.0); }")
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }")
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs); GLES20.glAttachShader(program, fs); GLES20.glLinkProgram(program)
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        cubeVertices = runCatching { NativeBridge.getCubeVertices(2f) }.getOrDefault(floatArrayOf(
            -1f,-1f,-1f, 1f,-1f,-1f, 1f,1f,-1f, -1f,1f,-1f, -1f,-1f,1f, 1f,-1f,1f, 1f,1f,1f, -1f,1f,1f))
        cubeIndices = runCatching { NativeBridge.getCubeTriangleIndices() }.getOrDefault(intArrayOf(
            0,2,1,0,3,2,4,5,6,4,6,7,0,1,5,0,5,4,2,3,7,2,7,6,0,4,7,0,7,3,1,2,6,1,6,5))
        val lines = ArrayList<Float>()
        for (i in -10..10) {
            lines.addAll(listOf(-10f,0f,i.toFloat(),10f,0f,i.toFloat()))
            lines.addAll(listOf(i.toFloat(),0f,-10f,i.toFloat(),0f,10f))
        }
        gridVertices = lines.toFloatArray()
    }

    private fun compile(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source); GLES20.glCompileShader(shader)
        return shader
    }

    override fun onSurfaceChanged(gl: javax.microedition.khronos.opengles.GL10?, w: Int, h: Int) {
        width = max(1, w); height = max(1, h)
        GLES20.glViewport(0, 0, width, height)
        Matrix.perspectiveM(projection, 0, 45f, width.toFloat() / height, 0.1f, 100f)
    }

    override fun onDrawFrame(gl: javax.microedition.khronos.opengles.GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setLookAtM(view, 0,
            (distance * kotlin.math.cos(Math.toRadians(yaw.toDouble())) * kotlin.math.cos(Math.toRadians(pitch.toDouble()))).toFloat(),
            (distance * kotlin.math.sin(Math.toRadians(pitch.toDouble()))).toFloat(),
            (distance * kotlin.math.sin(Math.toRadians(yaw.toDouble())) * kotlin.math.cos(Math.toRadians(pitch.toDouble()))).toFloat(),
            0f,0f,0f, 0f,1f,0f)
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, translation[0], translation[1], translation[2])
        Matrix.rotateM(model, 0, rotation[0], 1f, 0f, 0f)
        Matrix.rotateM(model, 0, rotation[1], 0f, 1f, 0f)
        Matrix.rotateM(model, 0, rotation[2], 0f, 0f, 1f)
        Matrix.scaleM(model, 0, scale[0], scale[1], scale[2])
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, vp, 0)
        GLES20.glEnableVertexAttribArray(positionHandle)
        drawLines(gridVertices, 0.39f,0.39f,0.39f,1f)
        drawLines(floatArrayOf(-10f,0f,0f,10f,0f,0f), 0.85f,0.22f,0.20f,1f)
        drawLines(floatArrayOf(0f,0f,-10f,0f,0f,10f), 0.20f,0.55f,0.30f,1f)
        drawLines(floatArrayOf(0f,-10f,0f,0f,10f,0f), 0.20f,0.42f,0.95f,1f)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
        drawCube()
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun drawLines(data: FloatArray, r: Float, g: Float, b: Float, a: Float) {
        val buffer = java.nio.ByteBuffer.allocateDirect(data.size * 4).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer()
        buffer.put(data).position(0)
        GLES20.glUniform4f(colorHandle,r,g,b,a)
        GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,0,buffer)
        GLES20.glDrawArrays(GLES20.GL_LINES,0,data.size/3)
    }

    private fun drawCube() {
        val vertices = java.nio.ByteBuffer.allocateDirect(cubeVertices.size * 4).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer()
        vertices.put(cubeVertices).position(0)
        val indices = java.nio.ByteBuffer.allocateDirect(cubeIndices.size * 2).order(java.nio.ByteOrder.nativeOrder()).asShortBuffer()
        cubeIndices.forEach { indices.put(it.toShort()) }; indices.position(0)
        GLES20.glUniform4f(colorHandle,0.78f,0.79f,0.81f,1f)
        GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,0,vertices)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES,cubeIndices.size,GLES20.GL_UNSIGNED_SHORT,indices)
    }

    fun setObjectTransform(x: Float,y: Float,z: Float,rx: Float,ry: Float,rz: Float,sx: Float,sy: Float,sz: Float) {
        translation[0]=x; translation[1]=y; translation[2]=z
        rotation[0]=rx; rotation[1]=ry; rotation[2]=rz
        scale[0]=sx.coerceAtLeast(0.01f); scale[1]=sy.coerceAtLeast(0.01f); scale[2]=sz.coerceAtLeast(0.01f)
    }
    fun resetView() { yaw=35f; pitch=24f; distance=7f }
    fun orbitBy(dx: Float,dy: Float) { yaw=(yaw+dx)%360f; pitch=min(85f,max(-85f,pitch+dy)) }
    fun zoomBy(amount: Float) { distance=min(20f,max(3f,distance+amount)) }
}
