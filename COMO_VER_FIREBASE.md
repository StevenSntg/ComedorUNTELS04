# 📱 Cómo Ver Firebase y Authentication en la Aplicación

## 🎯 ¿Qué se Implementó?

Se agregó un sistema completo de **Firebase y Google Services** con las siguientes características:

### ✅ Funcionalidades Implementadas

1. **Pantalla de Registro (RegisterActivity)**
   - Registro con email y contraseña
   - Google Sign-In (One Tap)
   - Validación de campos
   - Animaciones profesionales

2. **Firebase Authentication**
   - Autenticación segura
   - Verificación de email
   - Gestión de sesión

3. **Cloud Firestore**
   - Sincronización de datos en la nube
   - Base de datos en tiempo real
   - Datos offline

4. **Cloud Messaging**
   - Notificaciones push
   - Alertas personalizadas

---

## 🚀 Cómo Probar la Implementación

### Paso 1: Compilar y Ejecutar la App

1. En Android Studio, haz click en **Run ▶️**
2. Selecciona un emulador o dispositivo físico
3. Espera a que compile e instale

### Paso 2: Ver la Pantalla de Login

Cuando la app inicie, verás la pantalla de **LoginActivity** con:
- Campos de código de estudiante y contraseña
- Botón "Iniciar Sesión"
- **NUEVO**: Botón "¿No tienes cuenta? Regístrate aquí" (abajo del card)

### Paso 3: Ir a la Pantalla de Registro

1. **Click en "¿No tienes cuenta? Regístrate aquí"**
2. Se abrirá la **RegisterActivity** con:

#### Campos del Formulario:
- ✅ Código de estudiante (10 dígitos)
- ✅ Nombre completo
- ✅ Correo electrónico
- ✅ Carrera profesional
- ✅ Contraseña
- ✅ Confirmar contraseña

#### Botones:
- ✅ **"Registrarse"** - Registro con email/password
- ✅ **"Registrarse con Google"** - Google Sign-In
- ✅ Botón de volver (flecha atrás)

---

## 🎨 Características Visuales de la Pantalla de Registro

### Diseño Profesional
- ✨ Fondo con gradiente animado
- ✨ Círculos decorativos giratorios
- ✨ Logo con efecto pulse
- ✨ Cards con elevación y sombras
- ✨ Animaciones suaves al enfocar campos
- ✨ Feedback visual de errores

### Validaciones en Tiempo Real
- ⚠️ Campos vacíos
- ⚠️ Código de estudiante (10 dígitos)
- ⚠️ Email válido
- ⚠️ Contraseñas coincidentes
- ⚠️ Contraseña mínima 6 caracteres

---

## 🔥 Flujo de Registro con Firebase

### Opción 1: Registro con Email/Password

1. **Completa el formulario**
2. **Click en "Registrarse"**
3. **Se ejecuta:**
   - ✅ Validación de campos
   - ✅ Registro en Firebase Authentication
   - ✅ Actualización de perfil en Firebase
   - ✅ Guardado en base de datos local (Room)
   - ✅ Guardado en Firestore
   - ✅ Envío de email de verificación
   - ✅ Guardado de sesión
   - ✅ Navegación a HomeActivity

### Opción 2: Google Sign-In

1. **Click en "Registrarse con Google"**
2. **Selecciona tu cuenta de Google**
3. **Se ejecuta:**
   - ✅ Autenticación con Google
   - ✅ Obtención de datos (email, nombre, foto)
   - ✅ Verificación en Firestore
   - ✅ Si es nuevo: solicita datos adicionales
   - ✅ Si existe: inicia sesión automáticamente

---

## 📊 Datos que se Guardan

### En Firebase Authentication:
```
- UID único
- Email
- Nombre (displayName)
- Foto de perfil (photoURL)
- Estado de verificación
```

### En Cloud Firestore (Colección "students"):
```json
{
  "studentCode": "2223110056",
  "name": "Juan Pérez",
  "email": "juan.perez@untels.edu.pe",
  "career": "Ingeniería de Sistemas",
  "password": "******",
  "createdAt": 1234567890
}
```

### En Base de Datos Local (Room):
```
- Mismos datos que Firestore
- Cache offline para acceso sin internet
```

---

## 🧪 Cómo Probar Cada Funcionalidad

### 1. Registro Básico (Email/Password)

```
Código: 1234567890
Nombre: Test Usuario
Email: test@ejemplo.com
Carrera: Ingeniería de Sistemas
Contraseña: test123
Confirmar: test123
```

**Resultado Esperado:**
- ✅ Muestra loading
- ✅ Crea usuario en Firebase
- ✅ Navega a HomeActivity
- ✅ Puedes ver el usuario en Firebase Console

### 2. Google Sign-In

**Resultado Esperado:**
- ✅ Abre selector de cuenta de Google
- ✅ Autentica con Google
- ✅ Si es primera vez, solicita datos adicionales
- ✅ Guarda en Firestore

### 3. Validaciones

**Prueba estos casos de error:**
- ❌ Dejar campos vacíos → Muestra error con animación shake
- ❌ Código con menos de 10 dígitos → Error
- ❌ Email inválido → Error
- ❌ Contraseñas no coinciden → Error
- ❌ Contraseña muy corta → Error

---

## 🔍 Verificar en Firebase Console

