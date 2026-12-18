package com.example.physics

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import com.example.model.AnimationConfig
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

object SpringPhysics {

    /**
     * Converts AnimationConfig into a real Compose physics SpringSpec.
     * DampingRatio < 1 produces authentic overshoot & bounce;
     * Higher stiffness produces crisp, responsive snapping without fake linear tweening.
     */
    fun <T> motionSpring(
        config: AnimationConfig,
        stiffnessScale: Float = 1.0f,
        dampingOffset: Float = 0f,
        visibilityThreshold: T? = null
    ): SpringSpec<T> {
        val damping = (config.dampingRatio + dampingOffset).coerceIn(0.45f, 1.05f)
        val stiffness = (config.stiffness * stiffnessScale).coerceIn(140f, 1800f)
        return spring(
            dampingRatio = damping,
            stiffness = stiffness,
            visibilityThreshold = visibilityThreshold
        )
    }

    /**
     * Rubber-band physics formula (like iOS UIScrollView / HyperOS overscroll)
     * so pulling past boundaries resists organically instead of hitting a hard wall.
     */
    fun rubberBand(offset: Float, limit: Float = 220f): Float {
        if (offset == 0f) return 0f
        val sign = if (offset < 0f) -1f else 1f
        val absOffset = abs(offset)
        val c = 0.55f
        val result = (1f - (1f / ((absOffset * c / limit) + 1f))) * limit
        return result * sign
    }

    /**
     * Evaluates normalized spring displacement y(t) for a unit step (0 -> 1)
     * so the Animation Manager can render an accurate live spring waveform graph!
     */
    fun evaluateStepResponse(
        tSeconds: Float,
        dampingRatio: Float,
        stiffness: Float
    ): Float {
        val omega0 = sqrt(stiffness)
        val zeta = dampingRatio.coerceIn(0.25f, 1.2f)
        return when {
            zeta < 1f -> {
                val omegaD = omega0 * sqrt(1f - zeta * zeta)
                val envelope = exp(-zeta * omega0 * tSeconds)
                1f - envelope * (cos(omegaD * tSeconds) + (zeta / sqrt(1f - zeta * zeta)) * sin(omegaD * tSeconds))
            }
            else -> {
                val envelope = exp(-omega0 * tSeconds)
                1f - envelope * (1f + omega0 * tSeconds)
            }
        }
    }
}
