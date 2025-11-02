# 📖 GUÍA PASO A PASO - Por Dónde Empezar

## 🎯 OBJETIVO
Entender el proyecto completo, desde lo básico hasta lo avanzado.

---

## 📚 FASE 1: DOCUMENTACIÓN (Empieza AQUÍ)

### 📄 Paso 1: Lee `README_COMPOSE.md` (15 min)
**Ubicación**: `c:\kotlin\prueba\README_COMPOSE.md`

**¿Qué aprenderás?**
- ✅ Qué es Jetpack Compose
- ✅ Diferencia entre XML y Compose
- ✅ Por qué es mejor Compose
- ✅ Ventajas y conceptos básicos

**Lee estas secciones:**
1. "¿Qué es Jetpack Compose?" → Entiende el concepto
2. "Ventajas de Compose" → Por qué lo usamos
3. "Conceptos Clave" → remember, LaunchedEffect, etc.
4. "Ejemplo Completo: LoginScreen" → Ve código real

---

### 📄 Paso 2: Lee `INICIO_COMPOSE.md` (10 min)
**Ubicación**: `c:\kotlin\prueba\INICIO_COMPOSE.md`

**¿Qué aprenderás?**
- ✅ Qué cambió en el proyecto
- ✅ Componentes Compose que usamos
- ✅ Conceptos esenciales con ejemplos

**Lee estas secciones:**
1. "¿Qué Cambió?" → Ve el antes/después
2. "Componentes Compose que Usamos" → Aprende los componentes
3. "Conceptos Esenciales" → remember, StateFlow, Modifiers

---

## 💻 FASE 2: CÓDIGO - ORDEN DE LECTURA

### 🏗️ Paso 3: Arquitectura Base (los que NO cambiaron)

#### 3.1 - Modelos de Datos (FÁCIL - 5 min)
```
📁 data/models/
```

**Lee EN ESTE ORDEN:**

1️⃣ **User.kt** - Modelo de usuario
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\models\User.kt
```
**¿Qué hace?**
- Define cómo es un Usuario (id, name, email, etc.)
- Usa `@SerializedName` para mapear JSON de la API

**Busca:**
- `data class User` → Estructura de datos
- `val name: String` → Campos del usuario
- `val roles: List<Role>` → Relación con roles

---

2️⃣ **Role.kt** - Modelo de rol
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\models\Role.kt
```
**¿Qué hace?**
- Define qué es un Rol (id, name)

---

3️⃣ **Result.kt** - Estados de la app (MUY IMPORTANTE)
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\models\Result.kt
```
**¿Qué hace?**
- Define 3 estados posibles: Loading, Success, Error
- Esto es CLAVE para MVVM

**Entiende esto:**
```kotlin
sealed class Result<out T> {
    object Loading : Result<Nothing>()           // Cargando
    data class Success<T>(val data: T) : Result<T>()  // Éxito
    data class Error(val message: String) : Result<Nothing>()  // Error
}
```

**Ejemplo de uso:**
```kotlin
when (result) {
    is Result.Loading -> showSpinner()
    is Result.Success -> showData(result.data)
    is Result.Error -> showError(result.message)
}
```

---

4️⃣ **LoginRequest.kt, CreateUserRequest.kt, LoginResponse.kt**
```kotlin
// data/models/
```
**¿Qué hacen?**
- Estructuras para enviar/recibir datos de la API
- LoginRequest: email + password → API
- LoginResponse: token + user ← API

---

#### 3.2 - API Service (MEDIO - 10 min)

5️⃣ **UserApiService.kt** - Endpoints de la API
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\api\UserApiService.kt
```

**¿Qué hace?**
- Define los endpoints de tu API REST
- Usa anotaciones de Retrofit

**Lee línea por línea y entiende:**
```kotlin
@POST("users/login")
suspend fun login(@Body request: LoginRequest): LoginResponse
```
- `@POST` → Método HTTP POST
- `"users/login"` → Ruta del endpoint
- `suspend` → Función asíncrona (coroutine)
- `@Body` → Envía LoginRequest como JSON en el body
- `LoginResponse` → Respuesta esperada

