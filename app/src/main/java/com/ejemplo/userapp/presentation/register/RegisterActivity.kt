package com.ejemplo.userapp.presentation.register

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.local.TokenManager
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.repository.UserRepositoryImpl
import com.ejemplo.userapp.presentation.profile.ProfileActivity
import com.ejemplo.userapp.presentation.theme.UserAppTheme

/**
 * ACTIVITY de REGISTRO con JETPACK COMPOSE
 */
class RegisterActivity : ComponentActivity() {

    private val viewModel by lazy {
        val repository = UserRepositoryImpl(RetrofitClient.apiService)
        RegisterViewModel(repository)
    }

    private val tokenManager by lazy {
        TokenManager(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {//esta parte es para definir la UI con Compose es decir reemplaza el setContentView sirve para definir la interfaz de usuario con Jetpack Compose en lugar de usar archivos XML tradicionales.
            UserAppTheme {
                RegisterScreen(
                    viewModel = viewModel,
                    onNavigateBack = { finish() },
                    onRegisterSuccess = { userId ->
                        val intent = Intent(this, ProfileActivity::class.java).apply {
                            putExtra("USER_ID", userId)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    },
                    tokenManager = tokenManager
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (Long) -> Unit,
    tokenManager: TokenManager
) {
    // Estados para los campos del formulario
    var name by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Observar el estado del registro
    val registerState by viewModel.registerState.collectAsStateWithLifecycle()
    val context = LocalContext.current // Obtener contexto para Toast

    // Manejar estado de registro
    LaunchedEffect(registerState) { //esta parte es para manejar efectos secundarios en una función composable en Jetpack Compose. Se utiliza para ejecutar código cuando cambia el valor de registerState.
        when (val state = registerState) {
            is Result.Success -> {
                tokenManager.guardarToken(state.data.token)
                Toast.makeText(
                    context,
                    "Cuenta creada exitosamente!",
                    Toast.LENGTH_SHORT
                ).show()
                onRegisterSuccess(state.data.user.id)
                viewModel.limpiarEstado()
            }
            else -> {}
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
                text = "Crear Cuenta",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campo de Nombre
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Apellido
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Apellido") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Teléfono
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Teléfono") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Contraseña
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Confirmar Contraseña
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirmar Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de Registro
            Button(
                onClick = {
                    viewModel.register(name, lastName, email, phone, password, confirmPassword)
                },
                enabled = registerState !is Result.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (registerState is Result.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Registrarse")
                }
            }

            // Mostrar error si existe
            if (registerState is Result.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (registerState as Result.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para volver a Login
            TextButton(onClick = onNavigateBack) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
