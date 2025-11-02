# 📱 UserApp - MVVM con Jetpack Compose

## 🆕 ACTUALIZACIÓN IMPORTANTE

Esta aplicación ahora usa **Jetpack Compose** en lugar de XML para crear la interfaz de usuario. Compose es el framework moderno y recomendado por Google para Android.

---

## 🎨 ¿Qué es Jetpack Compose?

Jetpack Compose es la forma **moderna** de crear interfaces en Android:

### ❌ Antes (con XML)
```kotlin
// activity_login.xml
<EditText
    android:id="@+id/etEmail"
    android:hint="Email" />

// LoginActivity.kt
val email = binding.etEmail.text.toString()
binding.btnLogin.setOnClickListener { ... }
```

### ✅ Ahora (con Compose)
```kotlin
@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    
    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email") }
    )
    
    Button(onClick = { ... }) {
        Text("Iniciar Sesión")
    }
}
```

### 🚀 Ventajas de Compose:
- 📝 **Todo en Kotlin** - No más XML separado
- 🔄 **Recomposición automática** - La UI se actualiza sola cuando cambian los datos
- 🧩 **Componentes reutilizables** - Fácil crear y compartir componentes
- 📦 **40% menos código** - Más conciso y legible
- 🎨 **Previsualizaciones en tiempo real** - Ve cambios sin ejecutar la app
- 🔧 **Más fácil de mantener** - Un solo lenguaje para todo

---

## 📂 ESTRUCTURA CON COMPOSE

```
app/src/main/java/com/ejemplo/userapp/
├── data/                           # CAPA DE DATOS (sin cambios)
│   ├── api/
│   │   ├── UserApiService.kt       # Endpoints REST
│   │   └── RetrofitClient.kt       # Configuración HTTP
│   ├── local/
│   │   └── TokenManager.kt         # Manejo del token
│   ├── models/
│   │   ├── User.kt, Role.kt        # Modelos de datos
│   │   └── Result.kt               # Estados (Loading, Success, Error)
│   └── repository/
│       ├── UserRepository.kt       # Interfaz
│       └── UserRepositoryImpl.kt   # Implementación
│
└── presentation/                   # CAPA DE PRESENTACIÓN (con Compose)
    ├── theme/
    │   └── Theme.kt                # ✨ Tema Material 3
    ├── login/
    │   ├── LoginActivity.kt        # ✨ Activity con setContent { }
    │   └── LoginViewModel.kt       # ViewModel (sin cambios)
    ├── register/
    │   ├── RegisterActivity.kt     # ✨ Compose
    │   └── RegisterViewModel.kt    # ViewModel
    ├── profile/
    │   ├── ProfileActivity.kt      # ✨ Compose
    │   └── ProfileViewModel.kt     # ViewModel
    └── edit/
        ├── EditProfileActivity.kt  # ✨ Compose
        └── EditProfileViewModel.kt # ViewModel
```

**✨ = Archivos modificados para usar Jetpack Compose**

---

## 🏗️ ARQUITECTURA MVVM (sin cambios)

La arquitectura MVVM se mantiene **exactamente igual**. Solo cambia la capa de UI:

```
┌─────────────────────────────────────────┐
│  VIEW (Compose UI) ✨ CAMBIÓ            │
│  @Composable LoginScreen()              │
│  OutlinedTextField, Button, etc.        │
└─────────────────────────────────────────┘
         ↕ observa StateFlow
┌─────────────────────────────────────────┐
│  VIEWMODEL ✅ SIN CAMBIOS                │
│  LoginViewModel                          │
│  - loginState: StateFlow                 │
└─────────────────────────────────────────┘
         ↕ llama
┌─────────────────────────────────────────┐
│  REPOSITORY ✅ SIN CAMBIOS               │
│  UserRepositoryImpl                      │
└─────────────────────────────────────────┘
         ↕ usa
┌─────────────────────────────────────────┐
│  API SERVICE ✅ SIN CAMBIOS              │
│  Retrofit + UserApiService               │
└─────────────────────────────────────────┘
```

