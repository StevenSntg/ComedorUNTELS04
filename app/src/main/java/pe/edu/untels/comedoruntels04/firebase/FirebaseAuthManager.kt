package pe.edu.untels.comedoruntels04.firebase

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/**
 * Gestor profesional de autenticación con Firebase
 * Implementa autenticación por correo/contraseña y Google Sign-In
 */
class FirebaseAuthManager(private val context: Context) {

    private val auth: FirebaseAuth = Firebase.auth
    private val credentialManager = CredentialManager.create(context)

    /**
     * Usuario actualmente autenticado
     */
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    /**
     * Verifica si hay un usuario autenticado
     */
    val isUserLoggedIn: Boolean
        get() = currentUser != null

    /**
     * Registra un nuevo usuario con email y contraseña
     * @param email Email del usuario
     * @param password Contraseña del usuario
     * @return FirebaseUser si el registro es exitoso, null en caso contrario
     */
    suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Error al crear usuario"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión con email y contraseña
     * @param email Email del usuario
     * @param password Contraseña del usuario
     * @return FirebaseUser si el login es exitoso, null en caso contrario
     */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Error al iniciar sesión"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión con Google usando Credential Manager (API moderna)
     * @param activity Actividad desde la cual se inicia el proceso
     * @param webClientId Client ID de la aplicación web desde Firebase Console
     * @return FirebaseUser si el login es exitoso
     */
    suspend fun signInWithGoogle(activity: Activity, webClientId: String): Result<FirebaseUser> {
        return try {
            // Configurar opciones de Google ID
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()

            // Crear request de credenciales
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            // Obtener credenciales
            val result = credentialManager.getCredential(
                request = request,
                context = activity
            )

            // Procesar la respuesta
            handleSignIn(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Procesa la respuesta de Google Sign-In
     */
    private suspend fun handleSignIn(result: GetCredentialResponse): Result<FirebaseUser> {
        return try {
            when (val credential = result.credential) {
                is CustomCredential -> {
                    if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        try {
                            // Extraer el token de ID de Google
                            val googleIdTokenCredential = GoogleIdTokenCredential
                                .createFrom(credential.data)

                            // Autenticar con Firebase usando el token
                            val firebaseCredential = GoogleAuthProvider
                                .getCredential(googleIdTokenCredential.idToken, null)

                            val authResult = auth.signInWithCredential(firebaseCredential).await()
                            authResult.user?.let {
                                Result.success(it)
                            } ?: Result.failure(Exception("Error al autenticar con Firebase"))

                        } catch (e: GoogleIdTokenParsingException) {
                            Result.failure(Exception("Token inválido: ${e.message}"))
                        }
                    } else {
                        Result.failure(Exception("Tipo de credencial no soportado"))
                    }
                }
                else -> {
                    Result.failure(Exception("Tipo de credencial desconocido"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envía un email de verificación al usuario actual
     */
    suspend fun sendEmailVerification(): Result<Unit> {
        return try {
            currentUser?.sendEmailVerification()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envía un email de recuperación de contraseña
     * @param email Email del usuario
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza el perfil del usuario
     * @param displayName Nombre a mostrar
     * @param photoUrl URL de la foto de perfil
     */
    suspend fun updateUserProfile(displayName: String? = null, photoUrl: String? = null): Result<Unit> {
        return try {
            val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .apply {
                    displayName?.let { setDisplayName(it) }
                    photoUrl?.let { setPhotoUri(android.net.Uri.parse(it)) }
                }
                .build()

            currentUser?.updateProfile(profileUpdates)?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza el email del usuario
     * @param newEmail Nuevo email
     */
    suspend fun updateEmail(newEmail: String): Result<Unit> {
        return try {
            currentUser?.updateEmail(newEmail)?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza la contraseña del usuario
     * @param newPassword Nueva contraseña
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> {
        return try {
            currentUser?.updatePassword(newPassword)?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cierra la sesión del usuario actual
     */
    fun signOut() {
        auth.signOut()
    }

    /**
     * Elimina la cuenta del usuario actual
     */
    suspend fun deleteAccount(): Result<Unit> {
        return try {
            currentUser?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Reautentica al usuario (necesario para operaciones sensibles)
     * @param email Email del usuario
     * @param password Contraseña actual
     */
    suspend fun reauthenticate(email: String, password: String): Result<Unit> {
        return try {
            val credential = com.google.firebase.auth.EmailAuthProvider
                .getCredential(email, password)
            currentUser?.reauthenticate(credential)?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene el token de ID del usuario actual
     * Útil para autenticación con backend propio
     */
    suspend fun getIdToken(forceRefresh: Boolean = false): Result<String> {
        return try {
            val tokenResult = currentUser?.getIdToken(forceRefresh)?.await()
            tokenResult?.token?.let {
                Result.success(it)
            } ?: Result.failure(Exception("No se pudo obtener el token"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        /**
         * Códigos de error comunes de Firebase Auth
         */
        object ErrorCodes {
            const val ERROR_INVALID_EMAIL = "ERROR_INVALID_EMAIL"
            const val ERROR_WRONG_PASSWORD = "ERROR_WRONG_PASSWORD"
            const val ERROR_USER_NOT_FOUND = "ERROR_USER_NOT_FOUND"
            const val ERROR_USER_DISABLED = "ERROR_USER_DISABLED"
            const val ERROR_EMAIL_ALREADY_IN_USE = "ERROR_EMAIL_ALREADY_IN_USE"
            const val ERROR_WEAK_PASSWORD = "ERROR_WEAK_PASSWORD"
            const val ERROR_NETWORK_REQUEST_FAILED = "ERROR_NETWORK_REQUEST_FAILED"
        }
    }
}
