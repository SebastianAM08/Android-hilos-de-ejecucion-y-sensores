package com.example.android6

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.os.Bundle
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.android6.databinding.ActivityAreaTactilBinding
import com.example.android6.databinding.ActivityContenedorLibreBinding
import kotlin.math.atan2

// ================= EJERCICIO 13 =================
class Ej13Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAreaTactilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 13: Multi-touch Coordenadas"

        binding.areaTactil.setOnTouchListener { _, event ->
            val count = if (event.actionMasked == MotionEvent.ACTION_UP) 0 else event.pointerCount
            val sb = StringBuilder("Dedos en pantalla: $count\n\n")
            if (count > 0) {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    sb.append(String.format("Dedo #%d -> X: %.1f, Y: %.1f\n", id, event.getX(i), event.getY(i)))
                }
            }
            binding.tvEstadoTactil.text = sb.toString()
            true
        }
    }
}

// ================= EJERCICIO 14 =================
class MultiTouchDibujoView(context: Context) : View(context) {
    private val colores = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, Color.CYAN, Color.rgb(255, 140, 0))
    private val trazosActivos = mutableMapOf<Int, Pair<Path, Paint>>()
    private val trazosCompletados = mutableListOf<Pair<Path, Paint>>()

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val index = event.actionIndex
        val pointerId = event.getPointerId(index)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val path = Path().apply { moveTo(event.getX(index), event.getY(index)) }
                val paint = Paint().apply {
                    color = colores[pointerId % colores.size]
                    strokeWidth = 9f
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    isAntiAlias = true
                }
                trazosActivos[pointerId] = path to paint
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    trazosActivos[id]?.first?.lineTo(event.getX(i), event.getY(i))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                trazosActivos.remove(pointerId)?.let { trazosCompletados.add(it) }
            }
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        trazosCompletados.forEach { (p, paint) -> canvas.drawPath(p, paint) }
        trazosActivos.values.forEach { (p, paint) -> canvas.drawPath(p, paint) }
    }
}

class Ej14Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 14: Dibujo Multi-touch"

        binding.contenedor.addView(MultiTouchDibujoView(this), 0)
        binding.tvInfoOverlay.text = "Dibuja con varios dedos simultáneamente (un color por dedo)"
    }
}

// ================= EJERCICIO 15 =================
class Ej15Activity : AppCompatActivity() {
    private var scaleFactor = 1f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 15: Zoom Pinch"

        binding.tvInfoOverlay.text = "Usa dos dedos (pellizco) para hacer zoom"
        binding.ivObjeto.visibility = View.VISIBLE
        binding.ivObjeto.setImageResource(R.drawable.ic_imagen_muestra)

        val scaleDetector = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scaleFactor = (scaleFactor * detector.scaleFactor).coerceIn(0.4f, 4.0f)
                binding.ivObjeto.scaleX = scaleFactor
                binding.ivObjeto.scaleY = scaleFactor
                binding.tvInfoOverlay.text = String.format("Escala: %.2fx", scaleFactor)
                return true
            }
        })

        binding.contenedor.setOnTouchListener { _, event ->
            scaleDetector.onTouchEvent(event)
            true
        }
    }
}

// ================= EJERCICIO 16 =================
class Ej16Activity : AppCompatActivity() {
    private var anguloAnterior = 0f
    private var rotacionActual = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 16: Rotación con 2 dedos"

        binding.tvInfoOverlay.text = "Coloca dos dedos y gira para rotar la vista"
        binding.ivObjeto.visibility = View.VISIBLE
        binding.ivObjeto.setImageResource(R.drawable.ic_imagen_muestra)

        binding.contenedor.setOnTouchListener { _, event ->
            if (event.pointerCount >= 2) {
                val dx = (event.getX(1) - event.getX(0)).toDouble()
                val dy = (event.getY(1) - event.getY(0)).toDouble()
                val angulo = Math.toDegrees(atan2(dy, dx)).toFloat()
                when (event.actionMasked) {
                    MotionEvent.ACTION_POINTER_DOWN -> anguloAnterior = angulo
                    MotionEvent.ACTION_MOVE -> {
                        val delta = angulo - anguloAnterior
                        rotacionActual += delta
                        binding.ivObjeto.rotation = rotacionActual
                        anguloAnterior = angulo
                        binding.tvInfoOverlay.text = String.format("Rotación: %.1f°", rotacionActual)
                    }
                }
            }
            true
        }
    }
}

// ================= EJERCICIO 17 =================
class PuntosMultiTouchView(context: Context) : View(context) {
    private val colores = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, Color.CYAN, Color.YELLOW)
    private val puntos = mutableMapOf<Int, PointF>()
    private val paint = Paint().apply { isAntiAlias = true }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val index = event.actionIndex
        val id = event.getPointerId(index)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                puntos[id] = PointF(event.getX(index), event.getY(index))
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val pId = event.getPointerId(i)
                    puntos[pId] = PointF(event.getX(i), event.getY(i))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                puntos.remove(id)
            }
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        puntos.forEach { (id, punto) ->
            paint.color = colores[id % colores.size]
            canvas.drawCircle(punto.x, punto.y, 55f, paint)
        }
    }
}

class Ej17Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 17: Puntos por dedo"

        binding.contenedor.addView(PuntosMultiTouchView(this), 0)
        binding.tvInfoOverlay.text = "Cada dedo deja un punto de color que desaparece al soltar"
    }
}

// ================= EJERCICIO 18 =================
class Ej18Activity : AppCompatActivity() {
    private var scaleFactor = 1f
    private var rotacion = 0f
    private var anguloPrevio = 0f
    private var lastX = 0f
    private var lastY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityContenedorLibreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Ej 18: Arrastre + Pinch + Rotación"

        binding.tvInfoOverlay.text = "Arrastra (1 dedo), escala y rota (2 dedos)"
        binding.ivObjeto.visibility = View.VISIBLE
        binding.ivObjeto.setImageResource(R.drawable.ic_imagen_muestra)

        val scaleDetector = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scaleFactor = (scaleFactor * detector.scaleFactor).coerceIn(0.4f, 4.0f)
                binding.ivObjeto.scaleX = scaleFactor
                binding.ivObjeto.scaleY = scaleFactor
                return true
            }
        })

        binding.contenedor.setOnTouchListener { _, event ->
            scaleDetector.onTouchEvent(event)
            if (event.pointerCount == 1) {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.rawX
                        lastY = event.rawY
                    }
                    MotionEvent.ACTION_MOVE -> {
                        binding.ivObjeto.translationX += event.rawX - lastX
                        binding.ivObjeto.translationY += event.rawY - lastY
                        lastX = event.rawX
                        lastY = event.rawY
                    }
                }
            } else if (event.pointerCount >= 2) {
                val angulo = Math.toDegrees(
                    atan2((event.getY(1) - event.getY(0)).toDouble(), (event.getX(1) - event.getX(0)).toDouble())
                ).toFloat()
                when (event.actionMasked) {
                    MotionEvent.ACTION_POINTER_DOWN -> anguloPrevio = angulo
                    MotionEvent.ACTION_MOVE -> {
                        rotacion += angulo - anguloPrevio
                        binding.ivObjeto.rotation = rotacion
                        anguloPrevio = angulo
                    }
                }
            }
            true
        }
    }
}
