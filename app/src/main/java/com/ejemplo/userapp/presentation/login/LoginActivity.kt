package com.ejemplo.userapp.presentation.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.local.TokenManager
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.repository.UserRepositoryImpl
import com.ejemplo.userapp.presentation.profile.ProfileActivity
import com.ejemplo.userapp.presentation.register.RegisterActivity
import com.ejemplo.userapp.presentation.theme.UserAppTheme

/**
 * ACTIVITY de LOGIN con JETPACK COMPOSE
 * 
 * En MVVM + Compose:
 * - La Activity solo configura el tema y llama a la función Composable
 * - La UI está en funciones @Composable (sin XML)
 * - Los datos se observan con collectAsStateWithLifecycle()
 * - Es DECLARATIVA: describes CÓMO debe verse, no cómo construirla
 */
class LoginActivity : ComponentActivity() {
    
    private val viewModel by lazy {
        // AQUÍ se CONECTA TODO
        val repository = UserRepositoryImpl(RetrofitClient.apiService)  // ← Crea repositorio con API
        LoginViewModel(repository)  // ← Crea ViewModel con repositorio
    }
    
    // TokenManager para guardar el token
    private val tokenManager by lazy {
        TokenManager(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // setContent: Define la UI con Compose (reemplaza setContentView)
        setContent {
            // Tema de la app (Material Design 3)
            UserAppTheme {
                // Llamar a la pantalla de login
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = {
                        // Navegar a RegisterActivity
                        startActivity(Intent(this, RegisterActivity::class.java))
                    },
                    onLoginSuccess = { userId ->
                        // Navegar a ProfileActivity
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

/**
 * FUNCIÓN COMPOSABLE de la PANTALLA DE LOGIN
 * 
 * @Composable = función que describe UI
 * - Se re-ejecuta cuando cambia el estado
 * - Es declarativa (describes QUÉ mostrar, no CÓMO)
 * - Usa Material Design 3 components
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (Long) -> Unit,
    tokenManager: TokenManager
) {
    // Estados locales para email y password
    // remember = mantiene el valor entre recomposiciones
    // mutableStateOf = crea un estado observable
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Observar el estado del login desde el ViewModel
    // collectAsStateWithLifecycle = convierte StateFlow a State de Compose
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()

    // Contexto para mostrar Toast
    val context = androidx.compose.ui.platform.LocalContext.current

    // Efecto secundario para manejar el estado de login
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is Result.Success -> {
                // Guardar token
                tokenManager.guardarToken(state.data.token)
                
                // Mostrar mensaje
                Toast.makeText(
                    context,
                    "Bienvenido ${state.data.user.name}!",
                    Toast.LENGTH_SHORT
                ).show()
                
                // Navegar
                onLoginSuccess(state.data.user.id)
                
                // Limpiar estado
                viewModel.limpiarEstado()
            }
            else -> {}
        }
    }

    // Surface = contenedor con color de fondo
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        // Column = layout vertical (como LinearLayout vertical)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título
            Text(
                text = "Iniciar Sesión",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campo de Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = "Email")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo de Contraseña
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = "Contraseña")
                },
                visualTransformation = if (passwordVisible) 
                    VisualTransformation.None 
                else 
                    PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) 
                                Icons.Default.Lock 
                            else 
                                Icons.Default.Lock,
                            contentDescription = if (passwordVisible) 
                                "Ocultar contraseña" 
                            else 
                                "Mostrar contraseña"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de Login
            Button(
                onClick = { viewModel.login(email, password) },
                enabled = loginState !is Result.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (loginState is Result.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Iniciar Sesión")
                }
            }

            // Mostrar error si existe
            if (loginState is Result.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (loginState as Result.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Texto para ir a Registro
            TextButton(onClick = onNavigateToRegister) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}

/**
 * JETPACK COMPOSE - Conceptos Clave:
 * 
 * 1. @Composable: Función que describe UI
 * 2. remember: Guarda el estado entre recomposiciones
 * 3. mutableStateOf: Crea un estado observable
 * 4. LaunchedEffect: Efecto secundario que se ejecuta una vez o cuando cambia una key
 * 5. collectAsStateWithLifecycle: Observa StateFlow de forma segura
 * 6. Modifier: Configura tamaño, padding, etc.
 * 7. Column/Row: Layouts verticales/horizontales
 * 8. OutlinedTextField: Campo de texto de Material 3
 * 9. Button: Botón de Material 3
 * 
 * VENTAJAS vs XML:
 * ✅ Todo en Kotlin (type-safe)
 * ✅ Reutilización de componentes fácil
 * ✅ Menos código
 * ✅ Previews en Android Studio
 * ✅ Declarativo (describes QUÉ, no CÓMO)
 * ✅ Mejor rendimiento
 */
