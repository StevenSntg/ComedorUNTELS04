# 🗺️ Guía de Google Maps y Cloud Storage

Esta guía explica cómo usar las nuevas funcionalidades de **Google Maps** y **Firebase Cloud Storage** implementadas en la aplicación del Comedor UNTELS.

---

## 📍 Google Maps - Ubicación del Comedor

### ¿Qué es?
Google Maps integrado permite a los estudiantes:
- Ver la ubicación exacta del Comedor Universitario en el mapa
- Calcular la distancia desde su ubicación actual
- Obtener direcciones para llegar al comedor

### ¿Cómo usarlo?

#### Desde la App:

1. **Acceder al Mapa**:
   - Ir al perfil → Tocar "Ver ubicación del comedor"
   - Se abrirá **MapActivity** con el mapa

2. **Funciones del Mapa**:
   - **Marcador Rojo**: Indica la ubicación del comedor UNTELS
   - **Botón "Mi Ubicación" (flotante)**: Centra el mapa en tu ubicación actual
   - **Línea Azul**: Muestra la distancia directa entre tú y el comedor
   - **Botón "Cómo llegar"**: Abre Google Maps con direcciones paso a paso

3. **Ver Distancia**:
   - La tarjeta superior muestra: "Estás a X metros/km del comedor"
   - Si estás dentro de 100m: "✓ Estás en el comedor"

#### Permisos Necesarios:
- **Ubicación**: Para mostrar tu posición en el mapa
  - La app solicitará permisos automáticamente

---

## 📷 Cloud Storage - Fotos de Perfil

### ¿Qué es?
Firebase Cloud Storage permite a los estudiantes:
- Subir una foto de perfil personalizada
- La foto se guarda en la nube de forma segura
- Se sincroniza automáticamente con Firebase Authentication

### ¿Cómo usarlo?

#### Subir Foto de Perfil:

1. **Ir a Perfil**:
   - Abrir la app → Ir a la pestaña "Perfil"

2. **Cambiar Foto**:
   - Tocar el botón flotante **morado con ícono de cámara** (esquina inferior derecha de la foto)
   - Se mostrará un diálogo con 2 opciones:
     - **Galería**: Seleccionar foto existente
     - **Cámara**: Tomar una foto nueva

3. **Seleccionar Foto**:
   - **Desde Galería**:
     - Se abrirá la galería de fotos
     - Seleccionar la imagen deseada

   - **Desde Cámara**:
     - Se abrirá la cámara
     - Tomar la foto
     - Confirmar

4. **Esperar Subida**:
   - La app mostrará: "Subiendo imagen…"
   - La imagen se comprime automáticamente (máx. 1080x1080, 80% calidad)
   - Al completar: "Imagen subida correctamente"

5. **Ver Foto Actualizada**:
   - La foto se mostrará inmediatamente en el perfil
   - Se guardará en Firebase Cloud Storage
   - URL de descarga se guarda en Firebase Auth

#### Permisos Necesarios:
- **Cámara**: Para tomar fotos nuevas
- **Almacenamiento/Galería**: Para seleccionar fotos existentes
  - Android 13+: `READ_MEDIA_IMAGES`
  - Android 12 o menor: `READ_EXTERNAL_STORAGE`

---

## 🔧 Detalles Técnicos

### Google Maps

#### Archivos Principales:
- **MapActivity.kt**: Activity principal del mapa
- **activity_map.xml**: Layout con Google Map Fragment
- **LocationManager.kt**: Gestión de ubicación GPS

#### Coordenadas del Comedor:
```kotlin
Latitud: -12.214148
Longitud: -76.932961
```

#### Configuración:
- **API Key**: Configurada en `AndroidManifest.xml`
- **Permisos**: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`

#### Funcionalidades Implementadas:
- ✅ Mostrar mapa con marcador del comedor
- ✅ Obtener ubicación actual del usuario
- ✅ Calcular distancia en tiempo real
- ✅ Dibujar línea entre usuario y comedor
- ✅ Abrir Google Maps para direcciones
- ✅ Verificar si está dentro del radio del comedor (100m)

---

### Cloud Storage

#### Archivos Principales:
- **CloudStorageManager.kt**: Gestor de Firebase Cloud Storage
- **ImagePicker.kt**: Helper para seleccionar imágenes
- **ProfileFragment.kt**: Integración con perfil

#### Estructura de Almacenamiento:
```
Firebase Storage
├── profile_photos/
│   ├── userId_timestamp.jpg
│   └── userId_timestamp.jpg
└── menu_photos/
    ├── date_mealType_uuid.jpg
    └── date_mealType_uuid.jpg
