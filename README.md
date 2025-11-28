# 🍽️ Comedor UNTELS - Sistema de Gestión de Reservaciones

<div align="center">

![Android](https://img.shields.io/badge/Android-SDK%2024+-green.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-blue.svg)
![Firebase](https://img.shields.io/badge/Firebase-32.7.0-orange.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

**Aplicación móvil para gestionar reservaciones del comedor universitario de UNTELS**

[Características](#características) • [Instalación](#instalación) • [Configuración](#configuración) • [Documentación](#documentación)

</div>

---

## 📱 Acerca del Proyecto

Sistema móvil Android desarrollado en Kotlin para la gestión de reservaciones del comedor universitario de la Universidad Nacional Tecnológica de Lima Sur (UNTELS). Permite a los estudiantes reservar sus alimentos, ver menús semanales, gestionar su perfil y recibir notificaciones.

### 🎯 Objetivo

Facilitar la gestión de reservaciones del comedor universitario, reducir tiempos de espera y mejorar la experiencia de los estudiantes.

---

## ✨ Características

### 🔐 Autenticación y Seguridad
- ✅ Registro con Email/Password
- ✅ Google Sign-In (One Tap)
- ✅ Verificación de email
- ✅ Recuperación de contraseña
- ✅ Sesión persistente segura
- ✅ Integración con Firebase Authentication

### 🍽️ Gestión de Menús
- ✅ Visualización de menú diario
- ✅ Menú semanal completo
- ✅ Categorías: Desayuno, Almuerzo, Cena
- ✅ Detalles de platos y horarios
- ✅ Sincronización en tiempo real

### 📅 Reservaciones
- ✅ Nueva reservación
- ✅ Historial de reservaciones
- ✅ Cancelación de reservas
- ✅ Confirmación instantánea
- ✅ Control de cupos disponibles
- ✅ Sincronización con Firebase Firestore

### 👤 Perfil de Usuario
- ✅ Información del estudiante
- ✅ Estadísticas personales
- ✅ Edición de perfil
- ✅ Foto de perfil con Google
- ✅ Configuración de notificaciones

### 🔔 Notificaciones
- ✅ Confirmación de reservas
- ✅ Recordatorios
- ✅ Actualizaciones de menú
- ✅ Alertas de cupos disponibles
- ✅ Firebase Cloud Messaging

### 🌐 Servicios en la Nube
- ✅ Firebase Authentication
- ✅ Cloud Firestore Database
- ✅ Firebase Cloud Messaging
- ✅ Firebase Analytics
- ✅ Firebase Storage
- ✅ Sincronización offline

### 🎨 Diseño y UX
- ✅ Material Design 3
- ✅ Animaciones fluidas
- ✅ Interfaz intuitiva
- ✅ Modo oscuro (próximamente)
- ✅ Soporte de gestos
- ✅ Feedback visual y sonoro

---

## 🛠️ Tecnologías

### Core
- **Lenguaje**: Kotlin 1.9+
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36 (Android 15)
- **Build System**: Gradle KTS

### Arquitectura
- **Patrón**: Repository Pattern
- **Base de datos local**: Room
- **Base de datos remota**: Cloud Firestore
- **Inyección de dependencias**: Manual (preparado para Hilt)

### Librerías Principales

#### Firebase
```kotlin
firebase-bom:32.7.0
firebase-auth-ktx
firebase-firestore-ktx
firebase-analytics-ktx
firebase-messaging-ktx
firebase-storage-ktx
```

#### Google Services
```kotlin
play-services-auth:20.7.0
play-services-location:21.3.0
play-services-maps:19.0.0
```

#### Android Jetpack
```kotlin
androidx.room:2.6.1
androidx.lifecycle:2.8.7
androidx.navigation:2.8.5
androidx.work:2.9.1
androidx.credentials:1.3.0
```

#### UI
```kotlin
material:1.12.0
viewpager2:1.1.0
recyclerview:1.3.2
cardview:1.0.0
```

---

## 📥 Instalación

### Prerrequisitos

- Android Studio Hedgehog o superior
- JDK 11 o superior
- SDK de Android con API 24+
- Cuenta de Firebase (para servicios en la nube)

### Pasos de Instalación

1. **Clonar el repositorio**
```bash
git clone https://github.com/tu-usuario/ComedorUNTELS04.git
cd ComedorUNTELS04
```

2. **Abrir en Android Studio**
- File → Open
- Selecciona la carpeta del proyecto
- Espera a que Gradle sincronice

3. **Configurar Firebase** ⚠️ **IMPORTANTE**
```bash
# Ver guía rápida
cat QUICK_START.md

# O guía completa
cat FIREBASE_SETUP.md
```

4. **Ejecutar la aplicación**
- Click en Run ▶️
- Selecciona un dispositivo/emulador
- Espera a que compile e instale

---

## ⚙️ Configuración

### 🔥 Firebase (Requerido)

**Archivo necesario**: `app/google-services.json`

#### Opción 1: Guía Rápida (15 minutos)
```bash
Ver: QUICK_START.md
```

#### Opción 2: Guía Completa
```bash
Ver: FIREBASE_SETUP.md
```

### 📝 Pasos Mínimos

1. Crear proyecto en [Firebase Console](https://console.firebase.google.com/)
2. Agregar app Android (package: `pe.edu.untels.comedoruntels04`)
3. Descargar `google-services.json` → `app/google-services.json`
4. Habilitar Authentication (Email + Google)
5. Crear Firestore Database
6. Agregar SHA-1 fingerprint
7. Copiar Web Client ID en `RegisterActivity.kt`

---

## 📂 Estructura del Proyecto

```
app/src/main/java/pe/edu/untels/comedoruntels04/
│
├── 🔥 firebase/
│   ├── FirebaseAuthManager.kt          # Gestión de autenticación
│   ├── FirebaseRepository.kt           # Repositorio de Firestore
│   └── ComedorFirebaseMessagingService.kt  # Notificaciones push
│
├── 📊 database/
│   ├── ComedorDatabase.kt              # Base de datos Room
│   ├── entities/                       # Entidades de BD
│   │   ├── StudentEntity.kt
│   │   ├── MenuEntity.kt
│   │   └── ReservationEntity.kt
│   └── dao/                            # DAOs
│       ├── StudentDao.kt
│       ├── MenuDao.kt
│       └── ReservationDao.kt
│
├── 🏗️ repository/
│   └── ComedorRepository.kt            # Repositorio local
│
├── 🎨 adapters/
│   ├── MenuPagerAdapter.kt
│   ├── ReservationsAdapter.kt
│   ├── WeekMenuAdapter.kt
│   └── MealTypeAdapter.kt
│
├── 📱 fragments/
│   ├── MenuFragment.kt
│   ├── MenuTodayFragment.kt
│   ├── MenuWeekFragment.kt
│   ├── ReservationsFragment.kt
│   └── ProfileFragment.kt
│
├── 🚀 activities/
│   ├── LoginActivity.kt
│   ├── RegisterActivity.kt             # Nueva
│   ├── HomeActivity.kt
│   ├── NewReservationActivity.kt
│   ├── SettingsActivity.kt
│   └── AboutActivity.kt
│
├── 🔧 utils/
│   ├── SessionManager.kt               # Mejorado con Firebase
│   ├── DatabaseSeeder.kt
│   ├── FeedbackManager.kt
│   ├── LocationManager.kt
│   └── BackgroundTaskScheduler.kt
│
├── 💼 services/
│   └── SlotsUpdateService.kt
│
├── 👔 workers/
│   ├── MenuSyncWorker.kt
│   └── ReminderWorker.kt
│
└── 📦 models/
    ├── DayMenu.kt
    ├── Reservation.kt
    └── MealType.kt
```

---

## 📖 Documentación

### Guías de Configuración
- 🚀 [**QUICK_START.md**](QUICK_START.md) - Inicio rápido (15 minutos)
- 🔥 [**FIREBASE_SETUP.md**](FIREBASE_SETUP.md) - Configuración completa de Firebase
- 📱 [**app/README_GOOGLE_SERVICES.md**](app/README_GOOGLE_SERVICES.md) - Sobre google-services.json

### Documentación Técnica
- 📋 [**FIREBASE_IMPLEMENTATION_SUMMARY.md**](FIREBASE_IMPLEMENTATION_SUMMARY.md) - Resumen de implementación
- 🏗️ **Arquitectura** - (Próximamente)
- 🧪 **Testing** - (Próximamente)

### Recursos
- 📄 [**google-services.json.example**](app/google-services.json.example) - Plantilla de ejemplo

---

## 🚀 Funcionalidades Implementadas

### ✅ Completadas
- [x] Sistema de autenticación con Firebase
- [x] Google Sign-In (One Tap)
- [x] Registro de usuarios
- [x] Gestión de sesión
- [x] Visualización de menús
- [x] Creación de reservaciones
- [x] Sincronización con Firestore
- [x] Notificaciones push
- [x] Base de datos local (Room)
- [x] Cache offline
- [x] Animaciones y UX mejorada

### 🔄 En Desarrollo
- [ ] Actualización de LoginActivity con Firebase
- [ ] Panel de administración
- [ ] Estadísticas avanzadas
- [ ] Modo oscuro
- [ ] Soporte multi-idioma

### 🎯 Roadmap
- [ ] App para administradores
- [ ] Sistema de QR para validación
- [ ] Calificación de platos
- [ ] Comentarios y sugerencias
- [ ] Integración con sistema académico

---

## 🧪 Testing

### Ejecutar Tests
```bash
# Tests unitarios
./gradlew test

# Tests instrumentados
./gradlew connectedAndroidTest
```

### Usuarios de Prueba
Ver [FIREBASE_SETUP.md](FIREBASE_SETUP.md) para configurar usuarios de prueba.

---

## 🤝 Contribuir

### Cómo Contribuir

1. Fork el proyecto
2. Crea una rama para tu feature
```bash
git checkout -b feature/nueva-funcionalidad
```
3. Commit tus cambios
```bash
git commit -m "Agrega nueva funcionalidad"
```
4. Push a la rama
```bash
git push origin feature/nueva-funcionalidad
```
5. Abre un Pull Request

### Código de Conducta
- Usa Kotlin idiomático
- Sigue Material Design guidelines
- Comenta código complejo
- Escribe tests para nuevas funcionalidades
- Mantén la arquitectura consistente

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo `LICENSE` para más detalles.

---

## 👥 Equipo

**Universidad Nacional Tecnológica de Lima Sur (UNTELS)**

### Desarrolladores
- Equipo de Desarrollo - Ingeniería de Sistemas

### Contacto
- 📧 Email: desarrollo@untels.edu.pe
- 🌐 Web: [www.untels.edu.pe](https://www.untels.edu.pe)
- 📱 GitHub: [ComedorUNTELS](https://github.com/untels/comedor)

---

## 🙏 Agradecimientos

- Firebase por la infraestructura en la nube
- Google por las herramientas de desarrollo
- Material Design por las guías de diseño
- Comunidad de Android developers

---

## 📊 Estado del Proyecto

![Status](https://img.shields.io/badge/Status-En%20Desarrollo-yellow)
![Version](https://img.shields.io/badge/Version-1.0.0-blue)
![Firebase](https://img.shields.io/badge/Firebase-Integrado-orange)

**Última actualización**: Noviembre 2024

---

<div align="center">

**Desarrollado con ❤️ para UNTELS**

[⬆ Volver arriba](#-comedor-untels---sistema-de-gestión-de-reservaciones)

</div>
