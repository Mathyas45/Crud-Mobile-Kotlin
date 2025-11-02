# 🏗️ ARQUITECTURA MVVM - GUÍA VISUAL

Esta guía te ayudará a entender visualmente cómo funciona la arquitectura MVVM en esta app.

---

## 📊 DIAGRAMA DE CAPAS

```
┌─────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                       │
│                       (Vista + ViewModel)                    │
│                                                              │
│  ┌──────────────┐  observa   ┌──────────────┐              │
│  │   Activity   │ ────────→  │  ViewModel   │              │
│  │   (Vista)    │            │   (Lógica)   │              │
│  └──────────────┘            └──────┬───────┘              │
│         │                            │                       │
│         │ clicks, input              │ llama                │
│         ↓                            ↓                       │
└─────────────────────────────────────────────────────────────┘
                                       │
┌─────────────────────────────────────┼────────────────────────┐
│                    DOMAIN LAYER      │                        │
│                  (Reglas de Negocio) │                        │
│                                      │                        │
│                         ┌────────────↓────────┐              │
│                         │  UserRepository     │              │
│                         │   (Interface)       │              │
│                         └─────────────────────┘              │
│                                      │                        │
└──────────────────────────────────────┼────────────────────────┘
                                       │ implementa
┌──────────────────────────────────────┼────────────────────────┐
│                     DATA LAYER       │                        │
│                 (Acceso a Datos)     │                        │
│                                      │                        │
│  ┌───────────────────────────────────↓──────────────────┐    │
│  │           UserRepositoryImpl                         │    │
│  └──────────────────┬────────────────────┬──────────────┘    │
│                     │                    │                    │
│                     ↓                    ↓                    │
│          ┌──────────────────┐  ┌──────────────────┐          │
│          │  RetrofitClient  │  │   TokenManager   │          │
│          │   (API Service)  │  │ (SharedPrefs)    │          │
│          └────────┬─────────┘  └──────────────────┘          │
│                   │                                           │
└───────────────────┼───────────────────────────────────────────┘
                    │ HTTP
                    ↓
          ┌──────────────────┐
          │  SERVIDOR (API)  │
          │   Backend PHP    │
          └──────────────────┘
```

---

## 🔄 FLUJO DE DATOS DETALLADO

### Ejemplo: Usuario hace Login

```
1. VISTA (LoginActivity)
   │
   │ Usuario escribe email y password
   │ Presiona botón "Login"
   │
   └─→ binding.btnLogin.setOnClickListener {
           viewModel.login(email, password)
       }

2. VIEWMODEL (LoginViewModel)
   │
   │ Recibe email y password
   │
   ├─→ Valida los campos
   │   ├─ Email no vacío
   │   ├─ Email contiene @
   │   ├─ Password no vacío
   │   └─ Password >= 6 caracteres
   │
   ├─→ Si válido: actualiza estado a Loading
   │   _loginState.value = Result.Loading
   │
   └─→ Llama al Repository
       repository.login(LoginRequest(email, password))

3. REPOSITORY (UserRepositoryImpl)
   │
   │ Recibe LoginRequest
   │
   └─→ Llama a la API
       val response = apiService.login(loginRequest)

4. API SERVICE (UserApiService + RetrofitClient)
   │
   │ Retrofit convierte la llamada a HTTP
   │
   ├─→ Construye la petición:
   │   POST http://10.0.2.2:8080/users/login
   │   Content-Type: application/json
   │   Body: {"email":"...","password":"..."}
   │
   └─→ Envía la petición al servidor

5. SERVIDOR (Tu Backend PHP)
   │
   │ Recibe la petición
   │
   ├─→ Valida credenciales en base de datos
   │
   └─→ Devuelve respuesta:
       200 OK
       {"token":"Bearer xxx","user":{...}}

6. API SERVICE
   │
   │ Recibe respuesta HTTP
   │
   └─→ Retrofit convierte JSON a LoginResponse
       LoginResponse(token="Bearer xxx", user=User(...))

7. REPOSITORY
   │
   │ Recibe LoginResponse
   │
   ├─→ Si response.isSuccessful
   │   └─→ return response.body()
   │
   └─→ Si no
       └─→ return null

8. VIEWMODEL
   │
   │ Recibe LoginResponse o null
   │
   ├─→ Si != null (éxito)
   │   └─→ _loginState.value = Result.Success(response)
   │
   └─→ Si null (error)
       └─→ _loginState.value = Result.Error("...")

9. VISTA (LoginActivity)
   │
   │ Observa cambio en loginState
   │
   ├─→ when (state) {
   │       is Result.Loading -> mostrarCargando()
   │       is Result.Success -> {
   │           tokenManager.guardarToken(state.data.token)
   │           navegarAPerfil()
   │       }
   │       is Result.Error -> mostrarError(state.message)
   │   }
   │
   └─→ UI se actualiza automáticamente
```

---

## 📦 RESPONSABILIDADES DE CADA CAPA

### 🎨 PRESENTATION (Vista + ViewModel)

#### Activity (Vista):
✅ **SÍ hace:**
- Muestra datos en pantalla
- Captura eventos del usuario (clicks, texto)
- Observa el ViewModel
- Actualiza la UI según el estado
- Navega entre pantallas
- Muestra loading/errores

❌ **NO hace:**
- Lógica de negocio
- Validaciones
- Llamadas a APIs
- Acceso a base de datos
- Procesamiento de datos

#### ViewModel:
✅ **SÍ hace:**
- Valida datos de entrada
- Maneja estados (Loading, Success, Error)
- Llama al Repository
- Procesa respuestas
- Expone datos a la Vista con StateFlow
- Sobrevive a cambios de configuración

