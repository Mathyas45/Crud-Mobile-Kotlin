package com.ejemplo.userapp.presentation.teachers.create

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.ejemplo.userapp.data.local.TokenManager
import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.UpdateTeacherRequest
import com.ejemplo.userapp.data.repository.TeacherRepositoryImpl
import com.ejemplo.userapp.presentation.teachers.List.ListTeacherActivity
import com.ejemplo.userapp.presentation.theme.UserAppTheme

class CreateTeacherActivity : ComponentActivity() {

    private val viewModel by lazy { //esto sirce para inicializar el viewmodel solo cuando se necesite
        val repository = TeacherRepositoryImpl(RetrofitClient.teacherApiService)
        CreateTeacherViewModel(repository)
    }

    private val tokenManager by lazy {
        TokenManager(this)
    }

    private var teacherId: Long? = null // ID del profesor (null si es creación)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Obtener el ID del profesor del intent (si existe)
        teacherId = intent.getLongExtra("teacher_id", 0).takeIf { it != 0L }


        setContent {//esta parte es para definir la UI con Compose es decir reemplaza el setContentView sirve para definir la interfaz de usuario con Jetpack Compose en lugar de usar archivos XML tradicionales.
            UserAppTheme {
                CreateTeacherScreen(
                    viewModel = viewModel,
                    teacherId = teacherId,
                    onTeacherCreatedOrUpdated = {
                        // Navegar de vuelta a la lista de profesores
                        val intent = Intent(this, ListTeacherActivity::class.java)
                        startActivity(intent)
                        finish()
                    },
                    tokenManager = tokenManager,
                    onCancel = { finish() }//esto cierra la actividad sin guardar cambios, pero me dirige a la actividad anterior
                )
            }
        }
    }
}
@Composable //esta anotacion indica que la funcion es una funcion composable es decir una funcion que define una parte de la interfaz de usuario en Jetpack Compose
fun CreateTeacherScreen(
    viewModel: CreateTeacherViewModel,
    teacherId: Long?, // ID del profesor (null si es creación)
    onTeacherCreatedOrUpdated: () -> Unit,
    tokenManager: TokenManager,
    onCancel: () -> Unit
) {
    // Estados para los campos del formulario
    var id by remember { mutableStateOf(0L) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var yearsOfExperience by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var loadingDialog by remember { mutableStateOf<android.app.AlertDialog?>(null) }


    val createTeacherState = viewModel.createTeacherState.collectAsStateWithLifecycle()
    val context = LocalContext.current // Obtener contexto para Toast

    // Si estamos en modo "editar", cargar los datos del profesor
    LaunchedEffect(teacherId) {
        if (teacherId != null) {
            val teacher = viewModel.findTeacherById(teacherId)
            teacher?.let {
                id = it.id
                firstName = it.firstName
                lastName = it.lastName
                email = it.email
                phone = it.phone
                specialization = it.specialization
                yearsOfExperience = it.yearsOfExperience.toString()
                salary = it.salary.toString()
            }
        }
    }

    // Manejar el estado de creación/edición
    LaunchedEffect(createTeacherState.value) {
        when (val result = createTeacherState.value) {
            is Result.Success -> {
                loadingDialog?.dismiss()  // ← CIERRA EL DIALOG
                loadingDialog = null
                val createdTeacher = result.data
                Toast.makeText(context, if (teacherId == null) "Profesor creado con ID: ${createdTeacher.id}" else "Profesor editado :  ${createdTeacher.id}" , Toast.LENGTH_LONG).show()
                onTeacherCreatedOrUpdated()
            }
            is Result.Error -> {
                loadingDialog?.dismiss()  // ← CIERRA EL DIALOG
                loadingDialog = null
                Toast.makeText(context, "Error: ${result.message}", Toast.LENGTH_LONG).show()
            }
            is Result.Loading -> {
                val builder = android.app.AlertDialog.Builder(context)
                val progressBar = android.widget.ProgressBar(context).apply { isIndeterminate = true }
                val layout = android.widget.LinearLayout(context).apply {
                    orientation = android.widget.LinearLayout.HORIZONTAL
                    setPadding(40, 30, 40, 30)
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    addView(progressBar)
                    addView(android.widget.TextView(context).apply {
                        text = "  Cargando..."
                        textSize = 16f
                    })
                }
                builder.setView(layout)
                builder.setCancelable(false)
                loadingDialog = builder.create()
                loadingDialog?.show()
            }
            null -> {
            }
        }
    }
    Surface(// Superficie de fondo esta parte define una superficie de fondo para la pantalla de registro en Jetpack Compose. La superficie ocupa todo el tamaño disponible y utiliza el color de fondo definido en el tema de Material Design 3.
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        // Column con scroll para formularios largos
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            // Título
            Text(
                text = if (teacherId == null) "Crear Profesor" else "Editar Profesor",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            // Formulario de creación de profesor
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Nombre") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Apellido") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Teléfono") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = specialization,
                onValueChange = { specialization = it },
                label = { Text("Especialización") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = yearsOfExperience,
                onValueChange = { yearsOfExperience = it },
                label = { Text("Años de Experiencia") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                label = { Text("Salario") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            // Botón de Registro
            Button(
                onClick = {
                    val years = yearsOfExperience.toIntOrNull() ?: 0
                    val salaryValue = salary.toDoubleOrNull() ?: 0.0
                    if (teacherId == null) {
                        // Crear nuevo profesor
                        viewModel.create(
                            CreateTeacherRequest(
                                firstName, lastName, email, phone, specialization, years, salaryValue
                            )
                        )
                    } else {
                        // Actualizar profesor existente
                        viewModel.editar(
                            teacherId,
                            UpdateTeacherRequest(
                                id, firstName, lastName, email, phone, specialization, years, salaryValue
                            )
                        )
                    }
                },
                enabled = createTeacherState.value !is Result.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (createTeacherState.value is Result.Loading) {//esta parte es para mostrar un indicador de carga dentro del botón mientras se está creando el profesor
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = if (teacherId == null) "Crear" else "Actualizar")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = "Cancelar")

            }
        }
    }
}