package com.ferro.detector.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.ferro.detector.data.MagneticSample
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class MagnetometerDataSource(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val calibratedSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val uncalibratedSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED)

    val hasHardwareSensor: Boolean
        get() = calibratedSensor != null || uncalibratedSensor != null

    fun observeHardware(onAccuracyChanged: (Int) -> Unit): Flow<MagneticSample> = callbackFlow {
        val sensor = calibratedSensor ?: uncalibratedSensor
        if (sensor == null) {
            close()
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val mag = sqrt(x * x + y * y + z * z)
                trySend(
                    MagneticSample(
                        x = x,
                        y = y,
                        z = z,
                        magnitude = mag,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                onAccuracyChanged(accuracy)
            }
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    /**
     * High-realism simulated field sweep so users on emulators, previews, or without
     * a magnet at hand can experience the full instrument feel with smooth target passes.
     */
    fun observeSimulation(): Flow<MagneticSample> = flow {
        var t = 0.0
        while (true) {
            val baseX = 12.2 + sin(t * 0.41) * 0.9
            val baseY = -23.8 + cos(t * 0.37) * 0.8
            val baseZ = 37.1 + sin(t * 0.29) * 0.7

            // Three overlapping realistic dipole passes (subtle nail, strong rebar, medium magnet)
            val pass1 = gaussianPulse((t % 11.0), center = 3.4, width = 0.85, amp = 78.0)
            val pass2 = gaussianPulse((t % 11.0), center = 7.6, width = 0.55, amp = 132.0)
            val pass3 = gaussianPulse((t % 17.0), center = 12.2, width = 1.25, amp = 38.0)

            val angle1 = t * 0.55
            val angle2 = -t * 0.8 + 1.4

            val microNoiseX = (sin(t * 17.3) * 0.28 + cos(t * 31.1) * 0.14)
            val microNoiseY = (cos(t * 19.7) * 0.26 + sin(t * 29.3) * 0.13)
            val microNoiseZ = (sin(t * 23.1) * 0.22 + cos(t * 37.7) * 0.15)

            val x = (baseX + (pass1 * 0.65 * cos(angle1)) + (pass2 * 0.52 * sin(angle2)) + pass3 * 0.4 + microNoiseX).toFloat()
            val y = (baseY + (pass1 * 0.55 * sin(angle1)) + (pass2 * 0.68 * cos(angle2)) - pass3 * 0.3 + microNoiseY).toFloat()
            val z = (baseZ + pass1 * 0.82 + pass2 * 0.96 + pass3 * 0.55 + microNoiseZ).toFloat()
            val mag = sqrt(x * x + y * y + z * z)

            emit(
                MagneticSample(
                    x = x,
                    y = y,
                    z = z,
                    magnitude = mag,
                    timestampMs = System.currentTimeMillis()
                )
            )
            t += 0.032 // ~31 Hz smooth physics steps
            delay(32L)
        }
    }

    private fun gaussianPulse(x: Double, center: Double, width: Double, amp: Double): Double {
        val diff = x - center
        return amp * kotlin.math.exp(-(diff * diff) / (2.0 * width * width))
    }

    companion object {
        fun buildPreviewHistory(size: Int = 120, peakAmp: Float = 86f): Pair<List<Float>, Triple<List<Float>, List<Float>, List<Float>>> {
            val mag = ArrayList<Float>(size)
            val dx = ArrayList<Float>(size)
            val dy = ArrayList<Float>(size)
            val dz = ArrayList<Float>(size)
            for (i in 0 until size) {
                val p = i.toDouble() / size.toDouble()
                val wave1 = kotlin.math.exp(-((p - 0.32) * (p - 0.32)) / 0.006).toFloat() * (peakAmp * 0.48f)
                val wave2 = kotlin.math.exp(-((p - 0.78) * (p - 0.78)) / 0.009).toFloat() * peakAmp
                val ripple = (sin(p * PI * 18) * 1.1).toFloat()
                val delta = wave1 + wave2 + ripple
                mag.add(45.7f + delta)
                dx.add(delta * 0.42f * cos(p * 8).toFloat())
                dy.add(delta * 0.36f * sin(p * 6).toFloat())
                dz.add(delta * 0.72f)
            }
            return mag to Triple(dx, dy, dz)
        }
    }
}
