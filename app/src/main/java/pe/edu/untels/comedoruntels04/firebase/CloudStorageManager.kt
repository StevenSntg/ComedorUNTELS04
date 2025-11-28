package pe.edu.untels.comedoruntels04.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    /**
     * FUNCIONALIDADES DE TIEMPO REAL
     */

    /**
     * Modelo de progreso de subida
     */
    data class UploadProgress(
        val bytesTransferred: Long = 0,
        val totalBytes: Long = 0,
        val progress: Int = 0,
        val isComplete: Boolean = false,
        val downloadUrl: String? = null,
        val error: Exception? = null
    )

    /**
     * Sube una imagen con progreso en tiempo real usando Flow
     * @param folderPath Ruta de la carpeta en Storage
     * @param imageUri URI local de la imagen
     * @return Flow que emite el progreso de la subida
     */
    fun uploadImageWithRealtimeProgress(
        folderPath: String,
        imageUri: Uri
    ): Flow<UploadProgress> = callbackFlow {
        val filename = "${UUID.randomUUID()}.jpg"
        val photoRef = storageRef.child("$folderPath/$filename")

        try {
            val uploadTask = photoRef.putFile(imageUri)

            // Listener de progreso
            uploadTask.addOnProgressListener { taskSnapshot ->
                val bytesTransferred = taskSnapshot.bytesTransferred
                val totalBytes = taskSnapshot.totalByteCount
                val progress = if (totalBytes > 0) {
                    (100.0 * bytesTransferred / totalBytes).toInt()
                } else 0

                trySend(
                    UploadProgress(
                        bytesTransferred = bytesTransferred,
                        totalBytes = totalBytes,
                        progress = progress,
                        isComplete = false
                    )
                )
            }

            // Esperar a que termine la subida
            uploadTask.await()

            // Obtener URL de descarga
            val downloadUrl = photoRef.downloadUrl.await().toString()

            // Enviar progreso completo
            trySend(
                UploadProgress(
                    bytesTransferred = 0,
                    totalBytes = 0,
                    progress = 100,
                    isComplete = true,
                    downloadUrl = downloadUrl
                )
            )

            close()
        } catch (e: Exception) {
            trySend(
                UploadProgress(
                    progress = 0,
                    isComplete = true,
                    error = e
                )
            )
            close(e)
        }

        awaitClose {
            // Cleanup si es necesario
        }
    }

    /**
     * Sube múltiples imágenes con progreso en tiempo real
     * @param folderPath Ruta de la carpeta en Storage
     * @param imageUris Lista de URIs locales de imágenes
     * @return Flow que emite el progreso total de todas las subidas
     */
    fun uploadMultipleImagesWithProgress(
        folderPath: String,
        imageUris: List<Uri>
    ): Flow<UploadProgress> = callbackFlow {
        var totalBytesTransferred = 0L
        var totalBytesTotal = 0L
        val downloadUrls = mutableListOf<String>()
        var completedUploads = 0

        try {
            imageUris.forEach { imageUri ->
                val filename = "${UUID.randomUUID()}.jpg"
                val photoRef = storageRef.child("$folderPath/$filename")
                val uploadTask = photoRef.putFile(imageUri)

                uploadTask.addOnProgressListener { taskSnapshot ->
                    totalBytesTransferred += taskSnapshot.bytesTransferred
                    totalBytesTotal += taskSnapshot.totalByteCount

                    val progress = if (totalBytesTotal > 0) {
                        (100.0 * totalBytesTransferred / totalBytesTotal).toInt()
                    } else 0

                    trySend(
                        UploadProgress(
                            bytesTransferred = totalBytesTransferred,
                            totalBytes = totalBytesTotal,
                            progress = progress,
                            isComplete = false
                        )
                    )
                }

                uploadTask.await()
                val downloadUrl = photoRef.downloadUrl.await().toString()
                downloadUrls.add(downloadUrl)
                completedUploads++

                if (completedUploads == imageUris.size) {
                    trySend(
                        UploadProgress(
                            progress = 100,
                            isComplete = true,
                            downloadUrl = downloadUrls.joinToString(",")
                        )
                    )
                    close()
                }
            }
        } catch (e: Exception) {
            trySend(
                UploadProgress(
                    progress = 0,
                    isComplete = true,
                    error = e
                )
            )
            close(e)
        }

        awaitClose {
            // Cleanup si es necesario
        }
    }

    /**
     * Observa cambios en una carpeta de Storage
     * @param folderPath Ruta de la carpeta
     * @return Flow que emite la lista de archivos cuando cambia
     */
    fun observeFolderChanges(folderPath: String): Flow<List<StorageReference>> = callbackFlow {
        val folderRef = storageRef.child(folderPath)

        suspend fun emitFileList() {
            try {
                val result = folderRef.listAll().await()
                trySend(result.items)
            } catch (e: Exception) {
                close(e)
            }
        }

        // Emitir lista inicial
        emitFileList()

        // Nota: Firebase Storage no tiene listeners nativos como Realtime Database
        // Esta implementación emite la lista inicial y se cierra
        // Para actualizaciones en tiempo real, se recomienda usar Realtime Database
        // para mantener metadata de archivos

        awaitClose {
            // Cleanup
        }
    }

    /**
     * Obtiene metadata de un archivo en tiempo real
     * @param fileUrl URL del archivo
     * @return Metadata del archivo
     */
    suspend fun getFileMetadata(fileUrl: String): Result<Map<String, Any>> {
        return try {
            val photoRef = storage.getReferenceFromUrl(fileUrl)
            val metadata = photoRef.metadata.await()

            val metadataMap = mapOf(
                "name" to (metadata.name ?: ""),
                "size" to metadata.sizeBytes,
                "contentType" to (metadata.contentType ?: ""),
                "creationTime" to (metadata.creationTimeMillis),
                "updatedTime" to (metadata.updatedTimeMillis),
                "md5Hash" to (metadata.md5Hash ?: ""),
                "downloadUrl" to fileUrl
            )

            Result.success(metadataMap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Copia un archivo de una ubicación a otra
     * @param sourceUrl URL del archivo origen
     * @param destinationPath Ruta de destino
     * @return URL del archivo copiado
     */
    suspend fun copyFile(sourceUrl: String, destinationPath: String): Result<String> {
        return try {
            // Descargar archivo origen
            val sourceRef = storage.getReferenceFromUrl(sourceUrl)
            val bytes = sourceRef.getBytes(MAX_PROFILE_PHOTO_SIZE).await()

            // Subir a nueva ubicación
            val filename = "${UUID.randomUUID()}.jpg"
            val destinationRef = storageRef.child("$destinationPath/$filename")
            destinationRef.putBytes(bytes).await()

            // Obtener URL de descarga
            val downloadUrl = destinationRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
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
