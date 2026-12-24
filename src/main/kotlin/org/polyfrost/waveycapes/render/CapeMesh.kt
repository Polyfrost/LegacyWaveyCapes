package org.polyfrost.waveycapes.render

import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
import org.lwjgl.opengl.GL11
import org.polyfrost.waveycapes.WaveyCapes.CAPE_PARTS
import kotlin.math.sqrt

class CapeMesh {
    private val vertices = FloatArray(4 * VERTEX_SIZE)
    private val smoothData = IntArray((CAPE_PARTS * 4 + 2) * QUAD_INTS)
    private val flatData = IntArray(CAPE_PARTS * 6 * QUAD_INTS)
    private var top = FloatArray(4 * 3)
    private var bottom = FloatArray(4 * 3)
    private var data = flatData
    private var cursor = 0

    fun draw(poses: Array<Pose>, smooth: Boolean) {
        data = if (smooth) smoothData else flatData
        cursor = 0

        for (part in 0 until CAPE_PARTS) {
            val pose = poses[part]
            if (smooth && part > 0) {
                // A smooth part starts exactly where the previous one ended.
                val previous = top
                top = bottom
                bottom = previous
            } else {
                transformRing(top, pose, part)
                if (smooth) {
                    // Drawn after the sides, but only the first part still has this ring.
                    cursor = CAPE_PARTS * 4 * QUAD_INTS
                    topCap(0)
                    cursor = 0
                }
            }
            transformRing(bottom, pose, part + 1)

            val vTop = (part + 1) * PIXEL_V
            sides(vTop, vTop + PIXEL_V)

            if (!smooth) {
                topCap(part)
                bottomCap(part)
            }
        }

        if (smooth) {
            cursor += QUAD_INTS
            bottomCap(0)
        }

        val tessellator = Tesselator.getInstance()
        val builder = tessellator.buffer
        builder.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_NORMAL)
        builder.vertices(data)
        tessellator.end()
    }

    private fun sides(vTop: Float, vBottom: Float) {
        side(LEFT_BACK, LEFT_FRONT, 1 * PIXEL_U, 0 * PIXEL_U, vTop, vBottom)
        side(RIGHT_FRONT, RIGHT_BACK, 12 * PIXEL_U, 11 * PIXEL_U, vTop, vBottom)
        side(RIGHT_BACK, LEFT_BACK, 11 * PIXEL_U, 1 * PIXEL_U, vTop, vBottom)
        side(LEFT_FRONT, RIGHT_FRONT, 22 * PIXEL_U, 12 * PIXEL_U, vTop, vBottom)
    }

    private fun side(first: Int, second: Int, uFirst: Float, uSecond: Float, vTop: Float, vBottom: Float) {
        corner(0, top, first, uFirst, vTop)
        corner(1, top, second, uSecond, vTop)
        corner(2, bottom, second, uSecond, vBottom)
        corner(3, bottom, first, uFirst, vBottom)
        emit()
    }

    private fun topCap(textureRow: Int) {
        val vMin = textureRow * PIXEL_V
        val vMax = vMin + PIXEL_V
        corner(0, top, RIGHT_FRONT, 11 * PIXEL_U, vMin)
        corner(1, top, LEFT_FRONT, 1 * PIXEL_U, vMin)
        corner(2, top, LEFT_BACK, 1 * PIXEL_U, vMax)
        corner(3, top, RIGHT_BACK, 11 * PIXEL_U, vMax)
        emit()
    }

    private fun bottomCap(textureRow: Int) {
        val vMin = textureRow * PIXEL_V
        val vMax = vMin + PIXEL_V
        corner(0, bottom, RIGHT_BACK, 21 * PIXEL_U, vMin)
        corner(1, bottom, LEFT_BACK, 11 * PIXEL_U, vMin)
        corner(2, bottom, LEFT_FRONT, 11 * PIXEL_U, vMax)
        corner(3, bottom, RIGHT_FRONT, 21 * PIXEL_U, vMax)
        emit()
    }

    private fun transformRing(ring: FloatArray, pose: Pose, level: Int) {
        val y = level * PART_HEIGHT
        transform(ring, LEFT_FRONT, pose, -HALF_WIDTH, y, 0f)
        transform(ring, RIGHT_FRONT, pose, HALF_WIDTH, y, 0f)
        transform(ring, LEFT_BACK, pose, -HALF_WIDTH, y, -DEPTH)
        transform(ring, RIGHT_BACK, pose, HALF_WIDTH, y, -DEPTH)
    }

    private fun transform(ring: FloatArray, point: Int, pose: Pose, x: Float, y: Float, z: Float) {
        ring[point] = pose.x(x, y, z)
        ring[point + 1] = pose.y(x, y, z)
        ring[point + 2] = pose.z(x, y, z)
    }

    private fun corner(index: Int, ring: FloatArray, point: Int, u: Float, v: Float) {
        val offset = index * VERTEX_SIZE
        vertices[offset] = ring[point]
        vertices[offset + 1] = ring[point + 1]
        vertices[offset + 2] = ring[point + 2]
        vertices[offset + 3] = u
        vertices[offset + 4] = v
    }

    private fun emit() {
        val ax = vertices[0] - vertices[VERTEX_SIZE]
        val ay = vertices[1] - vertices[VERTEX_SIZE + 1]
        val az = vertices[2] - vertices[VERTEX_SIZE + 2]
        val bx = vertices[2 * VERTEX_SIZE] - vertices[VERTEX_SIZE]
        val by = vertices[2 * VERTEX_SIZE + 1] - vertices[VERTEX_SIZE + 1]
        val bz = vertices[2 * VERTEX_SIZE + 2] - vertices[VERTEX_SIZE + 2]
        var nx = by * az - bz * ay
        var ny = bz * ax - bx * az
        var nz = bx * ay - by * ax
        val length = sqrt(nx * nx + ny * ny + nz * nz)
        if (length > 0f) {
            nx /= length
            ny /= length
            nz /= length
        }

        val normal = packNormal(nx) or (packNormal(ny) shl 8) or (packNormal(nz) shl 16)
        for (vertex in 0..3) {
            val offset = vertex * VERTEX_SIZE
            data[cursor] = vertices[offset].toRawBits()
            data[cursor + 1] = vertices[offset + 1].toRawBits()
            data[cursor + 2] = vertices[offset + 2].toRawBits()
            data[cursor + 3] = vertices[offset + 3].toRawBits()
            data[cursor + 4] = vertices[offset + 4].toRawBits()
            data[cursor + 5] = normal
            cursor += VERTEX_INTS
        }
    }

    private fun packNormal(value: Float) = (value * 127f).toInt().toByte().toInt() and 0xFF

    private companion object {
        const val VERTEX_SIZE = 5

        const val VERTEX_INTS = 6
        const val QUAD_INTS = 4 * VERTEX_INTS

        const val LEFT_FRONT = 0
        const val RIGHT_FRONT = 3
        const val LEFT_BACK = 6
        const val RIGHT_BACK = 9

        const val HALF_WIDTH = 5f / 16f
        const val DEPTH = 1f / 16f
        const val PART_HEIGHT = 1f / CAPE_PARTS
        const val PIXEL_U = 1f / 64f
        const val PIXEL_V = 1f / 32f
    }
}
