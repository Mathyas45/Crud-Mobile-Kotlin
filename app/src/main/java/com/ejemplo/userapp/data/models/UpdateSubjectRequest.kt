package com.ejemplo.userapp.data.models

data class UpdateSubjectRequest(

    val id : Long,
    val name : String,
    val code : String,
    val description : String,
    val credits : Int,
    val hoursPerWeek : Int,
    val semester : Int,
    val teacher_id : Long
)
