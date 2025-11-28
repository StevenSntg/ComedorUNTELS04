package pe.edu.untels.comedoruntels04.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

/**
 * Gestor de sesión mejorado con integración de Firebase Authentication
 * Sincroniza la sesión local con Firebase Auth
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val auth: FirebaseAuth = Firebase.auth

    companion object {
        private const val PREF_NAME = "ComedorUNTELS_Session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_STUDENT_CODE = "student_code"
        private const val KEY_STUDENT_NAME = "student_name"
        private const val KEY_STUDENT_EMAIL = "student_email"
        private const val KEY_STUDENT_CAREER = "student_career"
        private const val KEY_FIREBASE_UID = "firebase_uid"
        private const val KEY_PHOTO_URL = "photo_url"
    }

    /**
     * Guarda la sesión del usuario
     * @param studentCode Código del estudiante
     * @param name Nombre del estudiante
     * @param email Email del estudiante
     * @param career Carrera del estudiante
     * @param firebaseUid UID de Firebase (opcional)
     * @param photoUrl URL de la foto de perfil (opcional)
     */
    fun saveSession(
        studentCode: String,
        name: String,
        email: String,
        career: String,
        firebaseUid: String? = null,
        photoUrl: String? = null
    ) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_STUDENT_CODE, studentCode)
            putString(KEY_STUDENT_NAME, name)
            putString(KEY_STUDENT_EMAIL, email)
            putString(KEY_STUDENT_CAREER, career)

            // Guardar datos de Firebase si están disponibles
            firebaseUid?.let { putString(KEY_FIREBASE_UID, it) }
            photoUrl?.let { putString(KEY_PHOTO_URL, it) }

            // Si hay un usuario de Firebase activo y no se proporcionó UID, usar el actual
            if (firebaseUid == null && auth.currentUser != null) {
                putString(KEY_FIREBASE_UID, auth.currentUser?.uid)
            }

            apply()
        }
    }

    /**
     * Verifica si hay un usuario autenticado
     * Sincroniza con Firebase Auth
     */
    fun isLoggedIn(): Boolean {
        val localSession = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        val firebaseUser = auth.currentUser != null

        // Si hay sesión local pero no en Firebase, limpiar sesión local
        if (localSession && !firebaseUser) {
            clearSession()
            return false
        }

        return localSession && firebaseUser
    }

    /**
     * Obtiene el código del estudiante
     */
    fun getStudentCode(): String? {
        return prefs.getString(KEY_STUDENT_CODE, null)
    }

    /**
     * Obtiene el nombre del estudiante
     */
    fun getStudentName(): String? {
        return prefs.getString(KEY_STUDENT_NAME, null)
    }

    /**
     * Obtiene el email del estudiante
     */
    fun getStudentEmail(): String? {
        return prefs.getString(KEY_STUDENT_EMAIL, null)
    }

    /**
     * Obtiene la carrera del estudiante
     */
    fun getStudentCareer(): String? {
        return prefs.getString(KEY_STUDENT_CAREER, null)
    }

    /**
     * Obtiene el UID de Firebase
     */
    fun getFirebaseUid(): String? {
        return prefs.getString(KEY_FIREBASE_UID, null) ?: auth.currentUser?.uid
    }

    /**
     * Obtiene la URL de la foto de perfil
     */
    fun getPhotoUrl(): String? {
        return prefs.getString(KEY_PHOTO_URL, null) ?: auth.currentUser?.photoUrl?.toString()
    }

    /**
     * Actualiza el nombre del estudiante
     */
    fun updateName(name: String) {
        prefs.edit().putString(KEY_STUDENT_NAME, name).apply()
    }

    /**
     * Actualiza el email del estudiante
     */
    fun updateEmail(email: String) {
        prefs.edit().putString(KEY_STUDENT_EMAIL, email).apply()
    }

    /**
     * Actualiza la carrera del estudiante
     */
    fun updateCareer(career: String) {
        prefs.edit().putString(KEY_STUDENT_CAREER, career).apply()
    }

    /**
     * Actualiza la URL de la foto de perfil
     */
    fun updatePhotoUrl(photoUrl: String) {
        prefs.edit().putString(KEY_PHOTO_URL, photoUrl).apply()
    }

    /**
     * Cierra la sesión del usuario
     * Limpia la sesión local y cierra sesión en Firebase
     */
    fun clearSession() {
        // Cerrar sesión en Firebase
        auth.signOut()

        // Limpiar preferencias locales
        prefs.edit().clear().apply()
    }

    /**
     * Verifica si el usuario está verificado en Firebase
     */
    fun isEmailVerified(): Boolean {
        return auth.currentUser?.isEmailVerified ?: false
    }

    /**
     * Obtiene el usuario actual de Firebase
     */
    fun getCurrentFirebaseUser() = auth.currentUser
}
