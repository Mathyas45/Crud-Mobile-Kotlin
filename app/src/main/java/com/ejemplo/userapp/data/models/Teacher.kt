package com.ejemplo.userapp.data.models

data class Teacher (
    val id : Long,
    val firstName :String,
    val lastName :String,
    val email : String,
    val phone : String,
    val specialization : String,
    val yearsOfExperience : Int,
    val salary : Double

)