**Encuentra estos 4 endpoints:**
1. `login()` - POST /users/login
2. `createUser()` - POST /users/create
3. `getUser()` - GET /users/{id}
4. `updateUser()` - PUT /users/{id}

---

6️⃣ **RetrofitClient.kt** - Configuración de Retrofit
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\api\RetrofitClient.kt
```

**¿Qué hace?**
- Configura Retrofit (cliente HTTP)
- Define la URL base de tu API

**Busca:**
- `BASE_URL = "http://10.0.2.2:8080/"` → URL de la API
- `HttpLoggingInterceptor` → Para ver logs de peticiones
- `GsonConverterFactory` → Convierte JSON ↔ Objetos Kotlin

---

#### 3.3 - Repository (IMPORTANTE - 10 min)

7️⃣ **UserRepository.kt** - Interfaz
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\repository\UserRepository.kt
```

**¿Qué hace?**
- Define el "contrato" de qué operaciones existen
- Es una INTERFAZ (solo firma de funciones)

**Encuentra:**
- `suspend fun login(...): Result<LoginResponse>`
- `suspend fun createUser(...): Result<LoginResponse>`
- `suspend fun getUser(...): Result<User>`
- `suspend fun updateUser(...): Result<User>`

---

8️⃣ **UserRepositoryImpl.kt** - Implementación
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\repository\UserRepositoryImpl.kt
```

**¿Qué hace?**
- Implementa la interfaz UserRepository
- Llama a la API y maneja errores

**Lee la función `login()` completa y entiende:**
```kotlin
override suspend fun login(email: String, password: String): Result<LoginResponse> {
    return try {
        val response = apiService.login(LoginRequest(email, password))
        Result.Success(response)  // ✅ Éxito
    } catch (e: HttpException) {
        Result.Error("Error de servidor: ${e.code()}")  // ❌ Error HTTP
    } catch (e: Exception) {
        Result.Error("Error: ${e.message}")  // ❌ Otro error
    }
}
```

**Patrón:**
1. `try { }` → Intentar llamar a la API
2. Si funciona → `Result.Success`
3. Si falla → `Result.Error` con mensaje

---

#### 3.4 - TokenManager (FÁCIL - 5 min)

9️⃣ **TokenManager.kt** - Guardar token
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\data\local\TokenManager.kt
```

**¿Qué hace?**
- Guarda el token JWT en SharedPreferences (almacenamiento local)
- Lo recupera para usar en peticiones

**Funciones:**
- `guardarToken(token)` → Guardar
- `obtenerToken()` → Recuperar
- `eliminarToken()` → Borrar (logout)
- `tieneToken()` → Verificar si existe

---

### 🎨 Paso 4: VIEWMODELS - Lógica de Presentación (IMPORTANTE - 20 min)

#### 4.1 - LoginViewModel.kt
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\presentation\login\LoginViewModel.kt
```

**ESTE ES EL MÁS IMPORTANTE - LEE CON CALMA**

**¿Qué hace?**
- Contiene la lógica del Login
- Valida email y password
- Llama al Repository
- Expone el estado a la UI

**Estructura:**
```kotlin
class LoginViewModel(private val repository: UserRepository) : ViewModel() {
    
    // Estado privado (solo el ViewModel lo modifica)
    private val _loginState = MutableStateFlow<Result<LoginResponse>?>(null)
    
    // Estado público (la UI lo observa)
    val loginState: StateFlow<Result<LoginResponse>?> = _loginState.asStateFlow()
    
