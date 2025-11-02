# 📱 UserApp - Aplicación Android con MVVM

Aplicación Android en Kotlin que consume una API REST de usuarios y roles usando arquitectura MVVM limpia.

---

## 🎯 ¿QUÉ ES MVVM?

**MVVM = Model - View - ViewModel**

Es un patrón de arquitectura que separa la aplicación en 3 capas:

1. **MODEL (Modelo)**: Los datos (User, Role, etc.)
2. **VIEW (Vista)**: Lo que el usuario ve (Activities, Layouts XML)
3. **VIEWMODEL**: La lógica entre la vista y los datos

### Ventajas de MVVM:
✅ **Separación de responsabilidades** - Cada parte tiene un trabajo específico  
✅ **Testeable** - Puedes probar la lógica sin la UI  
✅ **Mantenible** - Fácil de entender y modificar  
✅ **Sobrevive a cambios de configuración** - El ViewModel no se destruye al rotar la pantalla  

---

## 📂 ESTRUCTURA DEL PROYECTO

```
app/
├── data/                          # CAPA DE DATOS
│   ├── api/                       # Comunicación con la API
│   │   ├── RetrofitClient.kt      # Configuración de Retrofit
│   │   └── UserApiService.kt      # Endpoints de la API
│   ├── local/                     # Almacenamiento local
│   │   └── TokenManager.kt        # Guardar/obtener token
│   ├── models/                    # Modelos de datos
│   │   ├── User.kt                # Modelo de usuario
│   │   ├── Role.kt                # Modelo de rol
│   │   ├── LoginRequest.kt        # Request de login
│   │   ├── CreateUserRequest.kt   # Request de registro
│   │   ├── LoginResponse.kt       # Response de login/registro
│   │   └── Result.kt              # Estados (Loading, Success, Error)
│   └── repository/                # Implementación del Repository
│       └── UserRepositoryImpl.kt  # Lógica de acceso a datos
│
├── domain/                        # CAPA DE DOMINIO (Reglas de negocio)
│   └── repository/
│       └── UserRepository.kt      # Interface del Repository
│
└── presentation/                  # CAPA DE PRESENTACIÓN (UI)
    ├── login/
    │   ├── LoginActivity.kt       # Activity de login
    │   └── LoginViewModel.kt      # Lógica de login
    ├── register/
    │   ├── RegisterActivity.kt    # Activity de registro
    │   └── RegisterViewModel.kt   # Lógica de registro
    ├── profile/
    │   ├── ProfileActivity.kt     # Activity de perfil
    │   └── ProfileViewModel.kt    # Lógica de perfil
    └── edit/
        ├── EditProfileActivity.kt # Activity de editar perfil
        └── EditProfileViewModel.kt# Lógica de edición
```

---

## 🔄 FLUJO DE DATOS EN MVVM

```
┌─────────────┐
│   VIEW      │  1. Usuario escribe email y password
│  (Activity) │  2. Presiona botón "Login"
└──────┬──────┘
       │ 3. Llama a viewModel.login(email, password)
       ↓
┌─────────────┐
│  VIEWMODEL  │  4. Valida los datos
│             │  5. Actualiza estado a Loading
│             │  6. Llama a repository.login()
└──────┬──────┘
       │ 7. Pide datos al Repository
       ↓
┌─────────────┐
│ REPOSITORY  │  8. Llama a la API (RetrofitClient)
│             │  9. Recibe respuesta
│             │  10. Devuelve datos al ViewModel
└──────┬──────┘
       │
       ↓
┌─────────────┐
│  VIEWMODEL  │  11. Procesa la respuesta
│             │  12. Actualiza estado a Success o Error
└──────┬──────┘
       │ 13. Emite el nuevo estado
       ↓
┌─────────────┐
│   VIEW      │  14. Observa el cambio de estado
│  (Activity) │  15. Actualiza la UI (muestra datos o error)
└─────────────┘
```

---

## 📖 ORDEN DE REVISIÓN PARA APRENDER

### PASO 1️⃣: Entiende los MODELOS DE DATOS
**Archivos a revisar:**
1. `data/models/Result.kt` - Estados de las operaciones
2. `data/models/Role.kt` - Modelo de rol
3. `data/models/User.kt` - Modelo de usuario
4. `data/models/LoginRequest.kt` - Request de login
5. `data/models/CreateUserRequest.kt` - Request de registro
6. `data/models/LoginResponse.kt` - Response de login/registro

**¿Por qué empezar aquí?**  
Los modelos son la base - debes entender QUÉ datos maneja la app.

---

### PASO 2️⃣: Entiende la COMUNICACIÓN con la API
**Archivos a revisar:**
1. `data/api/UserApiService.kt` - Define los endpoints
2. `data/api/RetrofitClient.kt` - Configura Retrofit