```

#### Optimización de Imágenes:
- **Dimensión máxima**: 1080x1080 px
- **Formato**: JPEG
- **Calidad**: 80%
- **Tamaño máximo recomendado**: 5 MB

#### Funcionalidades Implementadas:
- ✅ Subir foto desde galería
- ✅ Tomar foto con cámara
- ✅ Compresión automática de imágenes
- ✅ Eliminar foto anterior al subir nueva
- ✅ Cargar foto con Glide (caché + optimización)
- ✅ Actualizar URL en Firebase Auth
- ✅ Manejo de permisos modernos (Android 13+)

---

## 🎯 Casos de Uso

### 1. Estudiante Busca el Comedor
**Escenario**: Un estudiante nuevo quiere saber dónde está el comedor.

**Pasos**:
1. Abrir app → Ir a Perfil
2. Tocar "Ver ubicación del comedor"
3. Permitir permisos de ubicación
4. Ver mapa con marcador del comedor
5. Tocar "Cómo llegar" para direcciones

**Resultado**: El estudiante obtiene direcciones paso a paso en Google Maps.

---

### 2. Estudiante Sube Foto de Perfil
**Escenario**: Un estudiante quiere personalizar su perfil con una foto.

**Pasos**:
1. Ir a Perfil
2. Tocar botón de cámara (flotante en la foto)
3. Seleccionar "Galería"
4. Elegir foto
5. Esperar confirmación

**Resultado**: La foto aparece en el perfil y se sincroniza con la nube.

---

### 3. Verificación de Ubicación para Reserva
**Escenario**: El sistema verifica que el estudiante esté en el campus para hacer una reserva.

**Código**:
```kotlin
val locationManager = LocationManager(context)

// Verificar si está cerca del comedor (100m)
val isNear = locationManager.isNearComedor()

if (isNear) {
    // Permitir reserva
} else {
    // Mostrar error: "Debes estar en el campus"
}
```

---

## ⚙️ Configuración Adicional

### Obtener API Key de Google Maps

1. Ir a: [Google Cloud Console](https://console.cloud.google.com/)
2. Crear proyecto o seleccionar existente
3. Habilitar **Maps SDK for Android**
4. Ir a **Credenciales** → **Crear credenciales** → **API Key**
5. Restringir la API Key:
   - **Restricción de aplicación**: Android apps
   - **Nombre del paquete**: `pe.edu.untels.comedoruntels04`
   - **SHA-1**: Tu certificado de firma
6. Copiar API Key
7. Pegar en `AndroidManifest.xml`:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="TU_API_KEY_AQUI" />
   ```

### Configurar Firebase Cloud Storage

1. Ir a [Firebase Console](https://console.firebase.google.com/)
2. Seleccionar proyecto
3. Ir a **Storage** → **Comenzar**
4. Elegir ubicación: `southamerica-east1` (São Paulo)
5. Reglas de seguridad (producción):
   ```
   rules_version = '2';
   service firebase.storage {
     match /b/{bucket}/o {
       match /profile_photos/{userId}/{allPaths=**} {
         allow read: if true;
         allow write: if request.auth != null && request.auth.uid == userId;
       }
       match /menu_photos/{allPaths=**} {
         allow read: if true;
         allow write: if request.auth != null;
       }
     }
   }
   ```

---

## 📊 Métricas y Costos

### Google Maps
- **Gratuito**: Hasta 28,000 cargas de mapa/mes
- **Después**: $7 USD por 1,000 cargas adicionales

### Firebase Cloud Storage
- **Gratuito** (Plan Spark):
  - 1 GB de almacenamiento
  - 10 GB de transferencia/día
  - 50,000 operaciones de lectura/día
  - 20,000 operaciones de escritura/día

- **Pagado** (Plan Blaze):
  - $0.026 USD / GB de almacenamiento
  - $0.12 USD / GB de transferencia

---

## 🐛 Troubleshooting

### Problema: El mapa no carga
**Solución**:
1. Verificar que la API Key esté configurada en `AndroidManifest.xml`
2. Verificar que **Maps SDK for Android** esté habilitado en Google Cloud Console
3. Verificar que el SHA-1 del certificado esté registrado

### Problema: No se puede obtener ubicación
**Solución**:
1. Verificar que los permisos estén concedidos
2. Verificar que el GPS esté activado en el dispositivo
3. Probar en dispositivo real (emulador puede tener problemas)

### Problema: Error al subir foto
**Solución**:
1. Verificar que Firebase Storage esté habilitado
2. Verificar reglas de seguridad
3. Verificar que el usuario esté autenticado
4. Verificar tamaño de la imagen (máx. 5MB)

---

## 🎓 Conceptos Aprendidos

✅ **Google Maps API**: Integración de mapas en Android
✅ **Location Services**: Obtención de coordenadas GPS
✅ **Firebase Cloud Storage**: Almacenamiento de archivos en la nube
✅ **Image Compression**: Optimización de imágenes
✅ **Permissions Management**: Manejo moderno de permisos
✅ **Glide**: Carga eficiente de imágenes
✅ **FileProvider**: Compartir archivos entre apps
✅ **Coroutines**: Operaciones asíncronas

---

## 📞 Soporte

Si tienes problemas o preguntas:
- Revisar logs en Android Studio: `Logcat`
- Verificar estado de Firebase: [Firebase Status Dashboard](https://status.firebase.google.com/)
- Verificar cuota de Google Maps: [Google Cloud Console](https://console.cloud.google.com/)

---

**Desarrollado para UNTELS - Universidad Nacional Tecnológica de Lima Sur**
*Sistema de Gestión del Comedor Universitario*
