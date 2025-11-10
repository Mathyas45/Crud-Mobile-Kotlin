package com.ejemplo.userapp.presentation.subjects2.create

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.models.CreateSubjectRequest
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.models.UpdateSubjectRequest
import com.ejemplo.userapp.data.repository.SubjectRepositoryImpl
import com.ejemplo.userapp.data.repository.TeacherRepositoryImpl
import com.ejemplo.userapp.presentation.subjects2.list.ListSubjectActivity
import com.ejemplo.userapp.presentation.teachers.List.ListTeacherViewModel
import com.ejemplo.userapp.presentation.theme.UserAppTheme
import com.ejemplo.userapp.data.models.Result


class CreateSubjectActivity : ComponentActivity() {

    private val subjectViewModel by lazy {
        val repository = SubjectRepositoryImpl(RetrofitClient.subjectApiService)
        CreateSubjectViewModel(repository)
    }

    private val teacherViewModel by lazy {
        val repository = TeacherRepositoryImpl(RetrofitClient.teacherApiService)
        ListTeacherViewModel(repository)
    }

    private var subjectId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        subjectId = intent.getLongExtra("subject_id", 0).takeIf { it != 0L }

        setContent {
            UserAppTheme {
                CreateSubjectScreen(
                    subjectViewModel = subjectViewModel,
                    teacherViewModel = teacherViewModel,
                    subjectId = subjectId,
                    onSubjectCreatedOrUpdated = {
                        val intent = Intent(this, ListSubjectActivity::class.java)
                        startActivity(intent)
                        finish()
                    },
                    onCancel = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSubjectScreen(
    subjectViewModel: CreateSubjectViewModel,
    teacherViewModel: ListTeacherViewModel,
    subjectId: Long?,
    onSubjectCreatedOrUpdated: () -> Unit,
    onCancel: () -> Unit
) {
    // Estados para los campos del formulario
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("") }
    var hoursPerWeek by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("") }
    var selectedTeacherId by remember { mutableStateOf<Long?>(null) }
    var selectedTeacherName by remember { mutableStateOf("") }

    // Estado para la lista de profesores
    val teacherState by teacherViewModel.listTeacherState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Estado para el menú desplegable
    var expanded by remember { mutableStateOf(false) }

    // Cargar los datos de la materia si estamos en modo "editar"
    LaunchedEffect(subjectId) {
        teacherViewModel.listarTeachers() // Cargar la lista de profesores
        if (subjectId != null) {
            val subject = subjectViewModel.findSubjectById(subjectId)
            subject?.let {
                name = it.name
                code = it.code
                description = it.description
                credits = it.credits.toString()
                hoursPerWeek = it.hoursPerWeek.toString()
                semester = it.semester.toString()
                selectedTeacherId = it.teacher?.id
                selectedTeacherName = it.teacher?.let { teacher -> "${teacher.firstName} ${teacher.lastName}" } ?: ""
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (subjectId == null) "Crear Materia" else "Editar Materia",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("Código") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = credits,
                onValueChange = { credits = it },
                label = { Text("Créditos") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = hoursPerWeek,
                onValueChange = { hoursPerWeek = it },
                label = { Text("Horas por Semana") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = semester,
                onValueChange = { semester = it },
                label = { Text("Semestre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Dropdown para seleccionar el profesor
            if (teacherState is Result.Success) {
                val teachers: List<TeacherResponse> = (teacherState as Result.Success).data

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedTeacherName,
                        onValueChange = {},
                        label = { Text("Profesor") },
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        trailingIcon = {
                            Icon(
                                imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        teachers.forEach { teacher ->
                            DropdownMenuItem(
                                text = { Text("${teacher.firstName} ${teacher.lastName}") },
                                onClick = {
                                    selectedTeacherId = teacher.id
                                    selectedTeacherName = "${teacher.firstName} ${teacher.lastName}"
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            } else if (teacherState is Result.Error) {
                Text(
                    text = "Error al cargar profesores: ${(teacherState as Result.Error).message}",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val creditsInt = credits.toIntOrNull() ?: 0
                    val hoursInt = hoursPerWeek.toIntOrNull() ?: 0
                    val semesterInt = semester.toIntOrNull() ?: 0

                    if (subjectId == null) {
                        subjectViewModel.create(
                            CreateSubjectRequest(
                                name = name,
                                code = code,
                                description = description,
                                credits = creditsInt,
                                hoursPerWeek = hoursInt,
                                semester = semesterInt,
                                id_teacher = selectedTeacherId ?: 0
                            )
                        )
                        onSubjectCreatedOrUpdated() // Redirigir después de crear
                    } else {
                        subjectViewModel.editar(
                            subjectId,
                            UpdateSubjectRequest(
                                id = subjectId,
                                name = name,
                                code = code,
                                description = description,
                                credits = creditsInt,
                                hoursPerWeek = hoursInt,
                                semester = semesterInt,
                                teacher_id = selectedTeacherId ?: 0
                            )
                        )
                        onSubjectCreatedOrUpdated() // Redirigir después de actualizar
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (subjectId == null) "Crear" else "Actualizar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}
