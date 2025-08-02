package com.vinkarias.listadetareas.adapter


import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vinkarias.listadetareas.R
import com.vinkarias.listadetareas.model.Tarea

class TareasAdapter(
    private val tareas: MutableList<Tarea>, // La lista de tareas que el adaptador mostrará
    private val onTareaClick: (Tarea) -> Unit, // Callback para cuando se hace click en un CheckBox
    private val onTareaEliminar: (Tarea) -> Unit // Callback para cuando se elimina una tarea (swipe o botón)
) : RecyclerView.Adapter<TareasAdapter.TareaViewHolder>() { // El adaptador extiende de RecyclerView.Adapter

    // Clase interna para mantener las referencias de los componentes de cada item (ViewHolder)
    class TareaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompletada: CheckBox = itemView.findViewById(R.id.cbCompletada)
        val tvDescripcionTarea: TextView = itemView.findViewById(R.id.tvDescripcionTarea)
    }

    // 1. Crea nuevas vistas (filas) para el RecyclerView (solo cuando es necesario)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(view)
    }

    // 2. Vincula los datos de una tarea a la vista de un ViewHolder
    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = tareas[position]

        holder.tvDescripcionTarea.text = tarea.descripcion
        holder.cbCompletada.isChecked = tarea.completada

        // Aplicar estilo de texto si la tarea está completada
        if (tarea.completada) {
            holder.tvDescripcionTarea.paintFlags = holder.tvDescripcionTarea.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG // Tachar texto
        } else {
            holder.tvDescripcionTarea.paintFlags = holder.tvDescripcionTarea.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv() // Quitar tachado
        }

        // Manejar el clic en el CheckBox
        holder.cbCompletada.setOnCheckedChangeListener { _, isChecked ->
            // Actualiza el estado de la tarea en la lista de datos
            tarea.completada = isChecked
            onTareaClick(tarea) // Llama al callback para notificar a la actividad
            // Re-aplicar estilo de texto después del cambio de estado
            if (isChecked) {
                holder.tvDescripcionTarea.paintFlags = holder.tvDescripcionTarea.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                holder.tvDescripcionTarea.paintFlags = holder.tvDescripcionTarea.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }

        // También puedes hacer el item completo clickeable si quieres
        holder.itemView.setOnClickListener {
            holder.cbCompletada.isChecked = !holder.cbCompletada.isChecked // Alternar estado del checkbox
            // El OnCheckedChangeListener ya se encargará del resto
        }
    }

    // 3. Devuelve el número total de elementos en la lista
    override fun getItemCount(): Int {
        return tareas.size
    }

    // --- Funciones de utilidad para el adaptador ---

    // Función para agregar una nueva tarea y notificar al adaptador
    fun agregarTarea(tarea: Tarea) {
        tareas.add(0, tarea) // Añadir al principio de la lista
        notifyItemInserted(0) // Notifica que se insertó un elemento en la posición 0
        notifyItemRangeChanged(0, tareas.size) // Notifica al resto para que se actualice el contador
    }

    // Función para eliminar una tarea y notificar al adaptador
    fun eliminarTarea(position: Int) {
        val tareaEliminada = tareas.removeAt(position)
        notifyItemRemoved(position) // Notifica que se eliminó un elemento en esa posición
        onTareaEliminar(tareaEliminada) // Llama al callback
        notifyItemRangeChanged(position, tareas.size) // Notifica al resto para que se actualice el contador
    }

    // Función para obtener una tarea en una posición específica (útil para SwipeToDelete)
    fun getTareaAt(position: Int): Tarea {
        return tareas[position]
    }

    // Función para actualizar los datos del adaptador
    fun actualizarTareas(nuevasTareas: List<Tarea>) {
        tareas.clear()
        tareas.addAll(nuevasTareas)
        notifyDataSetChanged() // Notifica un cambio completo en los datos (menos eficiente que los anteriores, pero útil para reseteo)
    }
}