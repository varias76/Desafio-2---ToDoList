package com.vinkarias.listadetareas.model


data class Tarea(
    val id: String,
    var descripcion: String,
    var completada: Boolean = false // Por defecto, una tarea no está completada
)