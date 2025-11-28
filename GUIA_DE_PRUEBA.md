# 🧪 Guía de Prueba - Comedor UNTELS

## Cómo Ver TODOS los Cambios Implementados

---

## 🚀 Paso 1: Ejecutar la App

1. Conecta tu dispositivo Android o inicia el emulador
2. En Android Studio, haz clic en el botón **Run** (▶️)
3. Espera a que compile e instale la app
4. La app se abrirá en la pantalla de Login

---

## 📱 Paso 2: Acceder a la Pantalla de Demostración

### Opción A: Desde el Menú Principal (RECOMENDADO)

```
1. Inicia sesión con tu código y contraseña
2. En la pantalla principal (HomeActivity)
3. Toca los 3 puntos (⋮) en la esquina superior derecha
4. Selecciona "🧪 Demo Funcionalidades"
```

### Opción B: Modificar el Launcher temporalmente

Si quieres que la app inicie directamente en la pantalla Demo:
- En `AndroidManifest.xml`, cambia el launcher a `DemoActivity`

---

## 🧪 Paso 3: Probar las Funcionalidades

### SEMANA 9: Sonido y Vibración 🔊

La pantalla Demo tiene 4 botones para probar:

1. **✅ Probar Éxito**
   - Toca el botón verde
   - Debes sentir: 2 vibraciones cortas
   - Observa el Toast: "Reproduciendo feedback de éxito"

2. **❌ Probar Error**
   - Toca el botón rojo
   - Debes sentir: 3 vibraciones largas
   - Observa el Toast: "Reproduciendo feedback de error"

3. **👆 Probar Click**
   - Toca el botón azul
   - Debes sentir: 1 vibración muy corta
   - Observa el Toast: "Vibración de click"

4. **⚠️ Probar Advertencia**
   - Toca el botón naranja
   - Debes sentir: 3 vibraciones medias
   - Observa el Toast: "Reproduciendo feedback de advertencia"

**Nota:** Si no sientes vibración:
- Ve al menú ⋮ → Ajustes
- Activa "Vibración"
- Regresa a Demo y prueba de nuevo

---

### SEMANA 9: GPS y Ubicación 📍

1. **Verificar Ubicación**
   - Toca el botón "📍 Verificar Mi Ubicación"
   - La app pedirá permisos de ubicación (acepta)
   - Espera unos segundos...
   - Verás un mensaje indicando:
     - ✅ Si estás en el campus UNTELS
     - 📍 Tu distancia al campus en metros/km

2. **Probar en diferentes lugares:**
   - En el emulador:
     - Ve a "..." → Location → Ingresa coordenadas del campus:
       - Latitud: -12.204389
       - Longitud: -76.940750
   - En dispositivo real:
     - Prueba dentro y fuera del campus

**Coordenadas del Campus UNTELS:**
- Latitud: -12.204389
- Longitud: -76.940750
- Radio: 500 metros

---

### SEMANA 10: Tareas en Background ⏰

1. **Programar Tareas**
   - Toca "📅 Programar Tareas"
   - Verás Toast: "Tareas programadas correctamente"
   - Observa el cuadro de "Estado de tareas"
   - Deberías ver:
     ```
     Sincronización de menú: ENQUEUED o RUNNING
     Recordatorios: ENQUEUED o RUNNING
     ```

2. **Sincronizar Ahora**
   - Toca "🔄 Sincronizar Ahora"
   - Inicia una sincronización inmediata del menú
   - Revisa los logs en Logcat para ver la actividad

3. **Cancelar Tareas**
   - Toca "🚫 Cancelar Tareas"
   - Las tareas en background se detendrán
   - El estado mostrará "No programado"

---

### Configuración Actual ⚙️

1. **Ver Configuración**
   - Toca "📱 Ver Configuración"
   - Verás el estado actual de:
     - Notificaciones (✅ o ❌)
     - Sonido (✅ o ❌)
     - Vibración (✅ o ❌)
     - GPS (✅ o ❌)
     - Auto Sync (✅ o ❌)

2. **Modificar Configuración:**
   - Ve al menú ⋮ → Ajustes
   - Cambia cualquier switch
   - Regresa a Demo
   - Toca "Ver Configuración" de nuevo
   - Verás los cambios reflejados

---

## 📋 Paso 4: Probar el Menú de Opciones (SEMANA 11)

### Desde cualquier pantalla de la app:

1. **Toca el menú ⋮** (esquina superior derecha)

