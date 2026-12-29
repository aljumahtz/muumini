package com.example.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val declinationDeg: Float = 0f,
    val accuracyCode: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val sensorAvailable: Boolean = true,
    val needsCalibration: Boolean = false
) {
    fun accuracyText(lang: AppLanguage): String {
        if (!sensorAvailable) {
            return if (lang == AppLanguage.KISWAHILI) {
                "Sensa ya dira haipatikani kwenye simu hii"
            } else {
                "Compass sensor not available on this device"
            }
        }
        return when (accuracyCode) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH ->
                if (lang == AppLanguage.KISWAHILI) "Usahihi wa Juu (True North)" else "High Accuracy (True North)"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM ->
                if (lang == AppLanguage.KISWAHILI) "Usahihi wa Wastani" else "Medium Accuracy"
            SensorManager.SENSOR_STATUS_ACCURACY_LOW ->
                if (lang == AppLanguage.KISWAHILI) "Usahihi Mdogo — Zungusha simu umbo la 8" else "Low — Move phone in figure-8"
            SensorManager.SENSOR_STATUS_UNRELIABLE ->
                if (lang == AppLanguage.KISWAHILI) "Haijatulia — Rekebisha dira" else "Unreliable — Calibrate compass"
            else ->
                if (lang == AppLanguage.KISWAHILI) "Tayari" else "Ready"
        }
    }
}

class QiblaSensorManager(context: Context) : SensorEventListener {
    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val displayManager = appContext.getSystemService(DisplayManager::class.java)

    private val rotationSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientation = FloatArray(3)
    private var hasGravity = false
    private var hasMag = false
    private var smoothedAzimuth = 0f
    private var magneticDeclinationDeg = 0f

    private val _reading = MutableStateFlow(
        CompassReading(sensorAvailable = rotationSensor != null || (accelSensor != null && magSensor != null))
    )
    val reading: StateFlow<CompassReading> = _reading.asStateFlow()

    /** Updates True North declination offset using Android's GeomagneticField for real GPS/Tanzanian coordinates. */
    fun updateLocation(latitude: Double, longitude: Double, altitudeMeters: Double = 0.0) {
        val field = GeomagneticField(
            latitude.toFloat(),
            longitude.toFloat(),
            altitudeMeters.toFloat(),
            System.currentTimeMillis()
        )
        magneticDeclinationDeg = field.declination
        _reading.value = _reading.value.copy(declinationDeg = magneticDeclinationDeg)
    }

    fun start() {
        val sm = sensorManager ?: return
        if (rotationSensor != null) {
            sm.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magSensor != null) {
            sm.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(this, magSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            _reading.value = CompassReading(
                sensorAvailable = false,
                accuracyCode = SensorManager.SENSOR_STATUS_UNRELIABLE
            )
        }
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        var computed = false
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                computed = true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, gravity, 0, 3)
                hasGravity = true
                if (hasMag) {
                    computed = SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                hasMag = true
                if (hasGravity) {
                    computed = SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                }
            }
        }
        if (!computed) return

        val screenRotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        val (axisX, axisY) = when (screenRotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
        SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
        SensorManager.getOrientation(remappedMatrix, orientation)

        val magneticDeg = Math.toDegrees(orientation[0].toDouble())
        val trueNorthDeg = ((magneticDeg + magneticDeclinationDeg + 360.0) % 360.0).toFloat()
        var delta = trueNorthDeg - smoothedAzimuth
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        smoothedAzimuth = (smoothedAzimuth + delta * 0.22f + 360f) % 360f

        _reading.value = _reading.value.copy(
            azimuthDegrees = smoothedAzimuth,
            declinationDeg = magneticDeclinationDeg,
            sensorAvailable = true
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        val needsCal = accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW ||
            accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE
        _reading.value = _reading.value.copy(accuracyCode = accuracy, needsCalibration = needsCal)
    }
}