### 1. Ver Usuarios Registrados

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto
3. **Authentication → Users**
4. Verás los usuarios registrados con:
   - Email
   - UID
   - Fecha de creación
   - Proveedor (Password o Google)

### 2. Ver Datos en Firestore

1. **Firestore Database → Data**
2. Colección **"students"**
3. Verás documentos con los datos de cada estudiante

### 3. Ver Analytics

1. **Analytics → Dashboard**
2. Verás eventos automáticos:
   - `sign_up`
   - `login`
   - `screen_view`

---

## 🎬 Demostración Visual

### En LoginActivity:
```
┌─────────────────────────────┐
│      Logo UNTELS            │
│   "Comedor Universitario"   │
│                             │
│  ┌─────────────────────┐   │
│  │ Código de estudiante│   │
│  └─────────────────────┘   │
│  ┌─────────────────────┐   │
│  │ Contraseña          │   │
│  └─────────────────────┘   │
│                             │
│   [Iniciar Sesión]          │
│                             │
│  ¿No tienes cuenta?         │ ← NUEVO BOTÓN
│  **Regístrate aquí**        │
└─────────────────────────────┘
```

### En RegisterActivity:
```
┌─────────────────────────────┐
│  [←]  Logo                  │
│   "Crear Cuenta"            │
│                             │
│  ┌─────────────────────┐   │
│  │ Código estudiante   │   │
│  │ Nombre completo     │   │
│  │ Email               │   │
│  │ Carrera             │   │
│  │ Contraseña          │   │
│  │ Confirmar contraseña│   │
│  └─────────────────────┘   │
│                             │
│    [Registrarse]            │ ← Firebase Email/Password
│                             │
│         --- o ---           │
│                             │
│  [○ Registrarse con Google] │ ← Google Sign-In
│                             │
│  ¿Ya tienes cuenta?         │
│  **Inicia sesión**          │
└─────────────────────────────┘
```

---

## 📱 Pantallas de la App con Firebase

### 1. LoginActivity
- Autenticación tradicional
- **Nuevo**: Enlace a registro

### 2. RegisterActivity (NUEVA)
- Registro completo
- Google Sign-In
- Validaciones profesionales

### 3. HomeActivity
- Acceso después del login
- Sesión persistente con Firebase

---

## 🔐 Seguridad Implementada

- ✅ Contraseñas hasheadas por Firebase
- ✅ Tokens de sesión seguros
- ✅ Validación en cliente y servidor
- ✅ HTTPS para todas las comunicaciones
- ✅ Reglas de seguridad en Firestore

---

## 📈 Métricas Automáticas

Firebase Analytics registra automáticamente:
- 📊 Registros de usuarios
- 📊 Logins
- 📊 Pantallas visitadas
- 📊 Tiempo de uso
- 📊 Crashes y errores

---

## 🎯 Próximos Pasos para Ti

1. **Ejecuta la app**
2. **Haz click en "Regístrate aquí"** en el login
3. **Completa el formulario de registro**
4. **Prueba ambas opciones:**
   - Registro con email
   - Google Sign-In
5. **Verifica en Firebase Console** que se creó el usuario

---

## 💡 Tips para la Demostración

### Para Impresionar:
1. Muestra las **animaciones suaves** al enfocar campos
2. Demuestra las **validaciones en tiempo real**
3. Prueba **Google Sign-In** (más rápido y moderno)
4. Muestra los datos en **Firebase Console**
5. Demuestra que funciona **offline** (después del primer sync)

### Errores Comunes a Evitar:
- ⚠️ No tener internet para la primera sincronización
- ⚠️ Web Client ID no configurado (para Google Sign-In)
- ⚠️ SHA-1 no agregado en Firebase Console

---

## 🚀 Funcionalidades Destacadas

### Backend en la Nube
- ✅ Sin necesidad de servidor propio
- ✅ Escalable automáticamente
- ✅ Base de datos en tiempo real

### Autenticación Moderna
- ✅ Google Sign-In One Tap
- ✅ Credential Manager (API más reciente)
- ✅ Verificación de email automática

### UX Profesional
- ✅ Animaciones fluidas
- ✅ Feedback inmediato
- ✅ Diseño Material Design 3

---

## 📚 Archivos Relevantes

### Clases Principales:
- [RegisterActivity.kt](app/src/main/java/pe/edu/untels/comedoruntels04/RegisterActivity.kt)
- [FirebaseAuthManager.kt](app/src/main/java/pe/edu/untels/comedoruntels04/firebase/FirebaseAuthManager.kt)
- [FirebaseRepository.kt](app/src/main/java/pe/edu/untels/comedoruntels04/firebase/FirebaseRepository.kt)
- [SessionManager.kt](app/src/main/java/pe/edu/untels/comedoruntels04/utils/SessionManager.kt) (mejorado)

### Layouts:
- [activity_register.xml](app/src/main/res/layout/activity_register.xml)
- [activity_login.xml](app/src/main/res/layout/activity_login.xml) (actualizado)

---

## 🎉 ¡Listo para Probar!

**Ejecuta la app y disfruta de Firebase integrado de manera profesional** 🚀

Para más detalles técnicos, consulta:
- [FIREBASE_SETUP.md](FIREBASE_SETUP.md) - Configuración completa
- [FIREBASE_IMPLEMENTATION_SUMMARY.md](FIREBASE_IMPLEMENTATION_SUMMARY.md) - Resumen técnico
- [QUICK_START.md](QUICK_START.md) - Inicio rápido
