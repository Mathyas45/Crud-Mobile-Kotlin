# 🚀 INICIO RÁPIDO - Jetpack Compose

## ✅ Proyecto Convertido a Jetpack Compose

Tu aplicación ahora usa **Jetpack Compose** en lugar de XML. Aquí está todo lo que necesitas saber para empezar.

---

## 🎯 ¿Qué Cambió?

### ❌ ANTES (XML)
```kotlin
// activity_login.xml (archivo separado)
<EditText android:id="@+id/etEmail" />

// LoginActivity.kt
binding.etEmail.setText("...")
binding.btnLogin.setOnClickListener { }
```

### ✅ AHORA (Compose)
```kotlin
// LoginActivity.kt (todo en un archivo)
@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    OutlinedTextField(
        value = email,
        onValueChange = { email = it }
    )
    Button(onClick = { }) { Text("Login") }
}
```

---

## 📱 PANTALLAS DE LA APP

### 1️⃣ LoginActivity
- **Archivo**: `presentation/login/LoginActivity.kt`
- **UI**: LoginScreen @Composable
- **Componentes**: OutlinedTextField (email, password), Button
- **Estado**: `viewModel.loginState.collectAsStateWithLifecycle()`

### 2️⃣ RegisterActivity
- **Archivo**: `presentation/register/RegisterActivity.kt`
- **UI**: RegisterScreen @Composable
- **Componentes**: 6 campos (nombre, apellido, email, teléfono, contraseña, confirmar)
- **Features**: Validaciones, scroll vertical

### 3️⃣ ProfileActivity
- **Archivo**: `presentation/profile/ProfileActivity.kt`
- **UI**: ProfileScreen @Composable
- **Componentes**: AsyncImage (foto), Card (roles), InfoRow personalizado
- **Features**: Carga de imagen con Coil, muestra roles

### 4️⃣ EditProfileActivity
- **Archivo**: `presentation/edit/EditProfileActivity.kt`
- **UI**: EditProfileScreen @Composable
- **Componentes**: Image picker, campos editables, FloatingActionButton
- **Features**: Seleccionar imagen de galería, guardar cambios

---

## 🎨 COMPONENTES COMPOSE QUE USAMOS

### Inputs
```kotlin
OutlinedTextField(
    value = email,
    onValueChange = { email = it },
    label = { Text("Email") },
    leadingIcon = { Icon(Icons.Default.Email, null) }
)
```

### Buttons
```kotlin
// Botón primario
Button(onClick = { }) { Text("Guardar") }

// Botón secundario
OutlinedButton(onClick = { }) { Text("Cancelar") }

// Botón de texto
TextButton(onClick = { }) { Text("Ir a Login") }
```

### Layouts
```kotlin
Column(
    modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally
) {
    Text("Título")
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = { }) { Text("Click") }
}
```

### Loading
```kotlin
if (state is Result.Loading) {
    CircularProgressIndicator()
}
```

### Imágenes (Coil)
```kotlin
AsyncImage(
    model = user.image,  // URL
    contentDescription = "Foto de perfil",
    modifier = Modifier
        .size(120.dp)
        .clip(CircleShape)
)
```

---

## 🔑 CONCEPTOS ESENCIALES

### 1. Estado con remember
```kotlin
var email by remember { mutableStateOf("") }
// Cuando email cambia, Compose redibuja automáticamente
```

### 2. Observar StateFlow
```kotlin
val loginState by viewModel.loginState.collectAsStateWithLifecycle()
```

### 3. Efectos secundarios
```kotlin
LaunchedEffect(loginState) {
    when (loginState) {
        is Result.Success -> navigateToProfile()
        is Result.Error -> showToast(error)
    }
}
```

### 4. Modifiers (modificadores)
```kotlin
Modifier
    .fillMaxWidth()      // Ancho completo
    .padding(16.dp)      // Espaciado
    .height(56.dp)       // Altura fija
    .clickable { }       // Hacer clickeable
```

---

## 🏃 CÓMO EJECUTAR

### 1. Inicia tu API
```bash
php -S localhost:8080
```

### 2. Abre Android Studio
- File > Open
- Selecciona la carpeta `c:\kotlin\prueba`

### 3. Espera Gradle Sync
Android Studio descargará las dependencias automáticamente.

### 4. Ejecuta la App
- Click en ▶ Run (o Shift + F10)
- Selecciona un emulador o dispositivo

---

## 📦 DEPENDENCIAS PRINCIPALES

