package org.polyfrost.waveycapes.render

import net.minecraft.block.material.Material
import net.minecraft.client.network.AbstractClientPlayerEntity
import net.minecraft.item.ArmorItem
import net.minecraft.util.math.MathHelper
import org.polyfrost.waveycapes.WaveyCapes.CAPE_PARTS
import org.polyfrost.waveycapes.WindMode
import org.polyfrost.waveycapes.config.WaveyCapesConfig
import org.polyfrost.waveycapes.sim.CapeSimulation
import kotlin.math.atan2
import kotlin.math.sin

class CapePoses {
    val poses: Array<Pose> = Array(CAPE_PARTS) { Pose() }

    private var windPhase = 0.0
    private var windy = false
    private var sneaking = false
    private var sneakDrop = SNEAK_DROP
    private var chestplate = false

    private val lerpedX = FloatArray(CAPE_PARTS)
    private val lerpedY = FloatArray(CAPE_PARTS)
    private val lerpedZ = FloatArray(CAPE_PARTS)
    private val windSwings = FloatArray(CAPE_PARTS)
    private var windSwingsPhase = Double.NaN

    fun build(player: AbstractClientPlayerEntity, simulation: CapeSimulation?, delta: Float, bodyDropped: Boolean) {
        val underwater = player.isSubmergedIn(Material.WATER)
        windy = WaveyCapesConfig.windMode.get() == WindMode.WAVES
        windPhase = (System.currentTimeMillis() / (if (underwater) 9 else 3) % 360).toDouble()
        sneaking = player.isSneaking
        sneakDrop = if (bodyDropped) SNEAK_DROP else SNEAK_DROP - BODY_SNEAK_DROP
        chestplate = player.getArmorSlot(CHEST_ARMOR_SLOT)?.item is ArmorItem
        if (windy) updateWindSwings()

        if (simulation == null) vanilla(player, delta) else simulated(simulation, delta)
    }

    private fun anchor(pose: Pose) {
        pose.identity()
        if (chestplate) pose.translate(0f, CHESTPLATE_LIFT, if (sneaking) SNEAK_CHESTPLATE_PUSH else CHESTPLATE_PUSH)
        pose.translate(0f, 0f, SHOULDER_OFFSET)
        if (sneaking) pose.translate(0f, sneakDrop, 0f)
    }

    private fun vanilla(player: AbstractClientPlayerEntity, delta: Float) {
        val dx = lerp(player.capeX, player.prevCapeX, delta) - lerp(player.prevX, player.x, delta)
        val dy = lerp(player.capeY, player.prevCapeY, delta) - lerp(player.prevY, player.y, delta)
        val dz = lerp(player.capeZ, player.prevCapeZ, delta) - lerp(player.prevZ, player.z, delta)

        val bodyYaw = player.prevBodyYaw + (player.bodyYaw - player.prevBodyYaw) * delta
        val forward = MathHelper.sin(bodyYaw * RADIANS_PER_DEGREE).toDouble()
        val sideways = -MathHelper.cos(bodyYaw * RADIANS_PER_DEGREE).toDouble()

        val swing = ((dx * forward + dz * sideways) * 100.0).toFloat()
        val lean = MathHelper.clamp(((dx * sideways - dz * forward) * 100.0).toFloat(), -20f, 20f)

        var height = MathHelper.clamp((dy * 10.0).toFloat(), -6f, 32f)
        val bob = lerp(player.prevStrideDistance, player.strideDistance, delta)
        val walked = lerp(player.prevHorizontalSpeed, player.horizontalSpeed, delta)
        height += MathHelper.sin(walked * 6f) * 32f * bob
        if (sneaking) height += SNEAK_ANGLE

        val leanCos = Pose.cosOf(lean / 2f)
        val leanSin = Pose.sinOf(lean / 2f)
        val turnCos = Pose.cosOf(180f - lean / 2f)
        val turnSin = Pose.sinOf(180f - lean / 2f)

        for (part in 0 until CAPE_PARTS) {
            val ease = easeOutSine(part.toFloat() / CAPE_PARTS)
            val partSwing = MathHelper.clamp(swing * ease, 0f, 150f * ease)

            val pose = poses[part]
            anchor(pose)
            pose.rotateX(REST_ANGLE + partSwing / 2f + height + windSwing(part))
            pose.rotateZ(leanCos, leanSin)
            pose.rotateY(turnCos, turnSin)
        }
    }

