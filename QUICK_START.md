# 🚀 Guía de Inicio Rápido - Firebase en Comedor UNTELS

## ⚡ Pasos Mínimos para Comenzar

### 1️⃣ Obtener google-services.json (5 minutos)

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Crea un proyecto o selecciona uno existente
3. Agrega una aplicación Android
4. Package name: `pe.edu.untels.comedoruntels04`
5. Descarga `google-services.json`
6. Colócalo en: `app/google-services.json`

### 2️⃣ Habilitar Servicios en Firebase (3 minutos)

En Firebase Console, habilita:

- ✅ **Authentication** → Email/Password
- ✅ **Authentication** → Google Sign-In
- ✅ **Firestore Database** → Modo prueba
- ✅ **Cloud Messaging** → Ya está listo

### 3️⃣ Configurar Google Sign-In (2 minutos)

1. En Firebase Console → Authentication → Sign-in method → Google
2. Copia el **Web Client ID**
3. En Android Studio, abre `RegisterActivity.kt`
4. Reemplaza en línea ~25:
```kotlin
private val webClientId = "PEGA_TU_WEB_CLIENT_ID_AQUI.apps.googleusercontent.com"
```

### 4️⃣ Obtener SHA-1 (1 minuto)

En terminal (dentro del proyecto):

**Windows:**
```bash
cd .android
keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android
```

**Mac/Linux:**
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Copia el SHA-1 y agrégalo en Firebase Console → Project Settings → Tu app Android.

### 5️⃣ Sincronizar Gradle y Ejecutar (1 minuto)

1. En Android Studio: **File → Sync Project with Gradle Files**
2. Espera a que termine
3. **Run** ▶️ la aplicación

---

## ✅ Verificación Rápida

### ¿Todo está correcto?

- [ ] `google-services.json` está en `app/google-services.json`
- [ ] Authentication habilitado (Email y Google)
- [ ] Firestore Database creado
- [ ] Web Client ID configurado en `RegisterActivity.kt`
- [ ] SHA-1 agregado en Firebase Console
- [ ] Gradle sincronizado sin errores

### Si hay errores:

1. **"google-services.json missing"**
   - Verifica que el archivo esté en `app/google-services.json`
   - Sincroniza Gradle

2. **"Google Sign-In failed"**
   - Verifica el SHA-1 en Firebase Console
   - Verifica el Web Client ID
   - Asegúrate de que Google Sign-In esté habilitado

3. **"FirebaseApp initialization"**
   - Verifica que el package name sea `pe.edu.untels.comedoruntels04`
   - Limpia y reconstruye el proyecto

---

## 🎯 Prueba Rápida

### Test 1: Registro de Usuario
1. Ejecuta la app
2. Click en "Registrarse" (si lo agregas al Login) o ve a RegisterActivity
3. Completa el formulario
4. Verifica en Firebase Console → Authentication que se creó el usuario

### Test 2: Google Sign-In
1. En RegisterActivity
2. Click en "Registrarse con Google"
3. Selecciona tu cuenta de Google
4. Verifica que ingrese a la app

### Test 3: Firestore
1. Crea una reservación en la app
2. Ve a Firebase Console → Firestore Database
3. Verifica que aparezca el documento en la colección `reservations`

---

## 📖 Documentación Completa

Para una guía detallada, consulta:
- [FIREBASE_SETUP.md](FIREBASE_SETUP.md) - Guía completa de configuración
- [FIREBASE_IMPLEMENTATION_SUMMARY.md](FIREBASE_IMPLEMENTATION_SUMMARY.md) - Resumen de implementación
- [app/README_GOOGLE_SERVICES.md](app/README_GOOGLE_SERVICES.md) - Sobre google-services.json

---

## 💡 Tips

1. **Desarrollo**: Usa modo prueba en Firestore
2. **Producción**: Cambia a reglas de seguridad estrictas
3. **Testing**: Usa cuentas de prueba para no contaminar datos reales
4. **Debug**: Revisa Logcat para mensajes de Firebase

---

## 🆘 Soporte

Si tienes problemas:
1. Revisa la sección de errores arriba
2. Consulta [FIREBASE_SETUP.md](FIREBASE_SETUP.md)
3. Verifica la [documentación oficial de Firebase](https://firebase.google.com/docs/android/setup)

---

**¡Listo! En 15 minutos tendrás Firebase funcionando. 🎉**
