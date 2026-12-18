package com.zei3d.app

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class PrimitiveType { CUBE, PLANE, UV_SPHERE, CYLINDER }

data class Vec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f) {
    fun json() = JSONArray().put(x.toDouble()).put(y.toDouble()).put(z.toDouble())
    companion object { fun from(a: JSONArray?) = Vec3(a?.optDouble(0,0.0)?.toFloat() ?: 0f, a?.optDouble(1,0.0)?.toFloat() ?: 0f, a?.optDouble(2,0.0)?.toFloat() ?: 0f) }
}

data class SceneObject(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var type: PrimitiveType = PrimitiveType.CUBE,
    var location: Vec3 = Vec3(),
    var rotation: Vec3 = Vec3(),
    var scale: Vec3 = Vec3(1f,1f,1f),
    var visible: Boolean = true
) {
    fun deepCopy(newId: Boolean = false) = copy(
        id = if (newId) UUID.randomUUID().toString() else id,
        location = location.copy(), rotation = rotation.copy(), scale = scale.copy()
    )
    fun toJson() = JSONObject().put("id",id).put("name",name).put("type",type.name)
        .put("location",location.json()).put("rotation",rotation.json()).put("scale",scale.json()).put("visible",visible)
    companion object {
        fun fromJson(j: JSONObject) = SceneObject(
            id=j.optString("id",UUID.randomUUID().toString()),
            name=j.optString("name","Object"),
            type=runCatching { PrimitiveType.valueOf(j.optString("type","CUBE")) }.getOrDefault(PrimitiveType.CUBE),
            location=Vec3.from(j.optJSONArray("location")),
            rotation=Vec3.from(j.optJSONArray("rotation")),
            scale=Vec3.from(j.optJSONArray("scale")).let { if(it == Vec3()) Vec3(1f,1f,1f) else it },
            visible=j.optBoolean("visible",true)
        )
    }
}

/** Thread-safe scene data model. Rendering and UI can observe immutable snapshots. */
class ZeiScene {
    private val objects = mutableListOf<SceneObject>()
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()
    private var transformTransaction = false
    var activeId: String? = null
        private set

    init { add(PrimitiveType.CUBE, "Cube", record = false) }

    @Synchronized fun snapshot() = objects.map { it.deepCopy() }
    @Synchronized fun active() = objects.firstOrNull { it.id == activeId }?.deepCopy()
    @Synchronized fun select(id: String?) { activeId = if(objects.any { it.id == id }) id else null }
    @Synchronized fun find(id: String): SceneObject? = objects.firstOrNull { it.id == id }?.deepCopy()
    @Synchronized fun renameActive(newName: String): Boolean {
        val name = newName.trim()
        if (name.isEmpty()) return false
        val target = objects.firstOrNull { it.id == activeId } ?: return false
        checkpoint(); target.name = name; return true
    }
    @Synchronized fun setVisibility(id: String, visible: Boolean): Boolean {
        val target = objects.firstOrNull { it.id == id } ?: return false
        if (target.visible == visible) return true
        checkpoint(); target.visible = visible; return true
    }
    @Synchronized fun clear() {
        if (objects.isEmpty()) return
        checkpoint(); objects.clear(); activeId = null
    }

    @Synchronized fun add(type: PrimitiveType, name: String = type.name.lowercase().replaceFirstChar { it.uppercase() }, record: Boolean = true): SceneObject {
        if(record) checkpoint()
        val o=SceneObject(name=name,type=type)
        objects.add(o); activeId=o.id
        return o.deepCopy()
    }

    @Synchronized fun deleteActive(): Boolean {
        val index=objects.indexOfFirst { it.id==activeId }
        if(index<0) return false
        checkpoint(); objects.removeAt(index); activeId=objects.getOrNull((index-1).coerceAtLeast(0))?.id
        return true
    }

    @Synchronized fun duplicateActive(): SceneObject? {
        val source=objects.firstOrNull { it.id==activeId } ?: return null
        checkpoint()
        val copy=source.deepCopy(newId=true).also { it.name=source.name+" Copy"; it.location.x+=1.5f }
        objects.add(copy); activeId=copy.id
        return copy.deepCopy()
    }

    @Synchronized fun updateActive(transform: (SceneObject)->Unit): Boolean {
        val target=objects.firstOrNull { it.id==activeId } ?: return false
        checkpoint(); transform(target); return true
    }

    @Synchronized fun updateObject(id: String, transform: (SceneObject)->Unit): Boolean {
        val target = objects.firstOrNull { it.id == id } ?: return false
        checkpoint(); transform(target); return true
    }

    @Synchronized fun beginTransform() {
        if (transformTransaction) return
        checkpoint()
        transformTransaction = true
    }
    @Synchronized fun endTransform() { transformTransaction = false }
    @Synchronized fun updateObjectTransient(id: String, transform: (SceneObject)->Unit): Boolean {
        val target = objects.firstOrNull { it.id == id } ?: return false
        transform(target)
        return true
    }
    @Synchronized fun knifeSplitActive(axis: String): Boolean {
        val source = objects.firstOrNull { it.id == activeId } ?: return false
        if (source.type == PrimitiveType.PLANE) return false
        if (axis !in listOf("X", "Y", "Z")) return false
        checkpoint()
        val first = source.deepCopy()
        val second = source.deepCopy(newId = true)
        when (axis) {
            "X" -> { first.scale.x *= .5f; second.scale.x *= .5f; first.location.x -= .5f; second.location.x += .5f }
            "Y" -> { first.scale.y *= .5f; second.scale.y *= .5f; first.location.y -= .5f; second.location.y += .5f }
            "Z" -> { first.scale.z *= .5f; second.scale.z *= .5f; first.location.z -= .5f; second.location.z += .5f }
        }
        first.name = source.name + " Cut A"
        second.name = source.name + " Cut B"
        val index = objects.indexOfFirst { it.id == source.id }
        objects[index] = first
        objects.add(index + 1, second)
        activeId = second.id
        return true
    }

    @Synchronized fun undo(): Boolean {
        transformTransaction = false
        if(undoStack.isEmpty()) return false
        redoStack.addLast(serialize())
        restore(undoStack.removeLast()); return true
    }
    @Synchronized fun redo(): Boolean {
        transformTransaction = false
        if(redoStack.isEmpty()) return false
        undoStack.addLast(serialize())
        restore(redoStack.removeLast()); return true
    }
    @Synchronized fun serialize(): String = JSONObject().put("format","zei3d-scene").put("version",1)
        .put("activeId",activeId).put("objects",JSONArray().also { a -> objects.forEach { a.put(it.toJson()) } }).toString()

    @Synchronized fun load(json: String) { transformTransaction = false; restore(json); undoStack.clear(); redoStack.clear() }

    private fun checkpoint() {
        if (transformTransaction) return
        undoStack.addLast(serialize())
        if(undoStack.size>60) undoStack.removeFirst()
        redoStack.clear()
    }
    private fun restore(json: String) {
        val root=JSONObject(json)
        require(root.optString("format")=="zei3d-scene") { "Not a Zei3D scene file" }
        val arr=root.optJSONArray("objects") ?: throw IllegalArgumentException("Project has no object list")
        val restored=ArrayList<SceneObject>(arr.length())
        for(i in 0 until arr.length()) restored.add(SceneObject.fromJson(arr.getJSONObject(i)))
        val restoredActive=root.optString("activeId").takeIf { id -> restored.any { it.id==id } }
        objects.clear()
        objects.addAll(restored)
        activeId=restoredActive
    }
}
