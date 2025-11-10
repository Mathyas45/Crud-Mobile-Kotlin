package com.ejemplo.userapp.data.models

data class UpdateTeacherRequest //un data class es una clase que se utiliza para almacenar datos de manera estructurada a diferencia de una clase normal, un data class proporciona automáticamente métodos útiles como equals(), hashCode(), toString(), y copy() basados en las propiedades definidas en el constructor primario.
(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val specialization: String,
    val yearsOfExperience: Int,
    val salary: Double,
)