**¿Qué aprenderás?**  
Cómo se definen las peticiones HTTP y cómo Retrofit las convierte en código Kotlin.

---

### PASO 3️⃣: Entiende el ALMACENAMIENTO LOCAL
**Archivos a revisar:**
1. `data/local/TokenManager.kt` - Guardar/obtener token

**¿Qué aprenderás?**  
Cómo guardar datos simples (como el token) en el dispositivo usando SharedPreferences.

---

### PASO 4️⃣: Entiende el REPOSITORY (Patrón Repositorio)
**Archivos a revisar:**
1. `domain/repository/UserRepository.kt` - Interface (contrato)
2. `data/repository/UserRepositoryImpl.kt` - Implementación

**¿Qué aprenderás?**  
El Repository es el intermediario entre el ViewModel y la API. Abstrae de DÓNDE vienen los datos.

---

### PASO 5️⃣: Entiende el VIEWMODEL
**Archivos a revisar (en orden):**
1. `presentation/login/LoginViewModel.kt` - Lógica de login
2. `presentation/register/RegisterViewModel.kt` - Lógica de registro
3. `presentation/profile/ProfileViewModel.kt` - Lógica de perfil
4. `presentation/edit/EditProfileViewModel.kt` - Lógica de edición

**¿Qué aprenderás?**  
- Cómo se validan los datos
- Cómo se manejan los estados (Loading, Success, Error)
- Cómo se llama al Repository
- Cómo se usa StateFlow para emitir estados

---

### PASO 6️⃣: Entiende las VISTAS (Layouts XML)
**Archivos a revisar:**
1. `res/layout/activity_login.xml` - Formulario de login
2. `res/layout/activity_register.xml` - Formulario de registro
3. `res/layout/activity_profile.xml` - Pantalla de perfil
4. `res/layout/activity_edit_profile.xml` - Formulario de edición

**¿Qué aprenderás?**  
Cómo se estructuran las pantallas con Material Design Components.

---

### PASO 7️⃣: Entiende las ACTIVITIES (Vista)
**Archivos a revisar (en orden):**
1. `presentation/login/LoginActivity.kt` - Pantalla de login
2. `presentation/register/RegisterActivity.kt` - Pantalla de registro
3. `presentation/profile/ProfileActivity.kt` - Pantalla de perfil
4. `presentation/edit/EditProfileActivity.kt` - Pantalla de edición

**¿Qué aprenderás?**  
- Cómo se inicializa ViewBinding
- Cómo se crean los ViewModels
- Cómo se observan los estados con StateFlow
- Cómo se navega entre pantallas
- Cómo se maneja la selección de imágenes

---

### PASO 8️⃣: Entiende la CONFIGURACIÓN
**Archivos a revisar:**
1. `app/build.gradle.kts` - Dependencias del proyecto
2. `AndroidManifest.xml` - Permisos y Activities registradas

**¿Qué aprenderás?**  
Qué librerías se usan y cómo se configura la app.

---

## 🎬 FLUJO COMPLETO DE LA APP

### FLUJO DE LOGIN:

1. **Usuario abre la app** → Se muestra `LoginActivity`
2. **Usuario escribe email y password** → Capturado por `EditText`
3. **Usuario presiona "Login"** → `LoginActivity` llama a `viewModel.login()`
4. **LoginViewModel valida los datos** → Si son válidos, continúa
5. **LoginViewModel actualiza estado a Loading** → `LoginActivity` muestra `ProgressBar`
6. **LoginViewModel llama a repository.login()** → `UserRepositoryImpl` hace la petición HTTP
7. **RetrofitClient hace la petición POST** → Envía `LoginRequest` a `/users/login`
8. **Servidor responde** → Devuelve `LoginResponse` (token + user)
9. **Repository devuelve datos al ViewModel** → O null si hubo error
10. **ViewModel actualiza estado a Success o Error** → Emite el nuevo estado
11. **LoginActivity observa el cambio** → Recibe Success o Error
12. **Si Success:**
    - Guarda el token con `TokenManager`
    - Navega a `ProfileActivity`
13. **Si Error:**
    - Muestra mensaje de error al usuario

### FLUJO DE REGISTRO:

Similar al login, pero con más campos y llama a `/users/create`.

### FLUJO DE PERFIL:

1. **ProfileActivity se crea** → Obtiene `userId` del Intent
2. **Obtiene el token** → Desde `TokenManager`
3. **Llama a viewModel.cargarPerfil()** → Pasa userId y token
4. **ProfileViewModel llama a repository.getProfile()** → Petición GET con token
5. **Servidor responde con User** → Datos del usuario
6. **ProfileActivity observa Success** → Muestra nombre, email, teléfono, roles, imagen