**Importante**: Los ViewModels, Repository y API **NO cambian**. MVVM es independiente de la tecnología de UI.

---

## 💡 CONCEPTOS CLAVE DE COMPOSE

### 1. @Composable Functions
Son funciones que crean UI. Se pueden llamar desde otras @Composable:

```kotlin
@Composable
fun Greeting(name: String) {
    Text(text = "Hola, $name!")
}

@Composable
fun MyScreen() {
    Column {
        Greeting("Juan")
        Greeting("María")
    }
}
```

### 2. remember y mutableStateOf
Para crear estados que cambian:

```kotlin
var email by remember { mutableStateOf("") }
// Cuando email cambia, la UI se recompone automáticamente
```

### 3. LaunchedEffect
Para ejecutar código cuando algo cambia (efectos secundarios):

```kotlin
LaunchedEffect(loginState) {
    when (loginState) {
        is Result.Success -> navigateToProfile()
        is Result.Error -> showToast(error.message)
    }
}
```

### 4. collectAsStateWithLifecycle
Para observar StateFlow del ViewModel:

```kotlin
val loginState by viewModel.loginState.collectAsStateWithLifecycle()
```

### 5. setContent { }
Reemplaza a `setContentView()` en Activities:

```kotlin
class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UserAppTheme {  // Tu tema
                LoginScreen()  // Tu UI
            }
        }
    }
}
```

---

## 🎨 EJEMPLO COMPLETO: LoginScreen

```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToProfile: (Long) -> Unit
) {
    // Estados locales
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Observar estado del ViewModel
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()

    // Efectos secundarios
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is Result.Success -> {
                onNavigateToProfile(state.data.user.id)
            }
        }
    }

    // UI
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
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de Contraseña
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Botón de Login
        Button(
            onClick = { viewModel.login(email, password) },
            enabled = loginState !is Result.Loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (loginState is Result.Loading) {
                CircularProgressIndicator(color = Color.White)
            } else {
                Text("Iniciar Sesión")
            }
        }

        // Mostrar error
        if (loginState is Result.Error) {
            Text(
                text = (loginState as Result.Error).message,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
```

---

## 🔧 CONFIGURACIÓN DE GRADLE

### build.gradle.kts (Proyecto)
```kotlin
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
}
```

### build.gradle.kts (App)
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")  // ✨ Plugin de Compose
}

