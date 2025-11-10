package com.ejemplo.userapp.presentation.teachers.List

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.repository.TeacherRepositoryImpl
import com.ejemplo.userapp.presentation.teachers.create.CreateTeacherActivity
import com.ejemplo.userapp.presentation.theme.UserAppTheme
import com.ejemplo.userapp.ui.components.ConfirmationDialog
import com.ejemplo.userapp.ui.components.BottomDestination
import com.ejemplo.userapp.ui.components.BottomNavBar
import com.ejemplo.userapp.presentation.subjects2.list.ListSubjectActivity


class ListTeacherActivity : ComponentActivity() {

    // Se inicializa el ViewModel con el repositorio
    private val viewModel by lazy {
        val repository = TeacherRepositoryImpl(RetrofitClient.teacherApiService)
        ListTeacherViewModel(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configura la UI con Jetpack Compose
        setContent {
            UserAppTheme {
                // Usamos Scaffold para agregar la barra de navegación inferior
                Scaffold(
                    bottomBar = {
                        // Componente reutilizable de barra inferior
                        BottomNavBar(
                            currentDestination = BottomDestination.Teachers,
                            onNavigateToProfile = {
                                // Volver a Profile (cerramos esta actividad)
                                finish()
                            },
                            onNavigateToTeachers = {
                                // Ya estamos en Teachers, no hacemos nada
                            },
                            onNavigateToSubjects = {
                                // Navegamos a la lista de materias
                                startActivity(Intent(this@ListTeacherActivity, ListSubjectActivity::class.java))
                            }
                        )
                    }
                ) { paddingValues ->
                    // El contenido se ajusta automáticamente con el padding
                    Box(Modifier.padding(paddingValues)) {
                        // Llama a la pantalla principal de la lista de profesores
                        ListTeacherScreen(
                            viewModel = viewModel,
                            onEditarTeacher = { teacherId ->
                                // Navega a la pantalla de edición de profesor
                                val intent = Intent(this@ListTeacherActivity, CreateTeacherActivity::class.java).apply {
                                    putExtra("teacher_id", teacherId)
                                }
                                startActivity(intent)
                            },
                            OnCreateTeacher = {
                                val intent = Intent(this@ListTeacherActivity, CreateTeacherActivity::class.java)
                                startActivity(intent)
                            },
                            onCancel = { finish() } // Cierra la actividad actual
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()// esto sirve para cuando la actividad se reanuda despues de estar en pausa o cuando se inicia
        // Cuando la actividad se reanuda, vuelve a cargar la lista de profesores
        viewModel.listarTeachers()//esto es para que cuando regrese de crear o editar un profesor, la lista se actualice automaticamente. al inciar la vista tambien se carga la lista
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListTeacherScreen(
    viewModel: ListTeacherViewModel,
    onEditarTeacher: (Long) -> Unit,
    onCancel: () -> Unit,
    OnCreateTeacher: () -> Unit
) {
    val listTeacherState by viewModel.listTeacherState.collectAsStateWithLifecycle()// esto es para obtener el estado actual de la lista de profesores desde el ViewModel y actualizar la UI en consecuencia
    val context = LocalContext.current// obtener el contexto actual de la aplicación para mostrar Toasts

    // Estado para controlar la visibilidad del modal
    val showDialog = remember { mutableStateOf(false) }
    val teacherToDelete = remember { mutableStateOf<Long?>(null) }

    // Estado para el campo de búsqueda
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(searchQuery) {//esto es para que cada vez que el valor de searchQuery cambie, se ejecute el bloque de código dentro de LaunchedEffect
        viewModel.buscarTeachers(searchQuery)
    }

    // Superficie principal de la pantalla
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título de la pantalla
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = "Lista de Profesores",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(8.dp)
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    placeholder = { Text("Buscar por nombre o apellido") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        cursorColor = MaterialTheme.colorScheme.primary,
                    ),
                    singleLine = true
                )
            }

            Button(
                onClick = {
                    OnCreateTeacher()
                },
                modifier = Modifier
                    .padding(4.dp)
                    .align(Alignment.End)
            )
            {
                Text("+ Agregar Profesor")
            }


            // Manejo de los diferentes estados de la lista (Loading, Success, Error)
            when (val state = listTeacherState) {
                is Result.Loading -> {
                    // Muestra un indicador de carga mientras se obtienen los datos
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is Result.Success -> {
                    // Si la lista está vacía, muestra un mensaje
                    if (state.data.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No hay profesores registrados")
                        }
                    } else {
                        // Muestra la lista de profesores en un LazyColumn
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            // Itera sobre cada profesor y crea una tarjeta para mostrarlo
                            items(state.data) { teacher ->
                                TeacherCard(
                                    teacher = teacher,
                                    onEditar = { onEditarTeacher(teacher.id) },
                                    onEliminar = {
                                        // Mostrar el modal de confirmación
                                        teacherToDelete.value = teacher.id
                                        showDialog.value = true
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
                is Result.Error -> {
                    // Muestra un mensaje de error si ocurre un problema
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Error: ${state.message}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                null -> {}
            }

            // Mostrar el modal de confirmación si showDialog es true
            if (showDialog.value) {
                ConfirmationDialog(
                    title = "Confirmar eliminación",
                    message = "¿Estás seguro de que deseas eliminar este profesor?",
                    onConfirm = {
                        // Eliminar el profesor y cerrar el modal
                        teacherToDelete.value?.let { viewModel.deleteTeacher(it) }
                        Toast.makeText(context, "Profesor eliminado", Toast.LENGTH_SHORT).show()
                        showDialog.value = false
                    },
                    onDismiss = {
                        // Cerrar el modal sin eliminar
                        showDialog.value = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            // Botón para cerrar la pantalla
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Atrás")
            }
        }
    }
}

@Composable
fun TeacherCard(
    teacher: TeacherResponse,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    // Tarjeta que muestra la información del profesor
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Información del profesor
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${teacher.firstName} ${teacher.lastName}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = teacher.email,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Especialización: ${teacher.specialization}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Experiencia: ${teacher.yearsOfExperience} años",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Botones de editar y eliminar
                Row {
                    IconButton(
                        onClick = onEditar,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onEliminar,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
