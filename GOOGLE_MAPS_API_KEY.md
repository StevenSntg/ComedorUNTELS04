# Configuración de Google Maps API Key

Para que el mapa funcione correctamente en la aplicación, necesitas obtener una API key de Google Maps y configurarla en el proyecto.

## Pasos para obtener la API Key

### 1. Ir a Google Cloud Console
Visita: https://console.cloud.google.com/

### 2. Crear un nuevo proyecto (si no tienes uno)
- Click en el menú desplegable de proyectos (arriba a la izquierda)
- Click en "Nuevo Proyecto"
- Dale un nombre (ejemplo: "ComedorUNTELS")
- Click en "Crear"

### 3. Habilitar la API de Google Maps
- En el menú lateral, ve a "APIs y servicios" > "Biblioteca"
- Busca "Maps SDK for Android"
- Click en el resultado y luego en "HABILITAR"

### 4. Crear credenciales (API Key)
- Ve a "APIs y servicios" > "Credenciales"
- Click en "+ CREAR CREDENCIALES"
- Selecciona "Clave de API"
- Se generará una API key automáticamente
- **IMPORTANTE**: Copia esta clave

### 5. Restringir la API Key (Recomendado para seguridad)
- Click en la API key recién creada
- En "Restricciones de aplicación":
  - Selecciona "Aplicaciones de Android"
  - Click en "+ Agregar un nombre de paquete y huella digital"
  - Nombre del paquete: `pe.edu.untels.comedoruntels04`
  - Huella digital SHA-1: (obtener con el comando de abajo)
- Click en "Guardar"

### 6. Obtener la huella digital SHA-1 (Windows)
Abre una terminal en Android Studio y ejecuta:

```bash
cd android
./gradlew signingReport
```

O en Windows PowerShell:
```powershell
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

Copia el valor de "SHA1" que aparece.

## Configurar la API Key en el proyecto

1. Abre el archivo `AndroidManifest.xml`
2. Busca esta línea:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_API_KEY_HERE" />
   ```
3. Reemplaza `YOUR_API_KEY_HERE` con tu API key real
4. Ejemplo:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="AIzaSyC1234567890abcdefghijklmnopqrst" />
   ```

## Verificar que funciona

1. Limpia y reconstruye el proyecto (Build > Clean Project, luego Build > Rebuild Project)
2. Ejecuta la aplicación
3. Ve a "Demo Funcionalidades" desde el menú
4. Presiona "📍 Verificar Mi Ubicación"
5. Deberías ver un mapa de Google Maps mostrando:
   - 📍 Marcador rojo: Tu ubicación actual
   - 📍 Marcador azul: Campus UNTELS
   - Línea morada conectando ambos puntos
   - Distancia mostrada en el texto superior

## Solución de problemas

### El mapa no se muestra
- Verifica que copiaste correctamente la API key
- Asegúrate de haber habilitado "Maps SDK for Android" en Google Cloud Console
- Revisa que el nombre del paquete coincida: `pe.edu.untels.comedoruntels04`

### Aparece un mapa gris
- La API key no está configurada correctamente
- Revisa los logs de Android Studio (Logcat) para ver el error específico
- Puede que necesites esperar unos minutos después de crear la API key

### Restricciones de cuota
- Google Maps tiene un límite gratuito mensual bastante generoso
- Para desarrollo/pruebas no deberías tener problemas
- Si llegas al límite, puedes solicitar más cuota en Google Cloud Console

## Recursos adicionales

- Documentación oficial: https://developers.google.com/maps/documentation/android-sdk/start
- Precios y cuotas: https://developers.google.com/maps/billing-and-pricing/pricing
- Soporte: https://developers.google.com/maps/support

---

**Nota**: La API key es gratuita para uso en desarrollo y tiene una cuota mensual suficiente para pruebas. No compartas tu API key públicamente.