    fun login(email: String, password: String) {
        // Validaciones
        if (email.isBlank()) {
            _loginState.value = Result.Error("El email es obligatorio")
            return
        }
        
        // Llamar al Repository
        viewModelScope.launch {
            _loginState.value = Result.Loading
            val result = repository.login(email, password)
            _loginState.value = result
        }
    }
}
```

**Entiende:**
1. `MutableStateFlow` → Estado que puede cambiar (privado)
2. `StateFlow` → Estado de solo lectura (público para la UI)
3. `viewModelScope.launch { }` → Ejecuta en background
4. Flujo: Loading → llamar API → Success/Error

**Lee todas las validaciones:**
- Email vacío
- Email inválido (regex)
- Password vacío
- Password muy corto

---

#### 4.2 - RegisterViewModel.kt, ProfileViewModel.kt, EditProfileViewModel.kt
```kotlin
// presentation/register/RegisterViewModel.kt
// presentation/profile/ProfileViewModel.kt
// presentation/edit/EditProfileViewModel.kt
```

**¿Qué hacen?**
- Misma estructura que LoginViewModel
- RegisterViewModel: Validaciones más complejas (6 campos)
- ProfileViewModel: Cargar datos del usuario
- EditProfileViewModel: Actualizar perfil

**Lee solo las funciones principales:**
- `register()` en RegisterViewModel
- `cargarPerfil()` en ProfileViewModel
- `actualizarPerfil()` en EditProfileViewModel

---

### 🎨 Paso 5: JETPACK COMPOSE - La UI (20 min)

#### 5.1 - Theme.kt - Tema Material 3
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\presentation\theme\Theme.kt
```

**¿Qué hace?**
- Define los colores de la app (modo claro/oscuro)
- Configura el tema Material Design 3

**Busca:**
- `LightColorScheme` → Colores del modo claro
- `DarkColorScheme` → Colores del modo oscuro
- `UserAppTheme` → Composable que aplica el tema

---

#### 5.2 - LoginActivity.kt - TU PRIMERA PANTALLA COMPOSE ⭐
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\presentation\login\LoginActivity.kt
```

**ESTE ES EL ARCHIVO MÁS IMPORTANTE PARA APRENDER COMPOSE**

**Lee línea por línea:**

**Parte 1: La Activity**
```kotlin
class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {  // ← Aquí empieza Compose (reemplaza setContentView)
            UserAppTheme {  // ← Aplica el tema
                LoginScreen(...)  // ← Tu UI
            }
        }
    }
}
```

**Parte 2: El Composable LoginScreen**
```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToProfile: (Long) -> Unit,
    tokenManager: TokenManager
) {
    // 1. Estados locales (se recompone cuando cambian)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    // 2. Observar estado del ViewModel
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    
    // 3. Efectos secundarios (navegación, toasts)
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is Result.Success -> {
                tokenManager.guardarToken(state.data.token)
                onNavigateToProfile(state.data.user.id)
            }
        }
    }
    
    // 4. UI (lo que se ve en pantalla)
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título
            Text(
                text = "Iniciar Sesión",
                style = MaterialTheme.typography.headlineLarge
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Campo de Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },  // Actualiza el estado
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, null) },
                modifier = Modifier.fillMaxWidth()
            )
            
            // ... más componentes
            
            // Botón
            Button(
                onClick = { viewModel.login(email, password) },
                enabled = loginState !is Result.Loading
            ) {
                if (loginState is Result.Loading) {
                    CircularProgressIndicator(color = White)
                } else {
                    Text("Iniciar Sesión")
                }
            }
        }
    }
}
```

**Entiende cada parte:**

1. **Estados locales (`remember`)**:
   ```kotlin
   var email by remember { mutableStateOf("") }
   ```
   - `remember` → Compose recuerda el valor entre recomposiciones
   - `mutableStateOf("")` → Estado que empieza vacío
   - Cuando cambias `email`, Compose redibuja automáticamente

2. **Observar ViewModel**:
   ```kotlin
   val loginState by viewModel.loginState.collectAsStateWithLifecycle()
   ```
   - Observa el `StateFlow` del ViewModel
   - Cuando el ViewModel cambia el estado, la UI se recompone

3. **LaunchedEffect**:
   ```kotlin
   LaunchedEffect(loginState) { ... }
   ```
   - Se ejecuta cuando `loginState` cambia
   - Usado para navegación, mostrar toast, etc.

4. **Componentes de UI**:
   - `Surface` → Contenedor con fondo
   - `Column` → Apila elementos verticalmente
   - `OutlinedTextField` → Campo de texto con borde
   - `Button` → Botón
   - `Text` → Texto
   - `Spacer` → Espacio vacío
   - `Icon` → Icono

5. **Modifiers**:
   ```kotlin
   Modifier
       .fillMaxSize()      // Ocupa todo el espacio
       .padding(24.dp)     // Margen de 24dp
       .fillMaxWidth()     // Ancho completo
   ```

---

#### 5.3 - RegisterActivity.kt
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\presentation\register\RegisterActivity.kt
```