    private fun simulated(simulation: CapeSimulation, delta: Float) {
        for (part in 0 until CAPE_PARTS) {
            lerpedX[part] = simulation.lerpX(part, delta)
            lerpedY[part] = simulation.lerpY(part, delta)
            lerpedZ[part] = simulation.lerpZ(part, delta)
        }
        val baseX = lerpedX[0]
        val baseY = lerpedY[0]
        val baseZ = lerpedZ[0]

        val tilt = REST_ANGLE + sneakAngle()
        val tiltCos = Pose.cosOf(tilt)
        val tiltSin = Pose.sinOf(tilt)

        for (part in 0 until CAPE_PARTS) {
            val offsetX = (lerpedX[part] - baseX).coerceAtMost(0f)
            val offsetY = baseY - part - lerpedY[part]
            val offsetZ = baseZ - lerpedZ[part]

            val pivotY = (part + PIVOT_INSET) / PIXELS_PER_BLOCK
            val pivotZ = -PIVOT_INSET / PIXELS_PER_BLOCK

            val pose = poses[part]
            anchor(pose)
            if (windy) pose.rotateX(tilt + windSwing(part)) else pose.rotateX(tiltCos, tiltSin)
            pose.rotateY(HALF_TURN_COS, HALF_TURN_SIN)
            pose.translate(-offsetZ / CAPE_PARTS, offsetY / CAPE_PARTS, offsetX / CAPE_PARTS)
            pose.translate(0f, pivotY, pivotZ)
            pose.rotateX(-segmentAngle(part))
            pose.translate(0f, -pivotY, -pivotZ)
        }
    }

    private fun segmentAngle(part: Int): Float {
        val from = if (part == CAPE_PARTS - 1) part - 1 else part
        val dx = lerpedX[from + 1] - lerpedX[from]
        val dy = lerpedY[from + 1] - lerpedY[from]
        return (Math.toDegrees(atan2(dx.toDouble(), dy.toDouble())) + 180.0).toFloat()
    }

    private fun updateWindSwings() {
        if (windPhase == windSwingsPhase) return
        windSwingsPhase = windPhase
        for (part in 0 until CAPE_PARTS) {
            val reach = (part + 1).toDouble() / CAPE_PARTS
            windSwings[part] = (sin(Math.toRadians(reach * 360.0 - windPhase)) * WIND_STRENGTH).toFloat()
        }
    }

    private fun windSwing(part: Int): Float = if (windy) windSwings[part] else 0f

    private fun sneakAngle() = if (sneaking) SNEAK_ANGLE else 0f

    private fun easeOutSine(progress: Float) = MathHelper.sin(progress * QUARTER_TURN)

    private fun lerp(from: Double, to: Double, delta: Float) = from + (to - from) * delta

    private fun lerp(from: Float, to: Float, delta: Float) = from + (to - from) * delta

    private companion object {
        const val RADIANS_PER_DEGREE = 0.017453292f
        const val PIXELS_PER_BLOCK = 16f

        const val QUARTER_TURN = 1.5707964f
        const val SHOULDER_OFFSET = 0.125f
        const val REST_ANGLE = 6f

        const val SNEAK_ANGLE = 25f
        const val SNEAK_DROP = 0.15f
        const val BODY_SNEAK_DROP = 0.2f

        const val CHEST_ARMOR_SLOT = 2
        const val CHESTPLATE_LIFT = -0.053125f
        const val CHESTPLATE_PUSH = 0.06875f
        // Same 0.1 px clearance as CHESTPLATE_PUSH, against 1.8.9's sneaking body (3.2 px drop, 0.5 rad lean):
        // (3cos(0.5) + (16 * (SNEAK_DROP + CHESTPLATE_LIFT) - 3.2 + 3sin(0.5))tan(0.5) - 2 + 0.1) / 16
        const val SNEAK_CHESTPLATE_PUSH = 0.03857f

        const val PIVOT_INSET = 0.48f
        const val WIND_STRENGTH = 3.0

        val HALF_TURN_COS = Pose.cosOf(180f)
        val HALF_TURN_SIN = Pose.sinOf(180f)
    }
}
