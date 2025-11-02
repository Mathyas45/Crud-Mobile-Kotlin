# ✅ CHECKLIST DE VERIFICACIÓN

Usa esta lista para verificar que todo esté configurado correctamente antes de ejecutar la app.

---

## 📋 ANTES DE COMPILAR

### Archivos de Configuración
- [ ] `build.gradle.kts` (raíz del proyecto) existe
- [ ] `settings.gradle.kts` existe
- [ ] `gradle.properties` existe
- [ ] `app/build.gradle.kts` existe
- [ ] `app/proguard-rules.pro` existe

### AndroidManifest
- [ ] `app/src/main/AndroidManifest.xml` existe
- [ ] Tiene `<uses-permission android:name="android.permission.INTERNET" />`
- [ ] Tiene `usesCleartextTraffic="true"` en `<application>`
- [ ] LoginActivity tiene `android:exported="true"`
- [ ] LoginActivity tiene intent-filter con MAIN y LAUNCHER
- [ ] RegisterActivity está declarada
- [ ] ProfileActivity está declarada
- [ ] EditProfileActivity está declarada

### Código Fuente
- [ ] Carpeta `app/src/main/java/com/ejemplo/userapp/` existe
- [ ] Subcarpeta `data/api/` existe con 2 archivos
- [ ] Subcarpeta `data/local/` existe con 1 archivo
- [ ] Subcarpeta `data/models/` existe con 6 archivos
- [ ] Subcarpeta `data/repository/` existe con 1 archivo
- [ ] Subcarpeta `domain/repository/` existe con 1 archivo
- [ ] Subcarpeta `presentation/login/` existe con 2 archivos
- [ ] Subcarpeta `presentation/register/` existe con 2 archivos
- [ ] Subcarpeta `presentation/profile/` existe con 2 archivos
- [ ] Subcarpeta `presentation/edit/` existe con 2 archivos

### Recursos (Layouts)
- [ ] `app/src/main/res/layout/activity_login.xml` existe
- [ ] `app/src/main/res/layout/activity_register.xml` existe
- [ ] `app/src/main/res/layout/activity_profile.xml` existe
- [ ] `app/src/main/res/layout/activity_edit_profile.xml` existe

### Recursos (Values)
- [ ] `app/src/main/res/values/strings.xml` existe
- [ ] `app/src/main/res/values/themes.xml` existe
- [ ] `app/src/main/res/values/styles.xml` existe

### Recursos (XML)
- [ ] `app/src/main/res/xml/backup_rules.xml` existe
- [ ] `app/src/main/res/xml/data_extraction_rules.xml` existe

---

## 🔧 CONFIGURACIÓN EN ANDROID STUDIO

### Gradle
- [ ] Android Studio sincronizó Gradle sin errores
- [ ] No hay errores en la pestaña "Build"
- [ ] Se descargaron todas las dependencias

### SDK
- [ ] Android SDK 34 está instalado
- [ ] Build Tools 34 está instalado
- [ ] Platform Tools está actualizado

### ViewBinding
- [ ] ViewBinding está habilitado en `app/build.gradle.kts`
- [ ] La línea `buildFeatures { viewBinding = true }` existe

---

## 🌐 CONFIGURACIÓN DEL BACKEND

### Servidor
- [ ] El servidor backend está corriendo
- [ ] El puerto es 8080
- [ ] Puedes acceder a `http://localhost:8080` desde tu navegador

### API Endpoints
- [ ] Endpoint `POST /users/create` funciona
- [ ] Endpoint `POST /users/login` funciona
- [ ] Endpoint `GET /users/{id}` funciona
- [ ] Endpoint `PUT /users/{id}` funciona

### Respuestas de API
- [ ] Login devuelve `{"token":"Bearer xxx","user":{...}}`
- [ ] Register devuelve `{"token":"Bearer xxx","user":{...}}`
- [ ] GetProfile devuelve `{"id":1,"name":"...","roles":[...]}`
- [ ] UpdateProfile devuelve el usuario actualizado
- [ ] El token tiene formato "Bearer " con espacio

### CORS (si aplica)
- [ ] El backend permite peticiones desde el emulador
- [ ] Headers CORS están configurados
- [ ] No hay errores de CORS en el navegador/logcat

---

## 📱 DISPOSITIVO/EMULADOR

### Emulador Android
- [ ] Emulador creado con API 24 o superior
- [ ] Emulador está ejecutándose
- [ ] Tiene conexión a Internet
- [ ] Puedes acceder a `http://10.0.2.2:8080` desde el navegador del emulador

### Dispositivo Físico (si usas uno)
- [ ] Depuración USB habilitada
- [ ] Conectado a la misma red WiFi que tu PC
- [ ] Cambiaste la IP en `RetrofitClient.kt` a tu IP local
- [ ] Probaste acceder a `http://TU_IP:8080` desde el navegador del dispositivo

---

## 🔍 VERIFICACIÓN DE CÓDIGO

### RetrofitClient.kt
- [ ] BASE_URL es `http://10.0.2.2:8080/` (emulador) o tu IP local (dispositivo)
- [ ] Termina con `/` (slash final)
- [ ] HttpLoggingInterceptor está configurado

### TokenManager.kt
- [ ] Usa `Context.MODE_PRIVATE`
- [ ] Guarda el token con clave "auth_token"

