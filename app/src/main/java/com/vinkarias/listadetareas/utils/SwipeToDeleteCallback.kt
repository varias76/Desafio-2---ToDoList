package com.vinkarias.listadetareas.utils



import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

// Un callback personalizado para manejar el deslizamiento para eliminar en un RecyclerView
open class SwipeToDeleteCallback(private val adapter: RecyclerView.Adapter<*>, private val onSwipeCallback: (Int) -> Unit) :
    ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) { // Permite deslizar a la izquierda o derecha

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        // No necesitamos mover elementos en esta aplicación, solo deslizar para eliminar.
        return false
    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        // Cuando un elemento es deslizado, llama a la función de eliminación en el adaptador
        val position = viewHolder.adapterPosition
        onSwipeCallback(position) // Llama al callback para que la actividad maneje la eliminación
    }
}