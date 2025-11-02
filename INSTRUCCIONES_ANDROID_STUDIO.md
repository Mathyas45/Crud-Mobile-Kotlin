# 📋 INSTRUCCIONES PARA COPIAR AL PROYECTO DE ANDROID STUDIO

## PASOS PARA USAR ESTE CÓDIGO

### 1️⃣ CREAR PROYECTO EN ANDROID STUDIO

1. Abre **Android Studio**
2. Click en **"New Project"**
3. Selecciona **"Empty Activity"**
4. Configura:
   - **Name**: UserApp
   - **Package name**: com.ejemplo.userapp
   - **Language**: Kotlin
   - **Minimum SDK**: API 24 (Android 7.0)
5. Click en **"Finish"**

---

### 2️⃣ REEMPLAZAR ARCHIVOS DE CONFIGURACIÓN

Copia estos archivos desde esta carpeta a tu proyecto de Android Studio:

#### Archivos raíz del proyecto:
```
build.gradle.kts (proyecto raíz)
settings.gradle.kts
gradle.properties
```

#### Archivos del módulo app:
```
app/build.gradle.kts
app/proguard-rules.pro
```

**IMPORTANTE**: Después de copiar estos archivos, Android Studio te pedirá sincronizar Gradle. Click en **"Sync Now"**.

---

### 3️⃣ COPIAR EL CÓDIGO FUENTE

Copia toda la carpeta **`app/src/main/java/com/ejemplo/userapp/`** desde aquí a tu proyecto.

**Estructura a copiar:**
```
app/src/main/java/com/ejemplo/userapp/
├── data/
│   ├── api/
│   │   ├── RetrofitClient.kt
│   │   └── UserApiService.kt
│   ├── local/
│   │   └── TokenManager.kt
│   ├── models/
│   │   ├── CreateUserRequest.kt
│   │   ├── LoginRequest.kt
│   │   ├── LoginResponse.kt
│   │   ├── Result.kt
│   │   ├── Role.kt
│   │   └── User.kt
│   └── repository/
│       └── UserRepositoryImpl.kt
├── domain/
│   └── repository/
│       └── UserRepository.kt
└── presentation/
    ├── edit/
    │   ├── EditProfileActivity.kt
    │   └── EditProfileViewModel.kt
    ├── login/
    │   ├── LoginActivity.kt
    │   └── LoginViewModel.kt
    ├── profile/
    │   ├── ProfileActivity.kt
    │   └── ProfileViewModel.kt
    └── register/
        ├── RegisterActivity.kt
        └── RegisterViewModel.kt
```

---

### 4️⃣ COPIAR LOS RECURSOS (Layouts, XML, etc.)

#### AndroidManifest.xml
Reemplaza **`app/src/main/AndroidManifest.xml`** con el de esta carpeta.

#### Layouts
Copia los archivos XML de layout:
```
app/src/main/res/layout/
├── activity_login.xml
├── activity_register.xml
├── activity_profile.xml
└── activity_edit_profile.xml
```

#### Valores (strings, themes, styles)
```
app/src/main/res/values/
├── strings.xml
├── themes.xml
└── styles.xml
```

#### XML (backup y data extraction)
```
app/src/main/res/xml/
├── backup_rules.xml
└── data_extraction_rules.xml
```

---

### 5️⃣ SINCRONIZAR GRADLE

1. En Android Studio, click en **File → Sync Project with Gradle Files**
2. Espera a que descargue todas las dependencias
3. Si hay errores, revísalos en la pestaña **"Build"**

---

### 6️⃣ CONFIGURAR TU API

Abre **`RetrofitClient.kt`** y ajusta la URL base si es necesario:

```kotlin
// Si usas emulador:
private const val BASE_URL = "http://10.0.2.2:8080/"

// Si usas dispositivo físico:
private const val BASE_URL = "http://TU_IP_LOCAL:8080/"
// Ejemplo: "http://192.168.1.100:8080/"
```

---

### 7️⃣ EJECUTAR LA APP

1. Asegúrate de que tu **servidor backend esté corriendo** en el puerto 8080
2. En Android Studio, selecciona un **emulador** o **dispositivo físico**
3. Click en el botón **▶ Run**
4. La app se instalará y abrirá automáticamente

---

## 🔍 VERIFICAR QUE TODO FUNCIONA

### ✅ Checklist:
- [ ] Gradle sincronizó sin errores
- [ ] No hay errores de compilación
- [ ] El AndroidManifest tiene las 4 activities registradas
- [ ] Los permisos de Internet están declarados
- [ ] La app se instala en el emulador/dispositivo
- [ ] La pantalla de Login se muestra correctamente
- [ ] Tu servidor backend está corriendo

---

## 🐛 SOLUCIÓN DE PROBLEMAS COMUNES

### Error: "Cannot resolve symbol 'R'"
**Solución**: Build → Clean Project → Rebuild Project

### Error: "Failed to resolve: com.squareup.retrofit2:retrofit:2.9.0"
**Solución**: Verifica tu conexión a internet y sincroniza Gradle de nuevo

### Error: "AndroidManifest.xml doesn't exist"
**Solución**: Asegúrate de copiar el AndroidManifest.xml a la ruta correcta: `app/src/main/`

### Error: "usesCleartextTraffic" warning
**Solución**: Es normal, necesario para usar HTTP en desarrollo. En producción usa HTTPS.

### La app no se conecta al servidor
**Soluciones:**
1. Verifica que el servidor esté corriendo en el puerto 8080
2. Si usas emulador, usa `http://10.0.2.2:8080`
3. Si usas dispositivo físico, usa tu IP local (ej: `http://192.168.1.100:8080`)
4. Revisa los logs con `HttpLoggingInterceptor` en Logcat

### Error: "Cleartext HTTP traffic not permitted"
**Solución**: Verifica que `usesCleartextTraffic="true"` esté en el AndroidManifest.xml

---

## 📱 PERMISOS EN TIEMPO DE EJECUCIÓN

Para seleccionar imágenes en dispositivos con Android 13+:

```kotlin
// La app pedirá permiso automáticamente al intentar abrir la galería
// No necesitas código adicional si usas ActivityResultContracts.GetContent()
```

Si usas Android 12 o menor, los permisos se otorgan al instalar la app.

---

## 🎨 PERSONALIZACIÓN

### Cambiar colores:
Edita **`res/values/themes.xml`**

### Cambiar el nombre de la app:
Edita **`res/values/strings.xml`**
```xml
<string name="app_name">Mi App</string>
```

### Cambiar el ícono:
Reemplaza los archivos en **`res/mipmap/`**

---

## 📚 SIGUIENTE PASO

Lee el **README.md** para entender el orden en que debes revisar los archivos para aprender la arquitectura MVVM paso a paso.

---

¡Listo! Ahora deberías tener una app Android funcionando con arquitectura MVVM limpia. 🚀