**¿Qué hace?**
- Formulario de registro con 6 campos
- Misma estructura que LoginActivity

**Busca:**
- 6 estados con `remember { mutableStateOf("") }`
- 6 `OutlinedTextField` (nombre, apellido, email, teléfono, password, confirmar)
- `verticalScroll(rememberScrollState())` → Permite scroll

---

#### 5.4 - ProfileActivity.kt
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\presentation\profile\ProfileActivity.kt
```

**¿Qué hace?**
- Muestra el perfil del usuario
- Carga imagen con Coil (AsyncImage)
- Muestra roles en un Card

**Busca:**
- `AsyncImage` → Carga imagen desde URL
- `InfoRow` → Componente personalizado reutilizable
- `Card` → Tarjeta para mostrar roles

**Componente InfoRow:**
```kotlin
@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row {
        Icon(icon)
        Column {
            Text(label)  // "Email"
            Text(value)  // "user@example.com"
        }
    }
}
```

---

#### 5.5 - EditProfileActivity.kt
```kotlin
// c:\kotlin\prueba\app\src\main\java\com\ejemplo\userapp\presentation\edit\EditProfileActivity.kt
```

**¿Qué hace?**
- Permite editar perfil
- Seleccionar imagen de la galería
- Guardar cambios

**Busca:**
- `rememberLauncherForActivityResult` → Abrir galería
- `ActivityResultContracts.GetContent()` → Selector de archivos
- `SmallFloatingActionButton` → Botón flotante para cambiar foto

**Patrón de selección de imagen:**
```kotlin
val imagePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
) { uri: Uri? ->
    imageUri = uri  // Guardar la URI seleccionada
}

