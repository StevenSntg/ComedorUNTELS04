# ⚠️ Configuración Requerida: google-services.json

## 🚨 IMPORTANTE

Este archivo es **OBLIGATORIO** para que la aplicación funcione correctamente con Firebase.

## 📥 Cómo Obtenerlo

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto o crea uno nuevo
3. Ve a **Project Settings** (⚙️ ícono de configuración)
4. En la sección "Your apps", selecciona tu aplicación Android
5. Descarga el archivo `google-services.json`
6. Coloca el archivo en esta carpeta: `app/google-services.json`

## 📍 Ubicación Correcta

El archivo debe estar en:
```
ComedorUNTELS04/
  └── app/
      └── google-services.json  ← AQUÍ
```

## ✅ Verificación

El archivo `google-services.json` debe contener:
- Tu `project_id`
- Tu `project_number`
- Tu `mobilesdk_app_id`
- Tus `api_key`
- Información de `oauth_client` para Google Sign-In

## 🔐 Seguridad

**NUNCA** subas `google-services.json` a repositorios públicos.

Este archivo está en `.gitignore` para proteger tu configuración.

## 📖 Guía Completa

Para una guía paso a paso completa, consulta: [FIREBASE_SETUP.md](../FIREBASE_SETUP.md)

## 🆘 Ayuda

Si tienes problemas, asegúrate de:

1. ✓ El package name sea: `pe.edu.untels.comedoruntels04`
2. ✓ Hayas habilitado Authentication (Email/Password y Google)
3. ✓ Hayas habilitado Cloud Firestore
4. ✓ Hayas agregado tu SHA-1 fingerprint
5. ✓ El archivo esté en la carpeta correcta

---

**Archivo de ejemplo**: `google-services.json.example`