❌ **NO hace:**
- Acceso directo a APIs
- Acceso directo a base de datos
- Referencia a Views o Activities
- Navegación entre pantallas

---

### 🎯 DOMAIN (Reglas de Negocio)

#### Repository Interface:
✅ **SÍ hace:**
- Define QUÉ operaciones existen
- Abstrae el origen de datos
- Independiente de implementación

❌ **NO hace:**
- Implementación real
- Llamadas a APIs
- Acceso a base de datos

---

### 💾 DATA (Acceso a Datos)

#### Repository Implementation:
✅ **SÍ hace:**
- Implementa la interface del Repository
- Llama a fuentes de datos (API, DB)
- Maneja errores de red/BD
- Procesa respuestas
- Devuelve datos al ViewModel

❌ **NO hace:**
- Lógica de negocio
- Validaciones de UI
- Referencia a Views

#### API Service:
✅ **SÍ hace:**
- Define endpoints HTTP
- Especifica métodos (GET, POST, etc.)
- Define estructura de requests/responses

❌ **NO hace:**
- Lógica de negocio
- Procesamiento de datos

#### TokenManager:
✅ **SÍ hace:**
- Guarda token en SharedPreferences
- Recupera token guardado
- Elimina token (logout)

❌ **NO hace:**
- Validación de token
- Llamadas a API

---

## 🎭 PATRONES UTILIZADOS

### 1. **MVVM (Model-View-ViewModel)**
Separa UI de lógica de negocio.

### 2. **Repository Pattern**
Abstrae el acceso a datos.

### 3. **Observer Pattern**
La Vista observa cambios en el ViewModel (StateFlow).

### 4. **Singleton Pattern**
RetrofitClient es un singleton (solo una instancia).

### 5. **Dependency Injection (Manual)**
El ViewModel recibe el Repository por constructor.

---

## 🔑 CONCEPTOS CLAVE EXPLICADOS

### StateFlow vs LiveData

```kotlin
// StateFlow (usado en esta app)
private val _loginState = MutableStateFlow<Result<LoginResponse>?>(null)
val loginState: StateFlow<Result<LoginResponse>?> = _loginState

// Ventajas:
// ✅ Más moderno
// ✅ Funciona con Coroutines
// ✅ Siempre tiene un valor
// ✅ Menos verboso
```

```kotlin
// LiveData (alternativa)
private val _loginState = MutableLiveData<Result<LoginResponse>?>()
val loginState: LiveData<Result<LoginResponse>?> = _loginState

// Ventajas:
// ✅ Lifecycle-aware (se pausa cuando la Activity no está visible)
// ✅ Más antiguo = más documentación
```

---

### Coroutines

```kotlin
// Sin Coroutines (código bloqueante)
fun login(email: String, password: String) {
    val response = apiService.login(...)  // ❌ BLOQUEA el hilo principal
    // La UI se congela hasta que termina la petición
}

// Con Coroutines (código asíncrono)
fun login(email: String, password: String) {
    viewModelScope.launch {  // ✅ Se ejecuta en background
        val response = apiService.login(...)
        // La UI sigue respondiendo mientras se hace la petición
    }
}
```

---

### Sealed Class (Result)

```kotlin
sealed class Result<out T> {
    object Loading : Result<Nothing>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

// Ventaja: el compilador sabe TODOS los casos posibles
when (result) {
    is Result.Loading -> // ...
    is Result.Success -> // ...
    is Result.Error -> // ...
    // No necesitas "else" - el compilador verifica que cubres todos los casos
}
```

---

## 📐 PRINCIPIOS SOLID APLICADOS

### ✅ S - Single Responsibility (Responsabilidad Única)
Cada clase tiene UNA sola razón para cambiar:
- Activity → UI
- ViewModel → Lógica de presentación
- Repository → Acceso a datos

### ✅ O - Open/Closed (Abierto/Cerrado)
Abierto para extensión, cerrado para modificación:
- Puedes agregar nuevos endpoints sin cambiar el Repository existente

### ✅ L - Liskov Substitution (Sustitución de Liskov)
Puedes reemplazar UserRepositoryImpl con otra implementación (ej: FakeRepository para tests)

### ✅ I - Interface Segregation (Segregación de Interfaces)
UserRepository solo expone métodos necesarios

### ✅ D - Dependency Inversion (Inversión de Dependencias)
ViewModel depende de la INTERFACE UserRepository, no de la implementación

---

## 🎓 VENTAJAS DE ESTA ARQUITECTURA

✅ **Testeable**: Puedes probar cada capa por separado  
✅ **Mantenible**: Código organizado y fácil de entender  
✅ **Escalable**: Fácil agregar nuevas features  
✅ **Reusable**: Componentes independientes  
✅ **Separación de concerns**: Cada parte hace lo suyo  
✅ **Sobrevive a cambios**: ViewModel no se destruye al rotar pantalla  

---

## 🚀 PRÓXIMOS PASOS PARA MEJORAR

1. **Inyección de Dependencias con Hilt/Dagger**
   - Automático en lugar de manual
   - Mejor para proyectos grandes

2. **Use Cases (Clean Architecture)**
   - Capa entre ViewModel y Repository
   - Una clase por operación (LoginUseCase, RegisterUseCase)

3. **Base de datos local con Room**
   - Caché de datos
   - Modo offline

4. **Manejo de errores más robusto**
   - Sealed class para diferentes tipos de error
   - Retry automático

5. **Testing**
   - Unit tests para ViewModels
   - Integration tests para Repository
   - UI tests para Activities

---

¡Ahora tienes una comprensión visual completa de la arquitectura MVVM! 🎉