// Usar:
Button(onClick = { imagePickerLauncher.launch("image/*") }) {
    Text("Seleccionar Imagen")
}
```

---

## 🔄 FASE 3: FLUJO COMPLETO DE LA APP

### Paso 6: Sigue el Flujo de Login (15 min)

**Traza paso a paso qué pasa cuando haces login:**

1. **Usuario escribe email y password** en `LoginScreen`
   - Estado local: `var email by remember { mutableStateOf("") }`

2. **Usuario hace click en "Iniciar Sesión"**
   - `Button(onClick = { viewModel.login(email, password) })`

3. **LoginViewModel.login() se ejecuta**
   - Valida email y password
   - `_loginState.value = Result.Loading`

4. **LoginViewModel llama al Repository**
   - `val result = repository.login(email, password)`

5. **Repository llama a la API**
   - `apiService.login(LoginRequest(email, password))`

6. **Retrofit hace la petición HTTP**
   - POST http://10.0.2.2:8080/users/login
   - Body: `{"email": "...", "password": "..."}`

7. **API responde**
   - Success: `{"token": "...", "user": {...}}`
   - Error: Status 400, 401, 500, etc.

8. **Repository convierte respuesta a Result**
   - Success: `Result.Success(response)`
   - Error: `Result.Error("mensaje")`

9. **ViewModel actualiza el estado**
   - `_loginState.value = result`

10. **LoginScreen observa el cambio**
    - `val loginState by viewModel.loginState.collectAsStateWithLifecycle()`
    - Compose detecta el cambio y recompone

11. **LaunchedEffect se ejecuta**
    ```kotlin
    LaunchedEffect(loginState) {
        when (loginState) {
            is Result.Success -> {
                // Guardar token
                tokenManager.guardarToken(state.data.token)
                // Navegar a perfil
                onNavigateToProfile(state.data.user.id)
            }
        }
    }
    ```

12. **Se abre ProfileActivity**
    - Se pasa el `USER_ID` por Intent
    - ProfileViewModel carga los datos del usuario
    - ProfileScreen muestra la información

---

## 🎯 FASE 4: EXPERIMENTAR

### Paso 7: Haz Cambios Pequeños (10 min)

Abre `LoginActivity.kt` y prueba:

1. **Cambiar texto del botón:**
   ```kotlin
   Text("Iniciar Sesión")  // Cambia a
   Text("Login")
   ```

2. **Cambiar color del título:**
   ```kotlin
   Text(
       text = "Iniciar Sesión",
       style = MaterialTheme.typography.headlineLarge,
       color = MaterialTheme.colorScheme.primary  // ← Añade esto
   )
   ```

3. **Añadir más espacio:**
   ```kotlin
   Spacer(modifier = Modifier.height(32.dp))  // Cambia a
   Spacer(modifier = Modifier.height(64.dp))
   ```

4. **Cambiar el padding:**
   ```kotlin
   .padding(24.dp)  // Cambia a
   .padding(32.dp)
   ```

---

## ✅ CHECKLIST DE COMPRENSIÓN

Después de leer todo, deberías poder responder:

### Modelos
- [ ] ¿Qué campos tiene el modelo User?
- [ ] ¿Qué es Result.Loading, Success y Error?
- [ ] ¿Para qué sirve LoginRequest?

### API
- [ ] ¿Cuál es la URL base de la API?
- [ ] ¿Qué endpoint se usa para login?
- [ ] ¿Qué es `suspend` en las funciones?

### Repository
- [ ] ¿Por qué usamos una interfaz + implementación?
- [ ] ¿Qué hace el bloque try-catch?
- [ ] ¿Cuándo devuelve Result.Success vs Result.Error?

### ViewModel
- [ ] ¿Qué es MutableStateFlow vs StateFlow?
- [ ] ¿Para qué sirve viewModelScope.launch?
- [ ] ¿Dónde están las validaciones de email?

### Compose
- [ ] ¿Qué hace `remember { mutableStateOf("") }`?
- [ ] ¿Para qué sirve LaunchedEffect?
- [ ] ¿Cómo se observa un StateFlow en Compose?
- [ ] ¿Qué hace `Modifier.fillMaxWidth()`?
- [ ] ¿Cuál es la diferencia entre Column y Row?

### Flujo
- [ ] ¿Qué pasa cuando hago click en "Iniciar Sesión"?
- [ ] ¿Cómo se guarda el token?
- [ ] ¿Cómo se navega a ProfileActivity?

---

## 🚀 SIGUIENTE PASO: ANDROID STUDIO

Cuando entiendas estos conceptos:

1. **Abre el proyecto en Android Studio**
2. **Ejecuta la app** en el emulador
3. **Pon breakpoints** en el código para ver el flujo
4. **Modifica** componentes y ve los cambios en tiempo real

---

## 📞 ¿DUDAS?

Si algo no entiendes:
1. Vuelve a leer esa sección
2. Busca el archivo mencionado
3. Lee los comentarios en el código
4. Pregunta específicamente qué no entiendes

---

## 🎓 RESUMEN DE ORDEN DE LECTURA

1. ✅ README_COMPOSE.md
2. ✅ INICIO_COMPOSE.md
3. ✅ User.kt, Role.kt, Result.kt
4. ✅ UserApiService.kt, RetrofitClient.kt
5. ✅ UserRepository.kt, UserRepositoryImpl.kt
6. ✅ TokenManager.kt
7. ✅ LoginViewModel.kt (el más importante)
8. ✅ Theme.kt
9. ✅ LoginActivity.kt (el más importante para Compose)
10. ✅ RegisterActivity.kt
11. ✅ ProfileActivity.kt
12. ✅ EditProfileActivity.kt
13. ✅ Flujo completo de Login
14. ✅ Experimentar con cambios

**Tiempo total estimado: 2-3 horas para entenderlo TODO**

¡Tómate tu tiempo! 🚀
