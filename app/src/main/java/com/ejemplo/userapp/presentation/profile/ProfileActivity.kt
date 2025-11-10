package com.ejemplo.userapp.presentation.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.local.TokenManager
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.User
import com.ejemplo.userapp.data.repository.UserRepositoryImpl
import com.ejemplo.userapp.presentation.edit.EditProfileActivity
import com.ejemplo.userapp.presentation.login.LoginActivity
import com.ejemplo.userapp.presentation.subjects2.list.ListSubjectActivity
import com.ejemplo.userapp.presentation.teachers.List.ListTeacherActivity
import com.ejemplo.userapp.presentation.theme.UserAppTheme
import com.ejemplo.userapp.ui.components.BottomDestination
import com.ejemplo.userapp.ui.components.BottomNavBar
import androidx.compose.ui.Modifier

/**
 * ACTIVITY de PERFIL con JETPACK COMPOSE
 */
class ProfileActivity : ComponentActivity() {

    private val viewModel by lazy {
        val repository = UserRepositoryImpl(RetrofitClient.apiService)
        ProfileViewModel(repository)
    }

    private val tokenManager by lazy {
        TokenManager(this)
    }

    private var userId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        userId = intent.getLongExtra("USER_ID", 0)

        if (!tokenManager.tieneToken()) {
            navegarALogin()
            return
        }

        setContent {
            UserAppTheme {
                // Usamos Scaffold para agregar la barra de navegación inferior
                Scaffold(
                    bottomBar = {
                        // Componente reutilizable de barra inferior
                        BottomNavBar(
                            currentDestination = BottomDestination.Profile,
                            onNavigateToProfile = {
                                // Ya estamos en Profile, no hacemos nada
                            },
                            onNavigateToTeachers = {
                                // Navegamos a la lista de profesores
                                startActivity(Intent(this, ListTeacherActivity::class.java))
                            },
                            onNavigateToSubjects = {
                                // Navegamos a la lista de materias
                                startActivity(Intent(this, ListSubjectActivity::class.java))
                            }
                        )
                    }
                ) { paddingValues ->
                    // El contenido se ajusta automáticamente con el padding
                    Box(Modifier.padding(paddingValues)) {
                        ProfileScreen(
                            viewModel = viewModel,
                            userId = userId,
                            token = tokenManager.obtenerToken() ?: "",
                            onEditProfile = {
                                val intent = Intent(this@ProfileActivity, EditProfileActivity::class.java).apply {
                                    putExtra("USER_ID", userId)
                                }
                                startActivity(intent)
                            },
                            onTeacher = {
                                val intent = Intent(this@ProfileActivity, ListTeacherActivity::class.java).apply {
                                }
                                startActivity(intent)
                            },
                            onSubject = {
                                val intent = Intent(this@ProfileActivity, ListSubjectActivity::class.java).apply {
                                }
                                startActivity(intent)
                            },
                            onLogout = {
                                tokenManager.eliminarToken()
                                Toast.makeText(this@ProfileActivity, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                                navegarALogin()
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0L && tokenManager.tieneToken()) {
            viewModel.cargarPerfil(userId, tokenManager.obtenerToken() ?: "")
        }
    }

    private fun navegarALogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    userId: Long,
    token: String,
    onEditProfile: () -> Unit,
    onTeacher : () -> Unit,
    onSubject : () -> Unit,
    onLogout: () -> Unit

) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    // Cargar perfil al iniciar
    LaunchedEffect(userId, token) {
        viewModel.cargarPerfil(userId, token)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (val state = profileState) {
            is Result.Loading -> {
                // Loading
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is Result.Success -> {
                // Mostrar perfil
                ProfileContent(
                    user = state.data,
                    onEditProfile = onEditProfile,
                    onLogout = onLogout,
                    onTeacher = onTeacher,
                    onSubject = onSubject
                )
            }
            is Result.Error -> {
                // Error
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Error al cargar el perfil",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            null -> {
                // Estado inicial
            }
        }
    }
}

@Composable
fun ProfileContent(
    user: User,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onTeacher  : () -> Unit,
    onSubject : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Imagen de perfil
        if (!user.image.isNullOrEmpty()) {
            AsyncImage(
                model = user.image,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            // Placeholder si no hay imagen
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Nombre completo
        Text(
            text = "${user.name} ${user.lastName}",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Email
        InfoRow(
            icon = Icons.Default.Email,
            label = "Email",
            value = user.email
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Teléfono
        InfoRow(
            icon = Icons.Default.Phone,
            label = "Teléfono",
            value = user.phone
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Roles
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Roles",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                val roles = user.roles.joinToString(", ") { it.name }
                Text(
                    text = if (roles.isNotEmpty()) roles else "Sin roles asignados",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botón editar perfil
        Button(
            onClick = onEditProfile,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Editar Perfil")
        }


        Spacer(modifier = Modifier.height(12.dp))

        // Botón crear teacher
        Button(
            onClick = onTeacher,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Teachers")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick =  onSubject,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)

        ) { Text("Subjects") }
        Spacer(modifier = Modifier.height(12.dp))

        // Botón cerrar sesión
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Cerrar Sesión")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
