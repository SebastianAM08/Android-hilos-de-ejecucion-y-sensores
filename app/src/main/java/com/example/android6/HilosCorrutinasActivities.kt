package com.example.android6

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.android6.databinding.ActivityEj2Binding
import com.example.android6.databinding.ActivityHiloBasicoBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

// ================= EJERCICIO 1 =================
class Ej1Activity : AppCompatActivity() {
    @Volatile
    private var activo = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityHiloBasicoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 1: Hilo del 1 al 10"

        binding.btnIniciar.setOnClickListener {
            binding.btnIniciar.isEnabled = false
            binding.tvSalida.text = ""
            Thread {
                for (i in 1..10) {
                    if (!activo) break
                    runOnUiThread {
                        binding.tvSalida.append("Número: $i\n")
                    }
                    try {
                        Thread.sleep(1000)
                    } catch (_: InterruptedException) {
                        break
                    }
                }
                runOnUiThread { binding.btnIniciar.isEnabled = true }
            }.start()
        }
    }

    override fun onDestroy() {
        activo = false
        super.onDestroy()
    }
}

// ================= EJERCICIO 2 =================
class Ej2Activity : AppCompatActivity() {
    @Volatile
    private var activo = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityEj2Binding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 2: ProgressBar 0 a 100"

        binding.btnIniciarCarga.setOnClickListener {
            binding.btnIniciarCarga.isEnabled = false
            Thread {
                for (p in 0..100) {
                    if (!activo) break
                    runOnUiThread {
                        binding.progressBar.progress = p
                        binding.tvProgreso.text = "$p%"
                    }
                    try {
                        Thread.sleep(100)
                    } catch (_: InterruptedException) {
                        break
                    }
                }
                runOnUiThread { binding.btnIniciarCarga.isEnabled = true }
            }.start()
        }
    }

    override fun onDestroy() {
        activo = false
        super.onDestroy()
    }
}

// ================= EJERCICIO 3 =================
class Ej3Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityHiloBasicoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 3: Tres hilos simultáneos"

        binding.btnIniciar.text = "Lanzar 3 hilos"
        binding.btnIniciar.setOnClickListener {
            binding.tvSalida.text = ""
            val hPares = Thread {
                for (i in 2..20 step 2) {
                    runOnUiThread { binding.tvSalida.append("[Par] $i\n") }
                    Thread.sleep(150)
                }
            }
            val hImpares = Thread {
                for (i in 1..19 step 2) {
                    runOnUiThread { binding.tvSalida.append("[Impar] $i\n") }
                    Thread.sleep(150)
                }
            }
            val hLetras = Thread {
                for (c in 'A'..'J') {
                    runOnUiThread { binding.tvSalida.append("[Letra] $c\n") }
                    Thread.sleep(150)
                }
            }
            hPares.start()
            hImpares.start()
            hLetras.start()
        }
    }
}

// ================= EJERCICIO 4 =================
class MiTarea(
    private val n: Int,
    private val onResultado: (Long) -> Unit
) : Thread() {
    override fun run() {
        var suma = 0L
        for (i in 1..n) {
            suma += i
        }
        onResultado(suma)
    }
}

class Ej4Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityHiloBasicoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 4: Clase MiTarea"

        binding.etNumero.visibility = View.VISIBLE
        binding.etNumero.setText("1000")
        binding.btnIniciar.text = "Calcular suma 1..N"

        binding.btnIniciar.setOnClickListener {
            val n = binding.etNumero.text.toString().toIntOrNull() ?: 100
            binding.tvSalida.text = "Calculando suma de 1 a $n en segundo plano..."
            val tarea = MiTarea(n) { resultado ->
                runOnUiThread {
                    binding.tvSalida.text = "Suma de los primeros $n números = $resultado"
                }
            }
            tarea.start()
        }
    }
}

// ================= EJERCICIO 5 =================
class Ej5Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityHiloBasicoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 5: Corrutina (5 segundos)"

        binding.btnIniciar.text = "Ejecutar corrutina"
        binding.btnIniciar.setOnClickListener {
            binding.btnIniciar.isEnabled = false
            binding.tvSalida.text = ""
            lifecycleScope.launch {
                for (seg in 1..5) {
                    val msg = "Mensaje $seg de 5 (Log.d)"
                    Log.d("Ej5Corrutina", msg)
                    binding.tvSalida.append("$msg\n")
                    delay(1000L)
                }
                binding.tvSalida.append("Corrutina finalizada.")
                binding.btnIniciar.isEnabled = true
            }
        }
    }
}

// ================= EJERCICIO 6 =================
class Ej6Activity : AppCompatActivity() {
    private var jobSensor: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityHiloBasicoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 6: Sensor simulado"

        binding.btnDetener.visibility = View.VISIBLE
        binding.btnIniciar.text = "Iniciar sensor"
        binding.btnDetener.text = "Detener"

        binding.btnIniciar.setOnClickListener {
            if (jobSensor?.isActive == true) return@setOnClickListener
            binding.tvSalida.text = "Lecturas del sensor simulado:\n"
            jobSensor = lifecycleScope.launch {
                while (isActive) {
                    val valor = String.format("%.2f", Random.nextDouble(18.0, 35.0))
                    binding.tvSalida.append("Temperatura: $valor °C\n")
                    delay(500L)
                }
            }
        }

        binding.btnDetener.setOnClickListener {
            jobSensor?.cancel()
            binding.tvSalida.append("--- Sensor detenido ---\n")
        }
    }
}