### ViewModels
- [ ] Extienden de `ViewModel`
- [ ] Usan `viewModelScope.launch` para coroutines
- [ ] Tienen `StateFlow` para el estado
- [ ] Tienen validaciones antes de llamar al repository

### Activities
- [ ] Usan `ViewBinding`
- [ ] Observan el estado del ViewModel con `lifecycleScope.launch`
- [ ] Manejan los 3 estados: Loading, Success, Error
- [ ] Llaman a `setContentView(binding.root)`

---

## 🏃‍♂️ EJECUCIÓN

### Primera Ejecución
- [ ] Build → Clean Project
- [ ] Build → Rebuild Project
- [ ] Run → Run 'app'
- [ ] La app se instala sin errores
- [ ] LoginActivity se muestra correctamente

### Flujo de Registro
- [ ] Puedes acceder a RegisterActivity
- [ ] Puedes escribir en todos los campos
- [ ] El botón "Registrarse" funciona
- [ ] Al registrarte, ves el ProgressBar
- [ ] Si hay error, ves el mensaje de error
- [ ] Si es exitoso, navegas a ProfileActivity

### Flujo de Login
- [ ] Puedes escribir email y password
- [ ] El botón "Login" funciona
- [ ] Al hacer login, ves el ProgressBar
- [ ] Si hay error, ves el mensaje
- [ ] Si es exitoso, navegas a ProfileActivity

### Flujo de Perfil
- [ ] Se muestran tus datos (nombre, email, teléfono)
- [ ] Se muestran tus roles
- [ ] El botón "Editar Perfil" funciona
- [ ] El botón "Cerrar Sesión" funciona

### Flujo de Edición
- [ ] Puedes modificar nombre, apellido, teléfono
- [ ] Puedes seleccionar una imagen
- [ ] El botón "Guardar" funciona
- [ ] Al guardar, vuelves a ProfileActivity
- [ ] Los datos actualizados se muestran

---

## 🐛 VERIFICACIÓN DE ERRORES COMUNES

### Errores de Compilación
- [ ] No hay errores rojos en el código
- [ ] No hay símbolos sin resolver
- [ ] Todas las importaciones están correctas
- [ ] No hay errores de sintaxis

### Errores de Gradle
- [ ] No hay conflictos de versiones
- [ ] Todas las dependencias se resolvieron
- [ ] La versión de Kotlin es compatible
- [ ] La versión de compileSdk es correcta

### Errores de Ejecución
- [ ] No hay crashes al abrir la app
- [ ] No hay crashes al navegar entre pantallas
- [ ] No hay crashes al hacer login/registro

### Errores de Red
- [ ] No hay errores de "Network unreachable"
- [ ] No hay errores de "Connection refused"
- [ ] No hay errores de "Cleartext HTTP not permitted"
- [ ] No hay errores de timeout

---

## 📊 VERIFICACIÓN EN LOGCAT

### Al iniciar la app
- [ ] Ves logs de "D/OkHttp" (si hiciste alguna petición)
- [ ] No hay errores de "ClassNotFoundException"
- [ ] No hay errores de "ActivityNotFoundException"

### Al hacer login
- [ ] Ves la petición POST a /users/login
- [ ] Ves el body con email y password
- [ ] Ves la respuesta 200 OK
- [ ] Ves el token en la respuesta

### Al cargar perfil
- [ ] Ves la petición GET a /users/{id}
- [ ] Ves el header Authorization con el token
- [ ] Ves la respuesta con los datos del usuario

---

## ✨ BONUS: MEJORAS OPCIONALES

### Funcionalidades Adicionales
- [ ] Implementar "Recordarme" en login
- [ ] Validación de email con regex más estricta
- [ ] Indicador de fuerza de contraseña
- [ ] Confirmación antes de cerrar sesión
- [ ] Refresh del token automático
- [ ] Modo oscuro

### Mejoras de UX
- [ ] Animaciones entre pantallas
- [ ] Ripple effect en botones
- [ ] Skeleton loader en lugar de ProgressBar simple
- [ ] Snackbar en lugar de Toast
- [ ] Error inline en campos (en lugar de TextView global)

### Mejoras Técnicas
- [ ] Implementar Hilt para DI
- [ ] Agregar Room para caché local
- [ ] Implementar paginación si hay listas
- [ ] Agregar tests unitarios
- [ ] Implementar refresh pull-to-refresh
- [ ] Manejo de errores más granular

---

## 📚 DOCUMENTACIÓN REVISADA

- [ ] Leí el `README.md`
- [ ] Leí las `INSTRUCCIONES_ANDROID_STUDIO.md`
- [ ] Leí los `EJEMPLOS_API.md`
- [ ] Leí la `ARQUITECTURA_VISUAL.md`
- [ ] Revisé los comentarios en el código

---

## 🎉 LISTO PARA PRODUCCIÓN

Si marcaste TODAS las casillas relevantes:
- ✅ Tu app está lista para probar
- ✅ Entiendes la arquitectura MVVM
- ✅ Sabes dónde hacer cambios
- ✅ Puedes extender la app con nuevas features

---

## 📝 NOTAS

Usa este espacio para anotar problemas encontrados y sus soluciones:

```
Problema:
Solución:

Problema:
Solución:
```

---

¡Felicidades! Si completaste este checklist, estás listo para usar y aprender de esta app MVVM. 🚀
