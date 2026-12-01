package com.example.android6

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.android6.databinding.ActivityContenedorLibreBinding
import com.example.android6.databinding.ActivityEj28Binding
import com.example.android6.databinding.ActivitySensorTextoBinding
import kotlin.math.abs
import kotlin.math.sqrt

// ================= EJERCICIO 19: PROXIMIDAD =================
class Ej19Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager
    private var proximidad: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 19: Sensor de Proximidad"

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        proximidad = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (proximidad == null) binding.tvSensorInfo.text = "Este dispositivo no tiene sensor de proximidad."
    }

    override fun onResume() {
        super.onResume()
        proximidad?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val distancia = event.values[0]
        val maxRange = proximidad?.maximumRange ?: 5f
        if (distancia < maxRange) {
            binding.rootSensor.setBackgroundColor(Color.RED)
            binding.tvSensorInfo.setTextColor(Color.WHITE)
            binding.tvSensorInfo.text = "Objeto CERCA ($distancia cm)"
        } else {
            binding.rootSensor.setBackgroundColor(Color.GREEN)
            binding.tvSensorInfo.setTextColor(Color.BLACK)
            binding.tvSensorInfo.text = "Objeto LEJOS ($distancia cm)"
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 20: SENSOR DE LUZ =================
class Ej20Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager
    private var sensorLuz: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 20: Sensor de Luz"

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (sensorLuz == null) binding.tvSensorInfo.text = "Este dispositivo no tiene sensor de luz."
    }

    override fun onResume() {
        super.onResume()
        sensorLuz?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val lux = event.values[0]
        val nivel = ((lux / 500f).coerceIn(0f, 1f) * 255).toInt()
        binding.rootSensor.setBackgroundColor(Color.rgb(nivel, nivel, nivel))
        binding.tvSensorInfo.setTextColor(if (nivel < 128) Color.WHITE else Color.BLACK)
        binding.tvSensorInfo.text = String.format("Intensidad de luz:\n%.1f lux", lux)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 21: ORIENTACIÓN =================
class Ej21Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager
    private val acelerometro = FloatArray(3)
    private val magnetometro = FloatArray(3)
    private val matrizRotacion = FloatArray(9)
    private val orientacion = FloatArray(3)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 21: Azimut, Pitch y Roll"
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, acelerometro, 0, 3)
        } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magnetometro, 0, 3)
        }
        if (SensorManager.getRotationMatrix(matrizRotacion, null, acelerometro, magnetometro)) {
            SensorManager.getOrientation(matrizRotacion, orientacion)
            val azimut = Math.toDegrees(orientacion[0].toDouble())
            val pitch = Math.toDegrees(orientacion[1].toDouble())
            val roll = Math.toDegrees(orientacion[2].toDouble())
            binding.tvSensorInfo.text = String.format(
                "Azimut: %.1f°\nPitch: %.1f°\nRoll: %.1f°",
                azimut, pitch, roll
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 22: BRÚJULA =================
class Ej22Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivityContenedorLibreBinding
    private lateinit var sensorManager: SensorManager
    private val acc = FloatArray(3)
    private val mag = FloatArray(3)
    private val rot = FloatArray(9)
    private val ori = FloatArray(3)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 22: Brújula"

        binding.ivObjeto.visibility = View.VISIBLE
        binding.ivObjeto.setImageResource(R.drawable.ic_brujula)
        binding.tvInfoOverlay.text = "Apuntando al Norte Magnético"
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) System.arraycopy(event.values, 0, acc, 0, 3)
        if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) System.arraycopy(event.values, 0, mag, 0, 3)
        if (SensorManager.getRotationMatrix(rot, null, acc, mag)) {
            SensorManager.getOrientation(rot, ori)
            val azimut = Math.toDegrees(ori[0].toDouble())
            binding.ivObjeto.rotation = -azimut.toFloat()
            binding.tvInfoOverlay.text = String.format("Azimut: %.1f°", azimut)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 23: MOVER CÍRCULO CON ACELERÓMETRO =================
class Ej23Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivityContenedorLibreBinding
    private lateinit var sensorManager: SensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 23: Mover círculo inclinando"

        binding.ivObjeto.visibility = View.VISIBLE
        binding.ivObjeto.layoutParams.width = 120
        binding.ivObjeto.layoutParams.height = 120
        binding.ivObjeto.setImageResource(R.drawable.ic_pelota)
        binding.tvInfoOverlay.text = "Inclina el dispositivo para mover la pelota"
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val maxX = (binding.contenedor.width - binding.ivObjeto.width).coerceAtLeast(0).toFloat()
        val maxY = (binding.contenedor.height - binding.ivObjeto.height).coerceAtLeast(0).toFloat()
        val nuevaX = (binding.ivObjeto.x - event.values[0] * 5f).coerceIn(0f, maxX)
        val nuevaY = (binding.ivObjeto.y + event.values[1] * 5f).coerceIn(0f, maxY)
        binding.ivObjeto.x = nuevaX
        binding.ivObjeto.y = nuevaY
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 24: CONTADOR DE PASOS =================
class Ej24Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager
    private var sensorPasos: Sensor? = null
    private var totalPasos = 0

    private val permisoLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) registrarSensor() else binding.tvSensorInfo.text = "Permiso de actividad física denegado."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 24: Contador de Pasos"

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorPasos = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        binding.tvSensorInfo.text = if (sensorPasos == null) {
            "Este dispositivo no cuenta con sensor de pasos."
        } else {
            "Pasos detectados: 0"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    private fun registrarSensor() {
        sensorPasos?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onResume() {
        super.onResume()
        registrarSensor()
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
            totalPasos++
        } else if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            totalPasos = event.values[0].toInt()
        }
        binding.tvSensorInfo.text = "Pasos detectados: $totalPasos"
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 25: PROXIMIDAD + LUZ =================
class Ej25Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager
    private var cerca = false
    private var lux = 100f
    private var maxProximidad = 5f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 25: Proximidad + Luz"
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)?.let {
            maxProximidad = it.maximumRange
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> cerca = event.values[0] < maxProximidad
            Sensor.TYPE_LIGHT -> lux = event.values[0]
        }
        val oscuro = lux < 30f
        when {
            oscuro && cerca -> {
                binding.rootSensor.setBackgroundColor(Color.BLACK)
                binding.tvSensorInfo.setTextColor(Color.WHITE)
                binding.tvSensorInfo.text = "Oscuro y cerca (Fondo Negro)\nLuz: %.1f lux".format(lux)
            }
            !oscuro && !cerca -> {
                binding.rootSensor.setBackgroundColor(Color.WHITE)
                binding.tvSensorInfo.setTextColor(Color.BLACK)
                binding.tvSensorInfo.text = "Claro y lejos (Fondo Blanco)\nLuz: %.1f lux".format(lux)
            }
            else -> {
                binding.rootSensor.setBackgroundColor(Color.LTGRAY)
                binding.tvSensorInfo.setTextColor(Color.BLACK)
                binding.tvSensorInfo.text = "Estado intermedio\nCerca: $cerca | Luz: %.1f lux".format(lux)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 26: DETECTOR DE SACUDIDA =================
class Ej26Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 26: Detector de Sacudida"
        binding.tvSensorInfo.text = "Agita el dispositivo..."
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitud = sqrt(x * x + y * y + z * z)
        if (magnitud > 18f) {
            binding.rootSensor.setBackgroundColor(Color.parseColor("#FFF59D"))
            binding.tvSensorInfo.text = "¡Agitado!\nMagnitud: %.2f m/s²".format(magnitud)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 27: POSICIÓN DEL DISPOSITIVO =================
class Ej27Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivitySensorTextoBinding
    private lateinit var sensorManager: SensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorTextoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 27: Posición del Dispositivo"
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val z = event.values[2]
        val estado = when {
            z > 7f -> "Boca arriba"
            z < -7f -> "Boca abajo"
            else -> "En posición vertical"
        }
        binding.tvSensorInfo.text = "Estado:\n$estado\n(Z = %.2f)".format(z)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// ================= EJERCICIO 28: REGISTRO MULTISENSOR EN RECYCLERVIEW =================
class Ej28Activity : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivityEj28Binding
    private lateinit var sensorManager: SensorManager
    private val registros = mutableListOf<String>()
    private lateinit var adapter: RecyclerView.Adapter<RegistroVH>

    private var pasos = 0
    private var nivelMovimiento = "Bajo"
    private var orientacionProm = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEj28Binding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 28: Registro Multisensor"

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        adapter = object : RecyclerView.Adapter<RegistroVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegistroVH {
                val tv = LayoutInflater.from(parent.context)
                    .inflate(android.R.layout.simple_list_item_1, parent, false) as TextView
                return RegistroVH(tv)
            }

            override fun onBindViewHolder(holder: RegistroVH, position: Int) {
                holder.tv.text = registros[position]
            }

            override fun getItemCount(): Int = registros.size
        }

        binding.rvRegistros.layoutManager = LinearLayoutManager(this)
        binding.rvRegistros.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        binding.rvRegistros.adapter = adapter

        binding.btnRegistrar.setOnClickListener {
            val entrada = "Registro #${registros.size + 1} -> Pasos: $pasos | Movimiento: $nivelMovimiento | Orientación: %.1f rad/s".format(orientacionProm)
            registros.add(0, entrada)
            adapter.notifyItemInserted(0)
            binding.rvRegistros.scrollToPosition(0)
        }
    }

    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> pasos++
            Sensor.TYPE_ACCELEROMETER -> {
                val mag = sqrt(event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2])
                val delta = abs(mag - SensorManager.GRAVITY_EARTH)
                nivelMovimiento = when {
                    delta < 1.5f -> "Bajo"
                    delta < 4.5f -> "Moderado"
                    else -> "Alto"
                }
            }
            Sensor.TYPE_GYROSCOPE -> {
                orientacionProm = (event.values[0] + event.values[1] + event.values[2]) / 3f
            }
        }
        binding.tvResumenSensores.text = "Pasos: $pasos | Movimiento: $nivelMovimiento | Orientación: %.2f rad/s".format(orientacionProm)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private class RegistroVH(val tv: TextView) : RecyclerView.ViewHolder(tv)
}