android {
    buildFeatures {
        compose = true  // ✨ Habilitar Compose
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
}

dependencies {
    // Compose BOM (maneja versiones automáticamente)
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    
    // Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    
    // Activity Compose
    implementation("androidx.activity:activity-compose:1.8.2")
    
    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.6")
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    
    // Coil (imágenes) - reemplaza a Glide
    implementation("io.coil-kt:coil-compose:2.5.0")
    
    // Retrofit, Coroutines, etc. (sin cambios)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // ...
}
```

---

## 📚 COMPONENTES COMPOSE USADOS

### Material 3 Components
- **OutlinedTextField** - Campo de texto con borde
- **Button** - Botón principal
- **OutlinedButton** - Botón secundario
- **TextButton** - Botón de texto (sin fondo)
- **Card** - Tarjeta con elevación
- **CircularProgressIndicator** - Spinner de carga
- **Icon** - Iconos de Material

### Layout Components
- **Column** - Apila elementos verticalmente
- **Row** - Apila elementos horizontalmente
- **Box** - Superpone elementos
- **Spacer** - Espacio entre elementos
- **Surface** - Contenedor con fondo

### Modifiers (Modificadores)
```kotlin
Modifier
    .fillMaxSize()           // Ocupa todo el espacio
    .fillMaxWidth()          // Ancho completo
    .padding(24.dp)          // Padding
    .size(120.dp)            // Tamaño fijo
    .height(56.dp)           // Alto específico
    .clip(CircleShape)       // Forma circular
    .background(Color.Blue)  // Color de fondo
    .clickable { }           // Hacer clickeable
```

---

## 🎯 DIFERENCIAS CLAVE XML vs COMPOSE

| Aspecto | XML + ViewBinding | Jetpack Compose |
|---------|------------------|-----------------|
| Lenguaje | XML + Kotlin | Solo Kotlin |
| Archivos | 2 (XML + Activity) | 1 (Activity) |
| Binding | Manual (ViewBinding) | Automático |
| Estado | Imperativo (setText) | Declarativo (value=) |
| Actualización | Manual | Automática (recomposición) |
| Navegación | Intents complejos | Navigation Compose |
| Imágenes | Glide | Coil |
| Testing | Fragment Testing | Compose Testing |

---

## 🚀 CÓMO EJECUTAR

1. **Inicia tu API REST** en el puerto 8080
   ```bash
   php -S localhost:8080
   ```

2. **Abre el proyecto** en Android Studio

3. **Ejecuta la app** (Shift + F10)

4. La app se conectará a `http://10.0.2.2:8080` (localhost del emulador)

---

## 📖 RECURSOS PARA APRENDER COMPOSE

### Documentación Oficial
- [Jetpack Compose](https://developer.android.com/jetpack/compose) - Página oficial
- [Compose Pathway](https://developer.android.com/courses/pathways/compose) - Curso gratis de Google
- [Samples](https://github.com/android/compose-samples) - Ejemplos oficiales

### Tutoriales
- [Compose Tutorial](https://developer.android.com/jetpack/compose/tutorial) - Tutorial básico
- [Thinking in Compose](https://developer.android.com/jetpack/compose/mental-model) - Filosofía de Compose
- [State in Compose](https://developer.android.com/jetpack/compose/state) - Manejo de estado

### Codelabs
- [Basic Layouts](https://developer.android.com/codelabs/jetpack-compose-layouts)
- [State Management](https://developer.android.com/codelabs/jetpack-compose-state)
- [Migration](https://developer.android.com/codelabs/jetpack-compose-migration)

---

## ❓ PREGUNTAS FRECUENTES

### ¿Por qué usar Compose en vez de XML?
Compose es el **futuro de Android**. Google recomienda Compose para todos los proyectos nuevos desde 2021. Es más simple, más potente y más rápido de desarrollar.

### ¿Puedo usar Compose en proyectos existentes con XML?
Sí, Compose es **100% interoperable** con Views/XML. Puedes migrar pantalla por pantalla.

### ¿Es difícil aprender Compose?
Si ya sabes Kotlin, Compose es **más fácil** que XML. El código es más natural e intuitivo.

### ¿Qué pasa con los ViewModels?
Los ViewModels **NO cambian**. Compose solo afecta la capa de UI. La arquitectura MVVM se mantiene igual.

### ¿Debo aprender XML todavía?
Es útil conocerlo para mantener apps antiguas, pero **enfócate en Compose** para proyectos nuevos.

---

## 📝 ARCHIVOS DE DOCUMENTACIÓN

- `README.md` - Documentación principal del proyecto
- `README_COMPOSE.md` - 👈 **Este archivo** - Todo sobre Jetpack Compose
- `INICIO.md` - Guía rápida de inicio
- `INSTRUCCIONES_ANDROID_STUDIO.md` - Cómo importar y ejecutar
- `EJEMPLOS_API.md` - Ejemplos de peticiones a la API
- `ARQUITECTURA_VISUAL.md` - Diagramas de arquitectura

---

## ✨ RESUMEN

1. **Jetpack Compose** = Framework moderno para UI en Android
2. **Todo en Kotlin** = No más XML separado
3. **Declarativo** = Describes cómo se ve, no cómo construirlo
4. **Recomposición automática** = UI se actualiza sola
5. **MVVM no cambia** = Solo cambia la capa de UI
6. **Más simple** = 40% menos código
7. **Recomendación de Google** = Futuro de Android

**¡Es más fácil de lo que parece! 🚀**
