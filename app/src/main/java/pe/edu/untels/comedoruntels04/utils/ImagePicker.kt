package pe.edu.untels.comedoruntels04.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

/**
 * Helper para seleccionar imágenes desde la galería o la cámara
 * Maneja permisos y compresión de imágenes
 */
class ImagePicker(
    private val context: Context,
    private val onImageSelected: (Uri) -> Unit,
    private val onError: (String) -> Unit
) {

    private var currentPhotoUri: Uri? = null
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>

    private var pendingAction: (() -> Unit)? = null

    companion object {
        private const val IMAGE_QUALITY = 80 // Calidad de compresión JPEG (0-100)
        private const val MAX_IMAGE_WIDTH = 1080
        private const val MAX_IMAGE_HEIGHT = 1080

        val CAMERA_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.CAMERA)
        } else {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }

        val GALLERY_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    /**
     * Registra los launchers para Activity
     */
    fun registerLaunchers(activity: AppCompatActivity) {
        galleryLauncher = activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    processImage(uri)
                }
            }
        }

        cameraLauncher = activity.registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success) {
                currentPhotoUri?.let { uri ->
                    processImage(uri)
                }
            }
        }

        permissionLauncher = activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val allGranted = permissions.values.all { it }
            if (allGranted) {
                pendingAction?.invoke()
                pendingAction = null
            } else {
                onError("Permisos necesarios no concedidos")
            }
        }
    }

    /**
     * Registra los launchers para Fragment
     */
    fun registerLaunchers(fragment: Fragment) {
        galleryLauncher = fragment.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    processImage(uri)
                }
            }
        }

        cameraLauncher = fragment.registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success) {
                currentPhotoUri?.let { uri ->
                    processImage(uri)
                }
            }
        }

        permissionLauncher = fragment.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val allGranted = permissions.values.all { it }
            if (allGranted) {
                pendingAction?.invoke()
                pendingAction = null
            } else {
                onError("Permisos necesarios no concedidos")
            }
        }
    }

    /**
     * Abre la galería para seleccionar una imagen
     */
    fun pickFromGallery() {
        if (hasGalleryPermissions()) {
            openGallery()
        } else {
            pendingAction = { openGallery() }
            permissionLauncher.launch(GALLERY_PERMISSIONS)
        }
    }

    /**
     * Abre la cámara para tomar una foto
     */
    fun pickFromCamera() {
        if (hasCameraPermissions()) {
            openCamera()
        } else {
            pendingAction = { openCamera() }
            permissionLauncher.launch(CAMERA_PERMISSIONS)
        }
    }

    private fun hasGalleryPermissions(): Boolean {
        return GALLERY_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasCameraPermissions(): Boolean {
        return CAMERA_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }

    private fun openCamera() {
        try {
            val photoFile = createImageFile()
            val photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            currentPhotoUri = photoUri
            cameraLauncher.launch(photoUri)
        } catch (e: IOException) {
            onError("Error al crear archivo de imagen: ${e.message}")
        }
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.cacheDir
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    private fun processImage(uri: Uri) {
        try {
            val compressedUri = compressImage(uri)
            onImageSelected(compressedUri)
        } catch (e: Exception) {
            onError("Error al procesar imagen: ${e.message}")
        }
    }

    /**
     * Comprime y redimensiona la imagen
     */
    private fun compressImage(uri: Uri): Uri {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        // Redimensionar bitmap
        val resizedBitmap = resizeBitmap(bitmap, MAX_IMAGE_WIDTH, MAX_IMAGE_HEIGHT)

        // Guardar bitmap comprimido en archivo temporal
        val file = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, IMAGE_QUALITY, out)
        }

        return Uri.fromFile(file)
    }

    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }

        val ratio = Math.min(
            maxWidth.toFloat() / width.toFloat(),
            maxHeight.toFloat() / height.toFloat()
        )

        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
