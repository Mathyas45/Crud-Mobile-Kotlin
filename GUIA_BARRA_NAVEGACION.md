# Guía: Barra de Navegación Inferior

## 📋 Resumen

Se ha implementado una **barra de navegación inferior** (Bottom Navigation Bar) reutilizable que permite navegar entre las tres pantallas principales de la app:

- 🧑 **Perfil** (ProfileActivity)
- 👨‍🏫 **Profesores** (ListTeacherActivity)
- 📚 **Materias** (ListSubjectActivity)

## 📂 Archivos Modificados/Creados

### ✅ Nuevo Componente Reutilizable
- `app/src/main/java/com/ejemplo/userapp/ui/components/BottomNavBar.kt`

### ✅ Activities Actualizadas (con barra inferior)
- `presentation/profile/ProfileActivity.kt`
- `presentation/teachers/List/ListTeacherActivity.kt`
- `presentation/subjects2/list/ListSubjectActivity.kt`

## 🎯 ¿Cómo Funciona?

### 1. Componente BottomNavBar

El archivo `BottomNavBar.kt` contiene:

**Sealed Class de Destinos:**
```kotlin
sealed class BottomDestination(val label: String, val icon: ImageVector) {
    data object Profile : BottomDestination("Perfil", Icons.Filled.Person)
    data object Teachers : BottomDestination("Profesores", Icons.Filled.School)
    data object Subjects : BottomDestination("Materias", Icons.Filled.Book)
}
```

**Composable Reutilizable:**
```kotlin
@Composable
fun BottomNavBar(
    currentDestination: BottomDestination,
    onNavigateToProfile: () -> Unit,
    onNavigateToTeachers: () -> Unit,
    onNavigateToSubjects: () -> Unit
)
```

### 2. Integración en Activities

Cada Activity usa `Scaffold` para incluir la barra:

```kotlin
setContent {
    UserAppTheme {
        Scaffold(
            bottomBar = {
                BottomNavBar(
                    currentDestination = BottomDestination.Profile, // o Teachers/Subjects
                    onNavigateToProfile = { /* ... */ },
                    onNavigateToTeachers = { /* ... */ },
                    onNavigateToSubjects = { /* ... */ }
                )
            }
        ) { paddingValues ->
            Box(Modifier.padding(paddingValues)) {
                // Tu pantalla aquí
            }
        }
    }
}
```

### 3. Navegación Entre Pantallas

**Desde ProfileActivity:**
- ✅ Perfil → Ya estás aquí (no hace nada)
- ✅ Profesores → `startActivity(Intent(this, ListTeacherActivity::class.java))`
- ✅ Materias → `startActivity(Intent(this, ListSubjectActivity::class.java))`

**Desde ListTeacherActivity:**
- ✅ Perfil → `finish()` (vuelve a Profile)
- ✅ Profesores → Ya estás aquí (no hace nada)
- ✅ Materias → `startActivity(Intent(this, ListSubjectActivity::class.java))`

**Desde ListSubjectActivity:**
- ✅ Perfil → `finish()` (vuelve a Profile)
- ✅ Profesores → `startActivity(Intent(this, ListTeacherActivity::class.java))`
- ✅ Materias → Ya estás aquí (no hace nada)

## 🚀 ¿Cómo Probarlo?

1. **Compilar el proyecto:**
   ```powershell
   cd c:\kotlin\prueba
   .\gradlew.bat assembleDebug
   ```

2. **Ejecutar en Android Studio:**
   - Click en "Run" (▶️) o `Shift + F10`
   - Inicia sesión con tu usuario
   - Verás la barra inferior en Profile, Teachers y Subjects

3. **Probar la navegación:**
   - Toca cada ícono de la barra
   - La navegación debe ser fluida entre las tres pantallas
   - El ítem actual se resalta en la barra

## 🎨 Características Implementadas

✅ **Componente Reutilizable**: Un solo archivo para toda la barra  
✅ **Íconos Intuitivos**: Person (Perfil), School (Profesores), Book (Materias)  
✅ **Estado Seleccionado**: Resalta visualmente la pantalla actual  
✅ **Navegación Inteligente**: No navega si ya estás en esa pantalla  
✅ **Sin Pérdida de Funcionalidad**: Todos los botones originales siguen funcionando  
✅ **Comentarios Claros**: Código bien documentado para aprender  

