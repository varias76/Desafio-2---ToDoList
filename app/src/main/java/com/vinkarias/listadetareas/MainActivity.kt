package com.vinkarias.listadetareas


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vinkarias.listadetareas.adapter.TareasAdapter // Importa tu adaptador
import com.vinkarias.listadetareas.model.Tarea // Importa tu modelo de datos
import com.vinkarias.listadetareas.utils.SwipeToDeleteCallback // Importa tu callback de swipe
import androidx.recyclerview.widget.ItemTouchHelper // Necesario para ItemTouchHelper
import java.util.UUID // Para generar IDs únicos

class MainActivity : AppCompatActivity() {

    // Componentes de la UI
    private lateinit var etNuevaTarea: EditText
    private lateinit var btnAgregarTarea: Button
    private lateinit var rvListaTareas: RecyclerView
    private lateinit var tvContadorTareas: TextView

    // Lista de tareas (nuestros datos)
    private val listaTareas = mutableListOf<Tarea>() // Lista mutable para añadir/eliminar

    // Adaptador para el RecyclerView
    private lateinit var tareasAdapter: TareasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Vincula la actividad con el layout XML

        // 1. Obtener referencias a los componentes de la UI
        etNuevaTarea = findViewById(R.id.etNuevaTarea)
        btnAgregarTarea = findViewById(R.id.btnAgregarTarea)
        rvListaTareas = findViewById(R.id.rvListaTareas)
        tvContadorTareas = findViewById(R.id.tvContadorTareas)

        // 2. Configurar el RecyclerView
        // LinearLayoutManager: cómo se organizan los items (vertical, horizontal, grid)
        rvListaTareas.layoutManager = LinearLayoutManager(this)

        // Inicializar el adaptador con la lista de tareas y los callbacks
        tareasAdapter = TareasAdapter(
            tareas = listaTareas,
            onTareaClick = { tarea -> // Callback para cuando se cambia el estado de una tarea
                actualizarContadorTareas()
                // Si necesitaras hacer algo más complejo al hacer clic, lo harías aquí
            },
            onTareaEliminar = { tarea -> // Callback para cuando se elimina una tarea
                actualizarContadorTareas()
                // Opcional: mostrar un Snackbar para "deshacer" la eliminación
            }
        )
        rvListaTareas.adapter = tareasAdapter // Asignar el adaptador al RecyclerView

        // 3. Configurar Swipe para eliminar
        val swipeHandler = object : SwipeToDeleteCallback(tareasAdapter, { position ->
            tareasAdapter.eliminarTarea(position) // Llama al método del adaptador para eliminar
        }) {
            // Aquí podrías añadir lógica para dibujar el fondo rojo, icono de papelera, etc.
            // (Para simplificar, no lo haremos en este ejemplo, pero es una mejora visual común)
        }
        val itemTouchHelper = ItemTouchHelper(swipeHandler)
        itemTouchHelper.attachToRecyclerView(rvListaTareas) // Asocia el ItemTouchHelper al RecyclerView

        // 4. Configurar Listener para el botón "Agregar"
        btnAgregarTarea.setOnClickListener {
            agregarNuevaTarea()
        }

        // 5. Actualizar el contador inicial de tareas
        actualizarContadorTareas()
    }

    private fun agregarNuevaTarea() {
        val descripcion = etNuevaTarea.text.toString().trim() // Obtener texto y limpiar espacios
        if (descripcion.isNotBlank()) { // Validar que la descripción no esté vacía
            val nuevaTarea = Tarea(
                id = UUID.randomUUID().toString(), // Generar un ID único
                descripcion = descripcion,
                completada = false
            )
            tareasAdapter.agregarTarea(nuevaTarea) // Añadir la tarea a través del adaptador
            etNuevaTarea.setText("") // Limpiar el campo de texto
            actualizarContadorTareas() // Actualizar el contador de tareas
        }
    }

    private fun actualizarContadorTareas() {
        val tareasPendientes = listaTareas.count { !it.completada } // Cuenta las tareas no completadas
        tvContadorTareas.text = "Tareas pendientes: $tareasPendientes"
    }
}