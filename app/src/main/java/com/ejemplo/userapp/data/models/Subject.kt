package com.ejemplo.userapp.data.models


data class Subject (
    val id : Long,
    val name : String,
    val code : String,
    val description : String,
    val credits : Int,
    val hoursPerWeek : Int,
    val semester : Int,
    val teacher : TeacherResponse? = null
)