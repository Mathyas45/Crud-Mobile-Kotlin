package com.ejemplo.userapp.presentation.subjects2.list

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.SubjectResponse
import com.ejemplo.userapp.data.repository.SubjectRepositoryImpl
import com.ejemplo.userapp.presentation.subjects2.create.CreateSubjectActivity
import com.ejemplo.userapp.presentation.theme.UserAppTheme
import com.ejemplo.userapp.ui.components.ConfirmationDialog
import com.ejemplo.userapp.ui.components.BottomDestination
import com.ejemplo.userapp.ui.components.BottomNavBar
import com.ejemplo.userapp.presentation.teachers.List.ListTeacherActivity
import androidx.compose.ui.Modifier

class ListSubjectActivity  : ComponentActivity() {//ComponentActivity es la clase base para actividades que usan la biblioteca de componentes de AndroidX

    // Se inicializa el ViewModel con el repositorio
    private val viewModel by lazy {
        val repository = SubjectRepositoryImpl(RetrofitClient.subjectApiService)//esto es para inicializar el repositorio es decir la clase que maneja los datos de la API
        ListSubjectViewModel(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) { //esto es para crear la actividad es decir la pantalla
        super.onCreate(savedInstanceState)

        // Configura la UI con Jetpack Compose
        setContent {
            UserAppTheme {
                // Usamos Scaffold para agregar la barra de navegación inferior
                Scaffold(
                    bottomBar = {
                        // Componente reutilizable de barra inferior
                        BottomNavBar(
                            currentDestination = BottomDestination.Subjects,
                            onNavigateToProfile = {
                                // Volver a Profile (cerramos esta actividad)
                                finish()
                            },
                            onNavigateToTeachers = {
                                // Navegamos a la lista de profesores
                                startActivity(Intent(this, ListTeacherActivity::class.java))
                            },
                            onNavigateToSubjects = {
                                // Ya estamos en Subjects, no hacemos nada
                            }
                        )
                    }
                ) { paddingValues ->
                    // El contenido se ajusta automáticamente con el padding
                    Box(Modifier.padding(paddingValues)) {
                        // Llama a la pantalla principal de la lista de materias
                        ListSubjectScreen(
                            viewModel = viewModel,
                            onCreate = {
                                // Navega a la actividad de creación de materia
                                startActivity(
                                    android.content.Intent(
                                        this@ListSubjectActivity, CreateSubjectActivity::class.java
                                    )
                                )
                            },
                            onEdit = { subject_id ->
                                val intent = Intent(this@ListSubjectActivity, CreateSubjectActivity::class.java).apply {
                                    putExtra("subject_id", subject_id) // Pasa el ID de la materia a la actividad de edición
                                }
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
        super.onResume()
        viewModel.listarSubjects() // Carga la lista de materias al reanudar la actividad o al iniciarla
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ListSubjectScreen(
        viewModel: ListSubjectViewModel,
        onCancel: () -> Unit,
        onCreate: () -> Unit,
        onEdit: (Long) -> Unit
    ) {
        val listSubjectState by viewModel.listSubjectState.collectAsStateWithLifecycle()
        val context = LocalContext.current// obtener el contexto actual de la aplicación para mostrar Toasts

        // Estado para controlar la visibilidad del modal
        val showDialog = remember { mutableStateOf(false) }
        val subjectIdToDelete = remember { mutableStateOf<Long?>(null) }

        // Estado para el campo de búsqueda
        var searchQuery by remember { mutableStateOf("") }

        LaunchedEffect(searchQuery) {//esto es para que cada vez que el valor de searchQuery cambie, se ejecute el bloque de código dentro de LaunchedEffect
            viewModel.buscarSubjects(searchQuery)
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
                        text = "Lista de Materias",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        placeholder = { Text("Buscar materia...") },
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
                        onClick = { onCreate() },
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(4.dp)
                    ) {
                        Text(text = "+ Nueva Materia")
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Manejo de los diferentes estados de la lista (Loading, Success, Error)
                    when (val state = listSubjectState){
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
                                    Text(text = "No hay materias disponibles.")
                                }
                            } else {
                                // Muestra la lista de profesores en un LazyColumn
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                // Itera sobre cada profesor y crea una tarjeta para mostrarlo
                                items(state.data) { subject ->
                                    SubjectCard(
                                        subject = subject,
                                        onEdit = { onEdit(subject.id) },
                                        onDelete =  {
                                            subjectIdToDelete.value = subject.id
                                            showDialog.value = true
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                    is Result.Error -> {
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
                        title = "Confirmar Eliminación",
                        message = "¿Estás seguro de que deseas eliminar esta materia?",
                        onConfirm = {
                            subjectIdToDelete.value?.let { id ->
                                viewModel.deleteSubject(id)
                            }
                            Toast.makeText(context.applicationContext, "Materia eliminada", Toast.LENGTH_SHORT).show()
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
    fun SubjectCard(
        subject: SubjectResponse,
        onDelete: (Long) -> Unit, // Cambiado para aceptar un parámetro Long
        onEdit: (Long) -> Unit
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${subject.name}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Código: ${subject.code}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Créditos: ${subject.credits}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Descripción: ${subject.description}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Horas por semana: ${subject.hoursPerWeek}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Semestre: ${subject.semester}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Manejar el caso en el que teacher sea null
                        if (subject.teacher != null) {
                            Text(
                                text = "Profesor: ${subject.teacher.firstName} ${subject.teacher.lastName}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Text(
                                text = "Profesor: No asignado",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        IconButton(
                            onClick = { onEdit(subject.id) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onDelete(subject.id) },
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



}