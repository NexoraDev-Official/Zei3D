package com.zei3d.app

import kotlin.math.*

private data class ExportMesh(val vertices:List<FloatArray>,val faces:List<IntArray>)
private fun primitiveMesh(o:SceneObject):ExportMesh {
    val v=mutableListOf<FloatArray>();val f=mutableListOf<IntArray>()
    when(o.type){
        PrimitiveType.CUBE->{
            v.addAll(listOf(floatArrayOf(-1f,-1f,-1f),floatArrayOf(1f,-1f,-1f),floatArrayOf(1f,1f,-1f),floatArrayOf(-1f,1f,-1f),floatArrayOf(-1f,-1f,1f),floatArrayOf(1f,-1f,1f),floatArrayOf(1f,1f,1f),floatArrayOf(-1f,1f,1f)))
            f.addAll(listOf(intArrayOf(0,2,1),intArrayOf(0,3,2),intArrayOf(4,5,6),intArrayOf(4,6,7),intArrayOf(0,1,5),intArrayOf(0,5,4),intArrayOf(2,3,7),intArrayOf(2,7,6),intArrayOf(0,4,7),intArrayOf(0,7,3),intArrayOf(1,2,6),intArrayOf(1,6,5)))
        }
        PrimitiveType.PLANE->{
            v.addAll(listOf(floatArrayOf(-1f,0f,-1f),floatArrayOf(1f,0f,-1f),floatArrayOf(1f,0f,1f),floatArrayOf(-1f,0f,1f)))
            f.addAll(listOf(intArrayOf(0,1,2),intArrayOf(0,2,3)))
        }
        PrimitiveType.UV_SPHERE->{
            val rings=16;val seg=24
            for(y in 0..rings){val p=PI*y/rings;for(x in 0..seg){val t=2*PI*x/seg;v.add(floatArrayOf((sin(p)*cos(t)).toFloat(),cos(p).toFloat(),(sin(p)*sin(t)).toFloat()))}}
            for(y in 0 until rings)for(x in 0 until seg){val a=y*(seg+1)+x;val b=a+seg+1;f.add(intArrayOf(a,b,a+1));f.add(intArrayOf(a+1,b,b+1))}
        }
        PrimitiveType.CYLINDER->{
            val seg=32
            for(y in 0..1)for(x in 0 until seg){val t=2*PI*x/seg;v.add(floatArrayOf(cos(t).toFloat(),if(y==0)-1f else 1f,sin(t).toFloat()))}
            for(x in 0 until seg){val n=(x+1)%seg;f.add(intArrayOf(x,n,seg+n));f.add(intArrayOf(x,seg+n,seg+x))}
            val bottom=v.size;v.add(floatArrayOf(0f,-1f,0f));val top=v.size;v.add(floatArrayOf(0f,1f,0f))
            for(x in 0 until seg){val n=(x+1)%seg;f.add(intArrayOf(bottom,n,x));f.add(intArrayOf(top,seg+x,seg+n))}
        }
    }
    o.editableMesh?.let { edited ->
        v.clear(); f.clear()
        edited.vertices.forEach { p -> v.add(floatArrayOf(p.position.x,p.position.y,p.position.z)) }
        edited.faces.forEach { face ->
            val ids=face.vertices.filter { it in v.indices }
            for(i in 1 until ids.size-1) f.add(intArrayOf(ids[0],ids[i],ids[i+1]))
        }
    }
    val rx=Math.toRadians(o.rotation.x.toDouble());val ry=Math.toRadians(o.rotation.y.toDouble());val rz=Math.toRadians(o.rotation.z.toDouble())
    val transformed=v.map { p ->
        val x=p[0]*o.scale.x;val y=p[1]*o.scale.y;val z=p[2]*o.scale.z
        val y1=y*cos(rx)-z*sin(rx);val z1=y*sin(rx)+z*cos(rx)
        val x2=x*cos(ry)+z1*sin(ry);val z2=-x*sin(ry)+z1*cos(ry)
        val x3=x2*cos(rz)-y1*sin(rz);val y3=x2*sin(rz)+y1*cos(rz)
        floatArrayOf((x3+o.location.x).toFloat(),(y3+o.location.y).toFloat(),(z2+o.location.z).toFloat())
    }
    return ExportMesh(transformed,f)
}
fun exportObj(objects:List<SceneObject>):String {
    val out=StringBuilder("# Zei3D Wavefront OBJ\n");var offset=1
    objects.filter{it.visible}.forEach{o->val m=primitiveMesh(o);out.append("o ").append(o.name.replace(Regex("[^A-Za-z0-9_ -]"),"_")).append('\n');m.vertices.forEach{out.append("v ").append(it[0]).append(' ').append(it[1]).append(' ').append(it[2]).append('\n')};m.faces.forEach{f->out.append("f ").append(f.joinToString(" "){(it+offset).toString()}).append('\n')};offset+=m.vertices.size}
    return out.toString()
}
fun exportStl(objects:List<SceneObject>):String {
    val out=StringBuilder("solid Zei3D\n")
    objects.filter{it.visible}.forEach{o->val m=primitiveMesh(o);m.faces.forEach{f->val a=m.vertices[f[0]];val b=m.vertices[f[1]];val c=m.vertices[f[2]];val ux=b[0]-a[0];val uy=b[1]-a[1];val uz=b[2]-a[2];val vx=c[0]-a[0];val vy=c[1]-a[1];val vz=c[2]-a[2];var nx=uy*vz-uz*vy;var ny=uz*vx-ux*vz;var nz=ux*vy-uy*vx;val len=sqrt(nx*nx+ny*ny+nz*nz).coerceAtLeast(1e-8f);nx/=len;ny/=len;nz/=len;out.append(" facet normal $nx $ny $nz\n  outer loop\n");listOf(a,b,c).forEach{out.append("   vertex ${it[0]} ${it[1]} ${it[2]}\n")};out.append("  endloop\n endfacet\n")}}
    return out.append("endsolid Zei3D\n").toString()
}
fun exportPly(objects:List<SceneObject>):String {
    val meshes=objects.filter{it.visible}.map{primitiveMesh(it)};val count=meshes.sumOf{it.vertices.size};val faces=meshes.sumOf{it.faces.size}
    val out=StringBuilder("ply\nformat ascii 1.0\nelement vertex $count\nproperty float x\nproperty float y\nproperty float z\nelement face $faces\nproperty list uchar int vertex_indices\nend_header\n")
    meshes.forEach{m->m.vertices.forEach{out.append("${it[0]} ${it[1]} ${it[2]}\n")}}
    var offset=0;meshes.forEach{m->m.faces.forEach{f->out.append(f.size).append(' ').append(f.joinToString(" "){(it+offset).toString()}).append('\n')};offset+=m.vertices.size}
    return out.toString()
}
private fun xmlEscape(s:String)=s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;")
fun exportRobloxModel(objects:List<SceneObject>):String {
    val out=StringBuilder("""<?xml version="1.0" encoding="utf-8"?>
<roblox version="4">
<Item class="Model" referent="RBX0"><Properties><string name="Name">Zei3D Model</string></Properties>
""")
    objects.filter{it.visible}.forEachIndexed{i,o->
        val sx=(o.scale.x*2f).coerceAtLeast(.05f);val sy=(o.scale.y*2f).coerceAtLeast(.05f);val sz=(o.scale.z*2f).coerceAtLeast(.05f)
        val rx=Math.toRadians(o.rotation.x.toDouble());val ry=Math.toRadians(o.rotation.y.toDouble());val rz=Math.toRadians(o.rotation.z.toDouble())
        val c1=cos(ry)*cos(rz);val c2=cos(ry)*sin(rz);val c3=-sin(ry)
        val c4=sin(rx)*sin(ry)*cos(rz)-cos(rx)*sin(rz);val c5=sin(rx)*sin(ry)*sin(rz)+cos(rx)*cos(rz);val c6=sin(rx)*cos(ry)
        val c7=cos(rx)*sin(ry)*cos(rz)+sin(rx)*sin(rz);val c8=cos(rx)*sin(ry)*sin(rz)-sin(rx)*cos(rz);val c9=cos(rx)*cos(ry)
        val shape=when(o.type){PrimitiveType.UV_SPHERE->0;PrimitiveType.CYLINDER->2;else->1}
        val ySize=if(o.type==PrimitiveType.PLANE)0.05f else sy
        out.append("""<Item class="Part" referent="RBX_PART_$i"><Properties>
<string name="Name">${xmlEscape(o.name)}</string><bool name="Anchored">true</bool><bool name="CanCollide">true</bool><token name="Shape">$shape</token>
<Vector3 name="Size"><X>$sx</X><Y>$ySize</Y><Z>$sz</Z></Vector3>
<CoordinateFrame name="CFrame"><X>${o.location.x}</X><Y>${o.location.y}</Y><Z>${o.location.z}</Z><R00>$c1</R00><R01>$c2</R01><R02>$c3</R02><R10>$c4</R10><R11>$c5</R11><R12>$c6</R12><R20>$c7</R20><R21>$c8</R21><R22>$c9</R22></CoordinateFrame>
<Color3 name="Color3"><R>0.72</R><G>0.74</G><B>0.78</B></Color3><float name="Transparency">0</float>
</Properties></Item>
""")
    }
    return out.append("</Item></roblox>\n").toString()
}
