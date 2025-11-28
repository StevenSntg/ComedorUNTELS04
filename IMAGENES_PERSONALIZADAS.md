# Guía de Imágenes Personalizadas - Comedor UNTELS

Esta aplicación tiene espacios preparados para que puedas agregar imágenes personalizadas y mejorar la experiencia visual.

## 📸 Espacios para Imágenes Personalizadas

### 1. **Foto de Perfil del Usuario**
**Ubicación en la interfaz:** ProfileFragment (Pestaña de Perfil)

**ImageView ID:** `ivProfilePhoto`

**Características:**
- Tamaño: 140x140 dp (circular)
- ScaleType: centerCrop
- Tiene un botón FAB naranja para cambiar la foto
- Por defecto muestra un gradiente azul con la inicial del nombre

**Cómo usar:**
```kotlin
// En ProfileFragment.kt, puedes cargar una imagen desde:
// - Galería del usuario
// - Cámara
// - URL de servidor

binding.ivProfilePhoto.setImageResource(R.drawable.tu_imagen)
// o usar Glide/Picasso para URLs:
Glide.with(this).load(imageUrl).into(binding.ivProfilePhoto)
```

---

### 2. **Imágenes de Comidas en el Menú del Día**
**Ubicación en la interfaz:** MenuTodayFragment

**ImageView IDs:**
- `ivBreakfastImage` - Imagen del desayuno
- `ivLunchImage` - Imagen del almuerzo
- `ivDinnerImage` - Imagen de la cena

**Características:**
- Tamaño: Full width x 180dp
- ScaleType: centerCrop
- Tiene un overlay con gradiente oscuro
- Badge flotante con el horario
- Título sobre la imagen

**Cómo usar:**
```kotlin
// En MenuTodayFragment.kt
binding.ivBreakfastImage.setImageResource(R.drawable.desayuno_01)
binding.ivLunchImage.setImageResource(R.drawable.almuerzo_01)
binding.ivDinnerImage.setImageResource(R.drawable.cena_01)

// O cargar desde URL
Glide.with(this).load(breakfastImageUrl).into(binding.ivBreakfastImage)
```

---

### 3. **Imágenes en Selección de Tipo de Comida**
**Ubicación en la interfaz:** NewReservationActivity (al seleccionar tipo de comida)

**ImageView ID:** `ivMealTypeImage` (en cada item del RecyclerView)

**Características:**
- Tamaño: 80x80 dp
- ScaleType: centerCrop
- Esquinas redondeadas (16dp)
- Overlay de color semi-transparente

**Cómo usar:**
```kotlin
// En MealTypeAdapter.kt
holder.binding.ivMealTypeImage.setImageResource(R.drawable.comida_imagen)

// El overlay de color ya está configurado y cambia según el tipo de comida
```

---

## 🎨 Recomendaciones de Diseño

### Tamaños de Imágenes Recomendados:

1. **Foto de Perfil:** 400x400 px (mínimo 200x200 px)
2. **Imágenes de Comidas del Menú:** 1200x600 px (ratio 2:1)
3. **Imágenes de Tipo de Comida:** 300x300 px

### Formatos Soportados:
- PNG (recomendado para transparencias)
- JPG (recomendado para fotos)
- WebP (mejor compresión)

### Tips de UX/UI:
1. Usa imágenes de alta calidad pero optimizadas
2. Mantén consistencia en el estilo fotográfico
3. Asegúrate de que las imágenes tengan buena iluminación
4. Evita imágenes muy oscuras (el overlay ya agrega sombra)

---

## 📁 Dónde Colocar las Imágenes

### Opción 1: Recursos Locales (Drawable)
Coloca tus imágenes en: `app/src/main/res/drawable/`

Ejemplo:
```
drawable/
  ├── desayuno_pan_huevo.jpg
  ├── almuerzo_arroz_pollo.jpg
  ├── cena_sandwich.jpg
  └── perfil_usuario.jpg
```

### Opción 2: Desde URL (Servidor)
Usa una librería como Glide o Picasso para cargar imágenes desde internet.

Agregar Glide al `build.gradle.kts`:
```kotlin
implementation("com.github.bumptech.glide:glide:4.16.0")
```

---

## 🔧 Implementación Sugerida

### ProfileFragment - Cambiar Foto de Perfil

```kotlin
class ProfileFragment : Fragment() {

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            binding.ivProfilePhoto.setImageURI(it)
            binding.tvProfileInitial.visibility = View.GONE
            // Aquí puedes guardar la URI o subir la imagen a tu servidor
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.fabEditPhoto.setOnClickListener {
            pickImage.launch("image/*")
        }
    }
}
```

### MenuTodayFragment - Cargar Imágenes de Comidas

```kotlin
class MenuTodayFragment : Fragment() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Cargar imágenes locales
        binding.ivBreakfastImage.setImageResource(R.drawable.desayuno_dia)
        binding.ivLunchImage.setImageResource(R.drawable.almuerzo_dia)
        binding.ivDinnerImage.setImageResource(R.drawable.cena_dia)

        // O desde URL con Glide
        Glide.with(this)
            .load("https://tuservidor.com/menus/breakfast_today.jpg")
            .placeholder(R.drawable.bg_breakfast_card)
            .into(binding.ivBreakfastImage)
    }
}
```

---

## 🎯 Tendencias UX/UI Implementadas

1. **Glassmorphism:** Cards con elevación y sombras sutiles
2. **Neumorphism Elements:** Badges y elementos con profundidad
3. **Image Overlays:** Gradientes oscuros sobre imágenes para mejorar legibilidad
4. **Floating Action Buttons:** Para acciones rápidas (cambiar foto)
5. **Material Design 3:** Esquinas redondeadas, elevaciones modernas
6. **Typography Hierarchy:** Uso de sans-serif-medium y tamaños diferenciados
7. **Color Psychology:** Naranja (desayuno - energía), Verde (almuerzo - salud), Azul (cena - calma)
8. **Micro-interactions:** Badges flotantes, badges de estado con colores

---

## 📱 Resultado Visual Esperado

### MenuToday con Imágenes:
```
┌────────────────────────────┐
│ [IMAGEN DESAYUNO]          │
│  Overlay gradiente         │
│  Badge: 07:00-08:00       │
│  🍳 DESAYUNO               │
├────────────────────────────┤
│ • Pan con huevo            │
│ • Jugo de papaya           │
└────────────────────────────┘
```

### Profile con Foto:
```
┌────────────────────────────┐
│    [FOTO CIRCULAR]         │
│         📷 (FAB)            │
│                            │
│    Juan Pérez García       │
│    [2223110056]            │
└────────────────────────────┘
```

---

## 🚀 Próximos Pasos

1. Agrega tus imágenes a la carpeta `drawable`
2. Implementa la lógica para cargar imágenes desde la galería
3. Considera usar un servidor para almacenar imágenes de menús
4. Implementa caché de imágenes con Glide
5. Agrega animaciones de carga (shimmer effect)

¡Tu app ahora tiene espacios listos para mostrar contenido visual personalizado! 📸✨
