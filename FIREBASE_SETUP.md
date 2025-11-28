# Configuración de Firebase para Comedor UNTELS

Esta guía te ayudará a configurar Firebase para la aplicación Comedor UNTELS.

## 📋 Requisitos Previos

- Cuenta de Google
- Acceso a [Firebase Console](https://console.firebase.google.com/)
- Android Studio instalado
- El proyecto ComedorUNTELS04 abierto

## 🔧 Pasos de Configuración

### 1. Crear Proyecto en Firebase Console

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en "Agregar proyecto" o "Add project"
3. Nombre del proyecto: `comedor-untels` (o el nombre que prefieras)
4. Acepta los términos y continúa
5. Habilita Google Analytics (opcional pero recomendado)
6. Crea el proyecto

### 2. Agregar Aplicación Android

1. En la página principal del proyecto, haz clic en el ícono de Android
2. Registra tu app con los siguientes datos:
   - **Package name**: `pe.edu.untels.comedoruntels04`
   - **App nickname**: `Comedor UNTELS` (opcional)
   - **SHA-1**: (Obtén tu SHA-1, ver sección abajo)
3. Descarga el archivo `google-services.json`
4. Coloca el archivo `google-services.json` en: `app/google-services.json`

### 3. Obtener SHA-1 Certificate Fingerprint

#### En Windows:
```bash
cd C:\Users\TU_USUARIO\.android
keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android
```

#### En Mac/Linux:
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Copia el SHA-1 fingerprint y agrégalo en Firebase Console.

### 4. Habilitar Servicios de Firebase

#### 4.1 Authentication

1. En Firebase Console, ve a **Authentication**
2. Haz clic en "Get started" o "Comenzar"
3. Habilita los siguientes métodos de inicio de sesión:
   - **Email/Password**: Activar
   - **Google**: Activar
4. Para Google Sign-In:
   - Configura el nombre del proyecto
   - Agrega tu email de soporte
   - Descarga el **Web Client ID** (lo necesitarás en `RegisterActivity.kt`)

#### 4.2 Cloud Firestore

1. En Firebase Console, ve a **Firestore Database**
2. Haz clic en "Create database"
3. Modo de prueba (Test mode) para desarrollo:
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /{document=**} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```
4. Selecciona la ubicación del servidor (recomendado: `southamerica-east1`)

#### 4.3 Cloud Storage (Opcional)

1. Ve a **Storage**
2. Haz clic en "Get started"
3. Modo de prueba para desarrollo
4. Selecciona la misma ubicación que Firestore

#### 4.4 Cloud Messaging (FCM)

1. Ve a **Cloud Messaging**
2. No requiere configuración adicional, ya está listo
3. Las claves del servidor se configuran automáticamente

### 5. Configurar Web Client ID

1. En Firebase Console, ve a **Project Settings** (Configuración del proyecto)
2. En la pestaña **General**, busca "Web API Key"
3. Copia el **Web Client ID** de la aplicación web
4. En el proyecto Android, abre `RegisterActivity.kt` y `LoginActivity.kt`
5. Reemplaza `YOUR_WEB_CLIENT_ID.apps.googleusercontent.com` con tu Web Client ID real:

```kotlin
private val webClientId = "TU_WEB_CLIENT_ID_AQUÍ.apps.googleusercontent.com"
```

### 6. Estructura de Firestore

La aplicación usa las siguientes colecciones en Firestore:

#### Colección `students`
```json
{
  "studentCode": "2223110056",
  "name": "Juan Pérez",
  "email": "juan.perez@untels.edu.pe",
  "career": "Ingeniería de Sistemas",
  "isActive": true,
  "photoUrl": "https://..."
}
```

#### Colección `menus`
```json
{
  "id": 1,
  "date": "2024-01-15",
  "mealType": "Almuerzo",
  "mainDish": "Arroz con pollo",
  "sideDish": "Ensalada",
  "drink": "Jugo de naranja",
  "dessert": "Fruta",
  "availableSlots": 100
}
```

#### Colección `reservations`
```json
{
  "id": 1,
  "studentCode": "2223110056",
  "date": "2024-01-15",
  "mealType": "Almuerzo",
  "status": "confirmed",
  "timestamp": 1705334400000
}
```

## 🔐 Reglas de Seguridad

### Firestore Security Rules (Producción)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Regla para estudiantes
    match /students/{studentCode} {
      allow read: if request.auth != null;
      allow write: if request.auth != null &&
                      request.auth.uid == resource.data.firebaseUid;
    }

    // Regla para menús
    match /menus/{menuId} {
      allow read: if request.auth != null;
      allow write: if false; // Solo administradores pueden escribir
    }

    // Regla para reservaciones
    match /reservations/{reservationId} {
      allow read: if request.auth != null &&
                     request.auth.uid == resource.data.firebaseUid;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null &&
                              request.auth.uid == resource.data.firebaseUid;
    }
  }
}
```

### Storage Security Rules

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /profile_images/{userId}/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }

    match /menu_images/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if false; // Solo administradores
    }
  }
}
```

## 📱 Características Implementadas

### ✅ Firebase Authentication
- ✓ Registro con Email/Password
- ✓ Login con Email/Password
- ✓ Google Sign-In (One Tap)
- ✓ Verificación de email
- ✓ Recuperación de contraseña
- ✓ Actualización de perfil
- ✓ Cierre de sesión

### ✅ Cloud Firestore
- ✓ Sincronización de estudiantes
- ✓ Sincronización de menús
- ✓ Sincronización de reservaciones
- ✓ Observadores en tiempo real
- ✓ Operaciones batch

### ✅ Cloud Messaging (FCM)
- ✓ Notificaciones push
- ✓ Notificaciones de reserva confirmada
- ✓ Notificaciones de menú actualizado
- ✓ Recordatorios de reservación

### ✅ Analytics
- ✓ Seguimiento automático de eventos
- ✓ Métricas de uso

## 🧪 Pruebas

### Probar Authentication

1. Ejecuta la app
2. Haz clic en "Registrarse"
3. Completa el formulario de registro
4. Verifica que se cree el usuario en Firebase Console > Authentication

### Probar Firestore

1. Crea una reservación en la app
2. Ve a Firebase Console > Firestore Database
3. Verifica que se haya creado el documento en la colección `reservations`

### Probar FCM

1. Ve a Firebase Console > Cloud Messaging
2. Haz clic en "Send test message"
3. Agrega el token FCM de tu dispositivo (se imprime en Logcat)
4. Envía el mensaje de prueba

## 🚨 Solución de Problemas

### Error: "google-services.json missing"
- Asegúrate de que el archivo `google-services.json` esté en `app/google-services.json`
- Sincroniza Gradle: File > Sync Project with Gradle Files

### Error: "FirebaseApp initialization"
- Verifica que el package name en `google-services.json` coincida con el de tu app
- Limpia y reconstruye el proyecto: Build > Clean Project, luego Build > Rebuild Project

### Error: "Google Sign-In failed"
- Verifica que hayas agregado el SHA-1 en Firebase Console
- Asegúrate de que Google Sign-In esté habilitado en Authentication
- Verifica que el Web Client ID sea correcto

### Error: "Permission denied" en Firestore
- Revisa las reglas de seguridad en Firestore
- Asegúrate de que el usuario esté autenticado

## 📚 Recursos Adicionales

- [Documentación de Firebase](https://firebase.google.com/docs)
- [Firebase Android Codelab](https://firebase.google.com/codelabs/firebase-android)
- [Firebase Authentication Guide](https://firebase.google.com/docs/auth/android/start)
- [Cloud Firestore Guide](https://firebase.google.com/docs/firestore/quickstart)
- [FCM Guide](https://firebase.google.com/docs/cloud-messaging/android/client)

## 💡 Mejores Prácticas

1. **Nunca subas `google-services.json` a repositorios públicos**
2. Usa reglas de seguridad estrictas en producción
3. Implementa rate limiting para prevenir abuso
4. Habilita App Check para proteger tus backends
5. Monitorea el uso en Firebase Console
6. Configura alertas de presupuesto en Google Cloud Console

## 🔄 Sincronización Offline

La app utiliza las capacidades offline de Firestore:

```kotlin
val settings = firestoreSettings {
    isPersistenceEnabled = true
    cacheSizeBytes = FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED
}
Firebase.firestore.firestoreSettings = settings
```

Los datos se sincronizan automáticamente cuando hay conexión.

---

**Desarrollado con ❤️ para UNTELS**

Para más información o soporte, contacta al equipo de desarrollo.
