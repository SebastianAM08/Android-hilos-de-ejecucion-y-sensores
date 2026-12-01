package com.example.android6

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.android6.databinding.ActivityMainBinding
import com.example.android6.databinding.ItemMenuEjBinding

class MainActivity : AppCompatActivity() {

    private data class EjercicioItem(val titulo: String, val destino: Class<out AppCompatActivity>)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val ejercicios = listOf(
            EjercicioItem("Ej 1: Hilo del 1 al 10 (Thread.sleep)", Ej1Activity::class.java),
            EjercicioItem("Ej 2: ProgressBar 0 a 100 con hilo", Ej2Activity::class.java),
            EjercicioItem("Ej 3: Tres hilos simultáneos", Ej3Activity::class.java),
            EjercicioItem("Ej 4: Clase MiTarea (Suma en segundo plano)", Ej4Activity::class.java),
            EjercicioItem("Ej 5: Corrutina con mensajes cada 1 s", Ej5Activity::class.java),
            EjercicioItem("Ej 6: Sensor simulado con corrutina", Ej6Activity::class.java),
            EjercicioItem("Ej 7: Eventos DOWN / MOVE / UP", Ej7Activity::class.java),
            EjercicioItem("Ej 8: Coordenadas X e Y del toque", Ej8Activity::class.java),
            EjercicioItem("Ej 9: Vista personalizada cambia de color", Ej9Activity::class.java),
            EjercicioItem("Ej 10: Arrastrar pelota (ImageView)", Ej10Activity::class.java),
            EjercicioItem("Ej 11: Dibujar trazos con el dedo", Ej11Activity::class.java),
            EjercicioItem("Ej 12: GestureDetector (Tap, LongPress, Fling)", Ej12Activity::class.java),
            EjercicioItem("Ej 13: Multi-touch (Cantidad y coordenadas)", Ej13Activity::class.java),
            EjercicioItem("Ej 14: Dibujo multi-touch por colores", Ej14Activity::class.java),
            EjercicioItem("Ej 15: Zoom con pellizco (ScaleGestureDetector)", Ej15Activity::class.java),
            EjercicioItem("Ej 16: Rotación con dos dedos (atan2)", Ej16Activity::class.java),
            EjercicioItem("Ej 17: Puntos de color por cada dedo", Ej17Activity::class.java),
            EjercicioItem("Ej 18: Arrastre + Pinch + Rotación", Ej18Activity::class.java),
            EjercicioItem("Ej 19: Sensor de proximidad (Rojo / Verde)", Ej19Activity::class.java),
            EjercicioItem("Ej 20: Sensor de luz (Lux y brillo)", Ej20Activity::class.java),
            EjercicioItem("Ej 21: Orientación (Azimut, Pitch, Roll)", Ej21Activity::class.java),
            EjercicioItem("Ej 22: Brújula magnética", Ej22Activity::class.java),
            EjercicioItem("Ej 23: Mover círculo inclinando (Acelerómetro)", Ej23Activity::class.java),
            EjercicioItem("Ej 24: Contador de pasos", Ej24Activity::class.java),
            EjercicioItem("Ej 25: Proximidad + Luz combinados", Ej25Activity::class.java),
            EjercicioItem("Ej 26: Detector de sacudida (¡Agitado!)", Ej26Activity::class.java),
            EjercicioItem("Ej 27: Posición (Boca arriba / abajo / vertical)", Ej27Activity::class.java),
            EjercicioItem("Ej 28: Registro multisensor en RecyclerView", Ej28Activity::class.java)
        )

        binding.rvMenu.layoutManager = LinearLayoutManager(this)
        binding.rvMenu.adapter = object : RecyclerView.Adapter<MenuVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuVH {
                return MenuVH(ItemMenuEjBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            override fun onBindViewHolder(holder: MenuVH, position: Int) {
                val item = ejercicios[position]
                holder.binding.btnItem.text = item.titulo
                holder.binding.btnItem.setOnClickListener {
                    startActivity(Intent(this@MainActivity, item.destino))
                }
            }

            override fun getItemCount(): Int = ejercicios.size
        }
    }

    private class MenuVH(val binding: ItemMenuEjBinding) : RecyclerView.ViewHolder(binding.root)
}
