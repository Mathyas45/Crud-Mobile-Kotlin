package com.ejemplo.userapp.data.models

data class CreateSubjectRequest ( //la diferencia entre un data class y una class normal es que el data class viene con metodos predefinidos como toString, equals, hashCode y copy
    val name : String,
    val code : String,
    val description : String,
    val credits : Int,
    val hoursPerWeek : Int,
    val semester : Int,
    val id_teacher : Long?
    )