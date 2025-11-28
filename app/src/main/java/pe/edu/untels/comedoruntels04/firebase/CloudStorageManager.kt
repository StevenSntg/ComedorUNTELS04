package pe.edu.untels.comedoruntels04.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Gestor profesional de Firebase Cloud Storage
 * Maneja la subida, descarga y eliminación de archivos (especialmente imágenes)
 */
class CloudStorageManager {

    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
    private val storageRef: StorageReference = storage.reference

    /**
     * Referencia a la carpeta de fotos de perfil
     */
    private val profilePhotosRef: StorageReference
        get() = storageRef.child("profile_photos")

    /**
     * Referencia a la carpeta de fotos de menús
     */
    private val menuPhotosRef: StorageReference
        get() = storageRef.child("menu_photos")

    /**
     * Sube una foto de perfil de usuario
     * @param userId ID del usuario (Firebase UID)
     * @param imageUri URI local de la imagen
     * @return URL de descarga de la imagen subida
     */
    suspend fun uploadProfilePhoto(userId: String, imageUri: Uri): Result<String> {
        return try {
            // Crear nombre único para la imagen
            val filename = "${userId}_${System.currentTimeMillis()}.jpg"
            val photoRef = profilePhotosRef.child(filename)

            // Subir archivo
            val uploadTask = photoRef.putFile(imageUri).await()

            // Obtener URL de descarga
            val downloadUrl = photoRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sube una foto de menú
     * @param menuDate Fecha del menú (formato: YYYYMMDD)
     * @param mealType Tipo de comida (breakfast, lunch, dinner)
     * @param imageUri URI local de la imagen
     * @return URL de descarga de la imagen subida
     */
    suspend fun uploadMenuPhoto(menuDate: String, mealType: String, imageUri: Uri): Result<String> {
        return try {
            val filename = "${menuDate}_${mealType}_${UUID.randomUUID()}.jpg"
            val photoRef = menuPhotosRef.child(filename)

            val uploadTask = photoRef.putFile(imageUri).await()
            val downloadUrl = photoRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sube una imagen genérica con progreso
     * @param folderPath Ruta de la carpeta en Storage
     * @param imageUri URI local de la imagen
     * @param onProgress Callback de progreso (0-100)
     * @return URL de descarga de la imagen
     */
    suspend fun uploadImage(
        folderPath: String,
        imageUri: Uri,
        onProgress: ((Int) -> Unit)? = null
    ): Result<String> {
        return try {
            val filename = "${UUID.randomUUID()}.jpg"
            val photoRef = storageRef.child("$folderPath/$filename")

            val uploadTask = photoRef.putFile(imageUri)

            // Listener de progreso (opcional)
            onProgress?.let { callback ->
                uploadTask.addOnProgressListener { taskSnapshot ->
                    val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount).toInt()
                    callback(progress)
                }
            }

            uploadTask.await()
            val downloadUrl = photoRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina una foto de perfil anterior
     * @param photoUrl URL completa de la foto a eliminar
     */
    suspend fun deletePhoto(photoUrl: String): Result<Unit> {
        return try {
            val photoRef = storage.getReferenceFromUrl(photoUrl)
            photoRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene el tamaño de un archivo en Storage
     * @param photoUrl URL de la foto
     * @return Tamaño en bytes
     */
    suspend fun getFileSize(photoUrl: String): Result<Long> {
        return try {
            val photoRef = storage.getReferenceFromUrl(photoUrl)
            val metadata = photoRef.metadata.await()
            Result.success(metadata.sizeBytes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Descarga una imagen como ByteArray
     * @param photoUrl URL de la foto
     * @param maxSize Tamaño máximo en bytes (por defecto 10MB)
     * @return ByteArray con los datos de la imagen
     */
    suspend fun downloadImage(photoUrl: String, maxSize: Long = 10 * 1024 * 1024): Result<ByteArray> {
        return try {
            val photoRef = storage.getReferenceFromUrl(photoUrl)
            val bytes = photoRef.getBytes(maxSize).await()
            Result.success(bytes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lista todas las fotos de perfil
     * @return Lista de URLs de fotos
     */
    suspend fun listProfilePhotos(): Result<List<String>> {
        return try {
            val result = profilePhotosRef.listAll().await()
            val urls = result.items.map { it.downloadUrl.await().toString() }
            Result.success(urls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        /**
         * Tamaños de archivo recomendados
         */
        const val MAX_PROFILE_PHOTO_SIZE = 5 * 1024 * 1024L  // 5MB
        const val MAX_MENU_PHOTO_SIZE = 3 * 1024 * 1024L     // 3MB

        /**
         * Dimensiones recomendadas para imágenes
         */
        const val PROFILE_PHOTO_WIDTH = 500
        const val PROFILE_PHOTO_HEIGHT = 500
        const val MENU_PHOTO_WIDTH = 800
        const val MENU_PHOTO_HEIGHT = 600
    }
}