## 🔮 Mejoras Futuras (Opcionales)

### 1. **Navegación con Navigation Component**
En lugar de múltiples Activities, usar un solo Activity con Navigation Compose:

```kotlin
// Reemplazar Activities por Composables y NavHost
NavHost(navController, startDestination = "profile") {
    composable("profile") { ProfileScreen(...) }
    composable("teachers") { ListTeacherScreen(...) }
    composable("subjects") { ListSubjectScreen(...) }
}
```

**Ventajas**: 
- Mejor rendimiento (menos Activities)
- Transiciones animadas automáticas
- Back stack más controlable

### 2. **Badges (Notificaciones)**
Agregar contador de notificaciones:

```kotlin
NavigationBarItem(
    badge = {
        Badge { Text("3") } // 3 profesores nuevos
    },
    // ...
)
```

### 3. **ViewModel Compartido**
Para mantener estado entre pantallas:

```kotlin
val sharedViewModel: SharedViewModel = viewModel(LocalContext.current as ComponentActivity)
```

### 4. **Animaciones de Transición**
Agregar efectos al cambiar de pantalla:

```kotlin
AnimatedNavHost(
    navController = navController,
    enterTransition = { slideInHorizontally() },
    exitTransition = { slideOutHorizontally() }
)
```

### 5. **Más Destinos**
Fácil agregar nuevas pantallas:

```kotlin
// En BottomDestination
data object Grades : BottomDestination("Notas", Icons.Filled.Grade)

// En BottomNavBar
NavigationBarItem(
    selected = currentDestination is BottomDestination.Grades,
    onClick = onNavigateToGrades,
    icon = { Icon(BottomDestination.Grades.icon, ...) },
    label = { Text(BottomDestination.Grades.label) }
)
```

### 6. **Persistencia de Estado**
Guardar la última pantalla visitada:

```kotlin
// Con SharedPreferences o DataStore
dataStore.updateData { preferences ->
    preferences.copy(lastDestination = "teachers")
}
```

## 🧪 Arquitectura MVVM Aplicada

La barra de navegación sigue los principios MVVM:

- **View (Composables)**: `BottomNavBar`, cada `Screen`
- **ViewModel**: Cada pantalla tiene su ViewModel (ProfileViewModel, etc.)
- **Model**: Los datos vienen de Repositories (UserRepository, TeacherRepository, etc.)

La barra **no tiene lógica de negocio**, solo maneja navegación (UI), lo cual es correcto en MVVM.

## 📚 Recursos para Aprender Más

- [Navigation Compose (oficial)](https://developer.android.com/jetpack/compose/navigation)
- [Bottom Navigation (Material 3)](https://m3.material.io/components/navigation-bar/overview)
- [MVVM en Android](https://developer.android.com/topic/architecture)
- [Scaffold en Compose](https://developer.android.com/jetpack/compose/layouts/material#scaffold)

## ❓ Preguntas Frecuentes

**P: ¿Por qué usar `finish()` en lugar de `startActivity()` para Profile?**  
R: Porque Profile es la pantalla "base". Al hacer `finish()` en Teachers/Subjects, automáticamente vuelves a Profile sin crear una nueva instancia.

**P: ¿Puedo usar esta barra en otras Activities (como CreateTeacherActivity)?**  
R: Sí, pero generalmente NO se recomienda. Las pantallas de creación/edición suelen ser "modales" sin barra inferior.

**P: ¿Cómo cambio los colores de la barra?**  
R: Los colores se toman automáticamente del tema MaterialTheme. Modifica `UserAppTheme` en `theme/Theme.kt`.

**P: ¿Funciona con Android 7 (API 24)?**  
R: Sí, Material 3 y Compose son compatibles con minSdk 24 (definido en build.gradle.kts).

---

**¡Ya tienes una barra de navegación inferior funcional y lista para usar!** 🎉

Si quieres implementar alguna de las mejoras futuras, avísame y te ayudo a hacerlo paso a paso.
