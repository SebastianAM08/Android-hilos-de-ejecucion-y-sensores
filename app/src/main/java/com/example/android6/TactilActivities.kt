package com.example.android6

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.android6.databinding.ActivityAreaTactilBinding
import com.example.android6.databinding.ActivityContenedorLibreBinding
import kotlin.random.Random

// ================= EJERCICIO 7 =================
class Ej7Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAreaTactilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 7: Eventos táctiles"

        binding.areaTactil.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> binding.tvEstadoTactil.text = "Pulsación iniciada"
                MotionEvent.ACTION_MOVE -> binding.tvEstadoTactil.text = "Desplazando el dedo"
                MotionEvent.ACTION_UP -> binding.tvEstadoTactil.text = "Pulsación finalizada"
            }
            true
        }
    }
}

// ================= EJERCICIO 8 =================
class Ej8Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAreaTactilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 8: Coordenadas X e Y"

        binding.areaTactil.setOnTouchListener { _, event ->
            binding.tvEstadoTactil.text = String.format("Coordenadas:\nX = %.1f\nY = %.1f", event.x, event.y)
            true
        }
    }
}

// ================= EJERCICIO 9 =================
class ColorTouchView(context: Context) : View(context) {
    init {
        setBackgroundColor(Color.LTGRAY)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            setBackgroundColor(Color.rgb(Random.nextInt(256), Random.nextInt(256), Random.nextInt(256)))
            performClick()
            return true
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

class Ej9Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 9: Vista cambia de color"

        binding.contenedor.addView(ColorTouchView(this), 0)
        binding.tvInfoOverlay.text = "Toca la pantalla para cambiar el color de fondo"
    }
}

// ================= EJERCICIO 10 =================
class Ej10Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 10: Arrastrar pelota"

        binding.tvInfoOverlay.text = "Arrastra la pelota libremente con el dedo"
        binding.ivObjeto.visibility = View.VISIBLE
        binding.ivObjeto.layoutParams.width = 160
        binding.ivObjeto.layoutParams.height = 160
        binding.ivObjeto.setImageResource(R.drawable.ic_pelota)

        var dX = 0f
        var dY = 0f
        binding.ivObjeto.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                }
                MotionEvent.ACTION_MOVE -> {
                    view.x = event.rawX + dX
                    view.y = event.rawY + dY
                }
            }
            true
        }
    }
}

// ================= EJERCICIO 11 =================
class DibujoView(context: Context) : View(context) {
    private val trazos = mutableListOf<Path>()
    private var trazoActual = Path()
    private val paint = Paint().apply {
        color = Color.BLUE
        strokeWidth = 8f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                trazoActual = Path().apply { moveTo(event.x, event.y) }
                trazos.add(trazoActual)
            }
            MotionEvent.ACTION_MOVE -> {
                trazoActual.lineTo(event.x, event.y)
            }
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        trazos.forEach { canvas.drawPath(it, paint) }
    }
}

class Ej11Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 11: Dibujar trazos"

        binding.contenedor.addView(DibujoView(this), 0)
        binding.tvInfoOverlay.text = "Dibuja trazos libres con el dedo"
    }
}

// ================= EJERCICIO 12 =================
class Ej12Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAreaTactilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 12: GestureDetector"

        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                binding.tvEstadoTactil.text = "Gesto detectado: Toque simple"
                return true
            }

            override fun onLongPress(e: MotionEvent) {
                binding.tvEstadoTactil.text = "Gesto detectado: Toque prolongado"
            }

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                binding.tvEstadoTactil.text = String.format(
                    "Gesto detectado: Deslizamiento rápido (Fling)\nvX=%.0f, vY=%.0f",
                    velocityX, velocityY
                )
                return true
            }
        })

        binding.tvEstadoTactil.text = "Prueba toque simple, toque prolongado o fling"
        binding.areaTactil.setOnTouchListener { _, event -> detector.onTouchEvent(event) }
    }
}