### FLUJO DE EDICIÓN:

1. **Usuario presiona "Editar Perfil"** → Navega a `EditProfileActivity`
2. **Usuario modifica datos y selecciona imagen** → `ActivityResultLauncher` abre la galería
3. **Usuario presiona "Guardar"** → `EditProfileActivity` llama a `viewModel.actualizarPerfil()`
4. **EditProfileViewModel convierte datos** → Texto a `RequestBody`, imagen a `MultipartBody.Part`
5. **Llama a repository.updateProfile()** → Petición PUT multipart
6. **Servidor responde con User actualizado** → Nuevos datos
7. **EditProfileActivity observa Success** → Muestra mensaje y vuelve a `ProfileActivity`
8. **ProfileActivity se reactiva (onResume)** → Recarga el perfil automáticamente

---

## 🔑 CONCEPTOS CLAVE

### StateFlow vs LiveData:
- **StateFlow**: Más moderno, de Kotlin Coroutines, siempre tiene un valor
- **LiveData**: De Android, lifecycle-aware

En esta app usamos **StateFlow** porque es más moderno y funciona mejor con Coroutines.

### ViewBinding:
Genera una clase de binding por cada layout XML, con referencias type-safe a todas las vistas.

### Coroutines:
Ejecutan código asíncrono sin bloquear el hilo principal. `suspend` marca funciones que deben ejecutarse en una coroutine.

### Retrofit:
Convierte una interface con anotaciones en código real que hace peticiones HTTP.

### Repository Pattern:
Abstrae el origen de los datos. El ViewModel no sabe si los datos vienen de la API, base de datos local, o caché.

---

## 🚀 CÓMO USAR ESTA APP

### 1. Abre el proyecto en Android Studio
```
File → Open → Selecciona la carpeta "prueba"
```

### 2. Espera a que Gradle sincronice
Android Studio descargará todas las dependencias automáticamente.

### 3. Asegúrate de tener tu servidor corriendo
```
http://localhost:8080
```

### 4. Ejecuta la app en un emulador
- El emulador usará `http://10.0.2.2:8080` para acceder a tu localhost
- Si usas un dispositivo físico, cambia la IP en `RetrofitClient.kt`

### 5. Prueba el flujo completo
1. Regístrate con datos válidos
2. Inicia sesión
3. Ve tu perfil
4. Edita tu perfil
5. Cierra sesión

---

## 📝 NOTAS IMPORTANTES

### ⚠️ usesCleartextTraffic="true"
En `AndroidManifest.xml` está habilitado para permitir HTTP (no seguro).  
**En producción, SIEMPRE usa HTTPS.**

### 🔄 Token Bearer
El token se guarda con formato "Bearer xxx". Asegúrate de que tu servidor lo espere así.

### 📸 Selección de Imágenes
Usa `ActivityResultContracts.GetContent()` para Android 10+.  
Para Android 13+, necesitas el permiso `READ_MEDIA_IMAGES`.

### 🌐 IP del Emulador
- `10.0.2.2` = localhost de tu PC desde el emulador
- Si no funciona, usa tu IP local (ej: `192.168.1.100:8080`)

---

## 🎓 PRÓXIMOS PASOS PARA APRENDER

1. **Agrega pruebas unitarias** → Crea un `FakeRepository` para probar los ViewModels
2. **Implementa Room** → Base de datos local para modo offline
3. **Agrega Hilt/Dagger** → Inyección de dependencias
4. **Usa Jetpack Compose** → UI moderna declarativa (en lugar de XML)
5. **Implementa paginación** → Si tienes listas grandes de datos
6. **Agrega WorkManager** → Tareas en background
7. **Implementa Firebase** → Push notifications, Analytics, Crashlytics

---

## 📚 RECURSOS PARA SEGUIR APRENDIENDO

- [Documentación oficial de Android](https://developer.android.com)
- [Guía de MVVM](https://developer.android.com/topic/architecture)
- [Retrofit](https://square.github.io/retrofit/)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design](https://material.io/develop/android)

---

## 💡 CONSEJOS FINALES

✅ **Lee los comentarios** - Cada archivo está super documentado  
✅ **Experimenta** - Cambia cosas y ve qué pasa  
✅ **Usa el debugger** - Pon breakpoints y sigue el flujo  
✅ **Revisa los logs** - El `HttpLoggingInterceptor` muestra todas las peticiones HTTP  
✅ **Pregunta** - La comunidad de Android es muy activa  

---

¡Éxito con tu aprendizaje de Android y MVVM! 🚀
