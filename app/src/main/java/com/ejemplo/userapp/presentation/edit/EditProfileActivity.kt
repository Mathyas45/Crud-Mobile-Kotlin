package com.ejemplo.userapp.presentation.edit

import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera  // Usar PhotoCamera en lugar de CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ejemplo.userapp.data.api.RetrofitClient
import com.ejemplo.userapp.data.local.TokenManager
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.repository.UserRepositoryImpl
import com.ejemplo.userapp.presentation.theme.UserAppTheme
import java.io.File

/**
 * ACTIVITY de EDITAR PERFIL con JETPACK COMPOSE
 */
class EditProfileActivity : ComponentActivity() {

    private val viewModel by lazy {
        val repository = UserRepositoryImpl(RetrofitClient.apiService)
        EditProfileViewModel(repository)
    }

    private val tokenManager by lazy {
        TokenManager(this)
    }

    private var userId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        userId = intent.getLongExtra("USER_ID", 0)

        setContent {
            UserAppTheme {
                EditProfileScreen(
                    viewModel = viewModel,
                    userId = userId,
                    token = tokenManager.obtenerToken() ?: "",
                    onSaveSuccess = {
                        Toast.makeText(this, "Perfil actualizado exitosamente", Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onCancel = { finish() }//esto cierra la actividad sin guardar cambios, pero me dirige a la actividad anterior
                )
            }
        }
    }
}

@Composable
fun EditProfileScreen(
    viewModel: EditProfileViewModel,
    userId: Long,
    token: String,
    onSaveSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Launcher para seleccionar imagen
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // Manejar estado de actualización
    LaunchedEffect(updateState) {
        when (updateState) {
            is Result.Success -> {
                onSaveSuccess()
                viewModel.limpiarEstado()
            }
            else -> {}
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
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Editar Perfil",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Imagen de perfil con botón para cambiar
            Box(
                contentAlignment = Alignment.BottomEnd
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Foto de perfil",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { imagePickerLauncher.launch("image/*") },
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

                // Botón flotante para cambiar imagen
                SmallFloatingActionButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,  // Cambiar a PhotoCamera
                        contentDescription = "Cambiar foto"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { imagePickerLauncher.launch("image/*") }
            ) {
                Text("Cambiar imagen")
            }

            Spacer(modifier = Modifier.height(32.dp))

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

            Spacer(modifier = Modifier.height(24.dp))

            // Botón Guardar
            Button(
                onClick = {
                    // Convertir URI a File si existe
                    val imageFile = imageUri?.let { uri ->
                        getRealPathFromURI(context.contentResolver, uri)?.let { path ->
                            File(path)
                        }
                    }
                    
                    viewModel.actualizarPerfil(
                        userId = userId,
                        token = token,
                        name = name,
                        lastName = lastName,
                        phone = phone,
                        imageFile = imageFile
                    )
                },
                enabled = updateState !is Result.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (updateState is Result.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar Cambios")
                }
            }

            // Mostrar error si existe
            if (updateState is Result.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (updateState as Result.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón Cancelar
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Cancelar")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Obtener el path real de un URI
 */
private fun getRealPathFromURI(contentResolver: android.content.ContentResolver, uri: Uri): String? {//esto es para obtener la ruta real de la imagen seleccionada
    var result: String? = null
    val cursor = contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val columnIndex = it.getColumnIndex(MediaStore.Images.Media.DATA)
            if (columnIndex != -1) {
                result = it.getString(columnIndex)
            }
        }
    }
    
    if (result == null) {
        result = uri.path
    }
    
    return result
}
// *    - Se ejecuta el lambda { uri -> ... }
// *    - uri contiene la ubicación de la imagen
// *
// * 4. Para enviar la imagen a la API:
// *    - Convertir URI a File
// *    - Convertir File a RequestBody
// *    - Crear MultipartBody.Part
// *
// * ALTERNATIVA MODERNA (API 33+):
// * Usar PickVisualMedia() en lugar de GetContent()
// */