2. **Opciones disponibles:**

   **🧪 Demo Funcionalidades**
   - Abre la pantalla de pruebas (donde estabas)

   **⚙️ Ajustes**
   - Pantalla completa de configuración
   - 5 secciones con switches
   - Prueba activando/desactivando cada opción

   **❓ Ayuda**
   - Muestra un diálogo con instrucciones
   - Explica cómo usar la app

   **ℹ️ Acerca de**
   - Información de la app
   - Versión 1.0.0
   - Logo de UNTELS
   - Características
   - Contacto

   **🚪 Cerrar Sesión**
   - Muestra diálogo de confirmación
   - Al confirmar, cierra sesión y vuelve al Login

---

## 🎯 Paso 5: Probar Compartir Reserva (SEMANA 11)

1. **Ir a Mis Reservas:**
   - Desde el menú inferior, toca "Reservaciones"

2. **Crear una reserva** (si no tienes):
   - Toca el botón flotante (+)
   - Selecciona fecha y tipo de comida
   - Confirma la reserva

3. **Compartir:**
   - En la lista de reservas activas
   - Mantén presionado (long click) sobre una reserva
   - Se abrirá un menú contextual
   - Selecciona "Compartir"
   - Elige la app (WhatsApp, Gmail, etc.)
   - Verás un mensaje formateado con tu reserva

---

## 🔍 Paso 6: Verificar en Logcat

Para ver la actividad de las tareas en segundo plano:

1. **Abrir Logcat** en Android Studio
2. **Filtrar por:**
   - `MenuSyncWorker` → Ver sincronizaciones del menú
   - `ReminderWorker` → Ver recordatorios
   - `SlotsUpdateService` → Ver actualizaciones de cupos
   - `LocationManager` → Ver actividad GPS
   - `FeedbackManager` → Ver reproducción de sonidos

---

## 📊 Resumen de Funcionalidades

### ✅ SEMANA 11: Menú de Opciones
- [x] Menú overflow con 5 opciones
- [x] SettingsActivity con 6 configuraciones
- [x] AboutActivity con información completa
- [x] Compartir reservas (Intent.ACTION_SEND)
- [x] Diálogos de ayuda y confirmación

### ✅ SEMANA 9: Hardware y GPS
- [x] GPS con FusedLocationProviderClient
- [x] Verificación de ubicación en campus (500m)
- [x] Cálculo de distancia (Haversine)
- [x] 4 tipos de vibración háptica
- [x] SoundPool para efectos de sonido
- [x] Respeta preferencias del usuario

### ✅ SEMANA 10: Background y Threading
- [x] WorkManager para sincronización periódica
- [x] MenuSyncWorker (cada 6 horas)
- [x] ReminderWorker (cada hora)
- [x] SlotsUpdateService (cada 30 segundos)
- [x] Notificaciones con canales
- [x] Programador centralizado de tareas

---

## 🎥 Flujo de Prueba Recomendado

```
1. Login → Inicia sesión
2. Menú ⋮ → Demo Funcionalidades
3. Probar todos los botones de Sonido/Vibración
4. Probar GPS (aceptar permisos)
5. Programar tareas en background
6. Ver configuración actual
7. Menú ⋮ → Ajustes
8. Cambiar algunas configuraciones
9. Volver a Demo → Ver configuración (ver cambios)
10. Menú ⋮ → Acerca de
11. Ir a Reservaciones
12. Crear una reserva
13. Compartir la reserva
14. Menú ⋮ → Cerrar Sesión
```

---

## 🐛 Solución de Problemas

### No siento vibración
- Ve a Ajustes → Activa "Vibración"
- Verifica que tu dispositivo no esté en modo silencio

### GPS no funciona
- Activa la ubicación en tu dispositivo
- Acepta los permisos cuando la app los solicite
- Si usas emulador, configura las coordenadas manualmente

### Las tareas no se programan
- Verifica que tengas conexión a Internet
- Revisa Logcat para ver errores de WorkManager

### No aparece la opción Demo
- Verifica que compilaste después de los cambios
- Clean + Rebuild el proyecto

---

## 📱 Capturas Sugeridas para el Profesor

1. Pantalla de Demo con todos los botones
2. Resultado de verificación GPS
3. Estado de tareas en background
4. Pantalla de Ajustes
5. Pantalla Acerca de
6. Diálogo de compartir reserva
7. Logcat mostrando Workers activos

---

**¡Listo! Ya puedes demostrar todas las funcionalidades implementadas.**

*Generado con Claude Code - © 2025 UNTELS*
