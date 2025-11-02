# 🔌 EJEMPLOS DE PETICIONES A LA API

Este archivo contiene ejemplos de cómo tu API debería responder para que la app funcione correctamente.

---

## 1️⃣ REGISTRO DE USUARIO

### Request:
```http
POST http://10.0.2.2:8080/users/create
Content-Type: application/json

{
  "name": "Juan",
  "lastName": "Pérez",
  "email": "juan@example.com",
  "phone": "123456789",
  "password": "123456"
}
```

### Response (exitosa):
```json
{
  "token": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Juan",
    "lastName": "Pérez",
    "email": "juan@example.com",
    "phone": "123456789",
    "image": null,
    "roles": [
      {
        "id": "CLIENTE",
        "name": "Cliente",
        "image": "http://example.com/images/cliente.png",
        "route": "/cliente/home"
      }
    ]
  }
}
```

### Response (error):
```json
{
  "error": "El email ya está registrado"
}
```

---

## 2️⃣ LOGIN

### Request:
```http
POST http://10.0.2.2:8080/users/login
Content-Type: application/json

{
  "email": "juan@example.com",
  "password": "123456"
}
```

### Response (exitosa):
```json
{
  "token": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Juan",
    "lastName": "Pérez",
    "email": "juan@example.com",
    "phone": "123456789",
    "image": "http://example.com/uploads/profile_1.jpg",
    "roles": [
      {
        "id": "CLIENTE",
        "name": "Cliente",
        "image": "http://example.com/images/cliente.png",
        "route": "/cliente/home"
      }
    ]
  }
}
```

### Response (error):
```json
{
  "error": "Credenciales inválidas"
}
```

---

## 3️⃣ OBTENER PERFIL

### Request:
```http
GET http://10.0.2.2:8080/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Response (exitosa):
```json
{
  "id": 1,
  "name": "Juan",
  "lastName": "Pérez",
  "email": "juan@example.com",
  "phone": "123456789",
  "image": "http://example.com/uploads/profile_1.jpg",
  "roles": [
    {
      "id": "CLIENTE",
      "name": "Cliente",
      "image": "http://example.com/images/cliente.png",
      "route": "/cliente/home"
    },
    {
      "id": "ADMIN",
      "name": "Administrador",
      "image": "http://example.com/images/admin.png",
      "route": "/admin/dashboard"
    }
  ]
}
```

### Response (error - no autenticado):
```json
{
  "error": "Token inválido o expirado"
}
```
**HTTP Status**: 401 Unauthorized

---

## 4️⃣ ACTUALIZAR PERFIL

### Request:
```http
PUT http://10.0.2.2:8080/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: multipart/form-data

name: Juan Carlos
lastName: Pérez García
phone: 987654321
file: [binary image data]
```

### Response (exitosa):
```json
{
  "id": 1,
  "name": "Juan Carlos",
  "lastName": "Pérez García",
  "email": "juan@example.com",
  "phone": "987654321",
  "image": "http://example.com/uploads/profile_1_updated.jpg",
  "roles": [
    {
      "id": "CLIENTE",
      "name": "Cliente",
      "image": "http://example.com/images/cliente.png",
      "route": "/cliente/home"
    }
  ]
}
```

---

## 📝 NOTAS IMPORTANTES PARA EL BACKEND

### 1. Token Bearer
El token DEBE empezar con "Bearer " (con espacio):
```
Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 2. CORS
Si usas el emulador, asegúrate de que tu backend permita peticiones desde cualquier origen:
```php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");
```

### 3. Multipart/form-data
Para actualizar el perfil con imagen, el backend debe:
- Aceptar `multipart/form-data`
- Recibir campos: `name`, `lastName`, `phone`
- Recibir archivo opcional: `file`

### 4. Validaciones
El backend debería validar:
- Email único en registro
- Formato de email válido
- Longitud mínima de password (6 caracteres)
- Token válido en endpoints protegidos

### 5. Códigos de estado HTTP
- **200 OK**: Operación exitosa
- **201 Created**: Registro exitoso
- **400 Bad Request**: Datos inválidos
- **401 Unauthorized**: Token inválido o faltante
- **404 Not Found**: Usuario no encontrado
- **500 Internal Server Error**: Error del servidor

---

## 🧪 PROBAR LA API CON CURL

### Login:
```bash
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"juan@example.com","password":"123456"}'
```

### Registro:
```bash
curl -X POST http://localhost:8080/users/create \
  -H "Content-Type: application/json" \
  -d '{"name":"Juan","lastName":"Pérez","email":"juan@example.com","phone":"123456789","password":"123456"}'
```

### Obtener perfil:
```bash
curl -X GET http://localhost:8080/users/1 \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

### Actualizar perfil (sin imagen):
```bash
curl -X PUT http://localhost:8080/users/1 \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -F "name=Juan Carlos" \
  -F "lastName=Pérez García" \
  -F "phone=987654321"
```

### Actualizar perfil (con imagen):
```bash
curl -X PUT http://localhost:8080/users/1 \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -F "name=Juan Carlos" \
  -F "lastName=Pérez García" \
  -F "phone=987654321" \
  -F "file=@/ruta/a/imagen.jpg"
```

---

## 🔍 VERIFICAR EN LOGCAT

Cuando ejecutes la app, podrás ver todas las peticiones HTTP en Logcat de Android Studio:

1. Abre la pestaña **Logcat**
2. Filtra por **"OkHttp"**
3. Verás algo como:
```
--> POST http://10.0.2.2:8080/users/login
Content-Type: application/json
Content-Length: 52

{"email":"juan@example.com","password":"123456"}
--> END POST

<-- 200 OK http://10.0.2.2:8080/users/login (234ms)
Content-Type: application/json

{"token":"Bearer xxx","user":{...}}
<-- END HTTP
```

Esto te ayudará a depurar problemas de comunicación con la API.

---

## ✅ VALIDAR QUE TU API ES COMPATIBLE

Tu API es compatible si:
- ✅ Devuelve JSON válido
- ✅ El token tiene formato "Bearer xxx"
- ✅ Los nombres de campos coinciden (name, lastName, email, phone, etc.)
- ✅ El campo `roles` es un array de objetos con id, name, image, route
- ✅ El campo `image` puede ser null
- ✅ Acepta multipart/form-data para actualizar perfil
- ✅ Valida el token en endpoints protegidos (GET /users/{id}, PUT /users/{id})

---

¡Con estos ejemplos podrás asegurarte de que tu API funciona correctamente con la app! 🚀