```kotlin
// Compose BOM (maneja versiones)
implementation(platform("androidx.compose:compose-bom:2024.02.00"))

// UI Compose
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")
implementation("androidx.activity:activity-compose:1.8.2")

// Imágenes
implementation("io.coil-kt:coil-compose:2.5.0")

// Lifecycle
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
```

---

## 🔍 ESTRUCTURA DEL CÓDIGO

### Activity
```kotlin
class LoginActivity : ComponentActivity() {
    private val viewModel by lazy { /* ... */ }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UserAppTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { /* ... */ }
                )
            }
        }
    }
}
```

### Composable Screen
```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit
) {
    // Estados
    var email by remember { mutableStateOf("") }
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    
    // Efectos
    LaunchedEffect(loginState) { /* ... */ }
    
    // UI
    Surface(modifier = Modifier.fillMaxSize()) {
        Column { /* contenido */ }
    }
}
```

---

## 🎓 APRENDIZAJE PROGRESIVO

### Nivel 1: Entender el Código Actual ✅
1. Abre `LoginActivity.kt`
2. Ve la función `LoginScreen`
3. Observa cómo:
   - `remember { mutableStateOf }` crea estado
   - `OutlinedTextField` vincula el estado
   - `Button` ejecuta acciones
   - `LaunchedEffect` maneja navegación

### Nivel 2: Hacer Pequeños Cambios
1. Cambia el texto de "Iniciar Sesión" a "Login"
2. Cambia el color del botón
3. Añade un nuevo Spacer

### Nivel 3: Crear Componentes Reutilizables
```kotlin
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth()
    )
}
```

### Nivel 4: Entender State Management
- Estados locales con `remember`
- Estados del ViewModel con `StateFlow`
- Cuándo usar cada uno

---

## 🐛 PROBLEMAS COMUNES

### "Unresolved reference: compose"
**Solución**: Sync Gradle
```
File > Sync Project with Gradle Files
```

### "Cannot find symbol: @Composable"
**Solución**: Importar
```kotlin
import androidx.compose.runtime.Composable
```

### La app no se conecta a la API
**Verificar**:
1. API corriendo en puerto 8080
2. URL en `RetrofitClient.kt` es `http://10.0.2.2:8080/`
3. `usesCleartextTraffic="true"` en AndroidManifest

---

## 📖 PRÓXIMOS PASOS

1. **Ejecuta la app** y ve cómo funciona
2. **Lee** `README_COMPOSE.md` para entender Compose a fondo
3. **Experimenta** cambiando textos, colores, tamaños
4. **Crea** tu propio componente @Composable reutilizable
5. **Aprende** más en [developer.android.com/jetpack/compose](https://developer.android.com/jetpack/compose)

---

## 💡 TIPS

### ✅ DO (Hacer)
- Usa `remember` para estados locales de UI
- Usa `LaunchedEffect` para navegación
- Usa `Modifier` para personalizar
- Mantén los @Composable pequeños y reutilizables

### ❌ DON'T (No Hacer)
- No llames funciones suspend directamente en @Composable
- No modifiques estado fuera de callbacks
- No uses variables sin `remember` para UI
- No mezcles lógica de negocio en @Composable

---

## 🎯 CHECKLIST DE INICIO

- [ ] API corriendo en puerto 8080
- [ ] Proyecto abierto en Android Studio
- [ ] Gradle sync completado
- [ ] Emulador o dispositivo conectado
- [ ] App ejecutada exitosamente
- [ ] Login funciona
- [ ] Registro funciona
- [ ] Perfil se muestra
- [ ] Editar perfil funciona

---

## 🌟 ¡ESTÁS LISTO!

Ya tienes una app Android moderna con:
- ✅ Jetpack Compose (lo más nuevo)
- ✅ Arquitectura MVVM (profesional)
- ✅ Material Design 3 (bonito)
- ✅ Retrofit (networking)
- ✅ Coroutines (async)

**¡Ahora solo falta aprender y experimentar! 🚀**

---

## 📚 DOCUMENTACIÓN

- `README.md` - Documentación general
- `README_COMPOSE.md` - Todo sobre Jetpack Compose  👈 **Lee esto**
- `INSTRUCCIONES_ANDROID_STUDIO.md` - Importar proyecto
- `EJEMPLOS_API.md` - Endpoints de la API
- `ARQUITECTURA_VISUAL.md` - Diagramas

**¡Suerte con tu proyecto! 💪**
