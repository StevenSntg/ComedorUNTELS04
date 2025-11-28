package pe.edu.untels.comedoruntels04.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import pe.edu.untels.comedoruntels04.HomeActivity
import pe.edu.untels.comedoruntels04.R

/**
 * Servicio para recibir y gestionar notificaciones push de Firebase Cloud Messaging
 */
class ComedorFirebaseMessagingService : FirebaseMessagingService() {

    /**
     * Se llama cuando llega un mensaje de Firebase Cloud Messaging
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Verificar si el mensaje contiene datos
        if (remoteMessage.data.isNotEmpty()) {
            handleDataMessage(remoteMessage.data)
        }

        // Verificar si el mensaje contiene notificación
        remoteMessage.notification?.let {
            sendNotification(it.title, it.body)
        }
    }

    /**
     * Se llama cuando se registra un nuevo token FCM
     * Este token es único para cada dispositivo y se usa para enviar notificaciones
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)

        // Aquí puedes enviar el token a tu servidor
        sendTokenToServer(token)
    }

    /**
     * Procesa mensajes de datos personalizados
     */
    private fun handleDataMessage(data: Map<String, String>) {
        val type = data["type"]

        when (type) {
            "reservation_confirmed" -> {
                val title = "Reservación Confirmada"
                val message = data["message"] ?: "Tu reservación ha sido confirmada"
                sendNotification(title, message)
            }
            "menu_updated" -> {
                val title = "Menú Actualizado"
                val message = data["message"] ?: "Hay un nuevo menú disponible"
                sendNotification(title, message)
            }
            "reservation_reminder" -> {
                val title = "Recordatorio de Reservación"
                val message = data["message"] ?: "Tienes una reservación próxima"
                sendNotification(title, message)
            }
            "slots_available" -> {
                val title = "Cupos Disponibles"
                val message = data["message"] ?: "Hay cupos disponibles para reservar"
                sendNotification(title, message)
            }
            else -> {
                // Notificación genérica
                val title = data["title"] ?: "Comedor UNTELS"
                val message = data["message"] ?: "Tienes una nueva notificación"
                sendNotification(title, message)
            }
        }
    }

    /**
     * Envía el token FCM al servidor
     * Implementa tu lógica para guardar el token en Firestore o tu backend
     */
    private fun sendTokenToServer(token: String) {
        // Guardar el token en SharedPreferences
        val prefs = getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()

        // TODO: Enviar el token a tu servidor o guardarlo en Firestore
        // Ejemplo: guardar en Firestore asociado al usuario actual
        /*
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val db = Firebase.firestore
            db.collection("users").document(userId)
                .update("fcmToken", token)
        }
        */
    }

    /**
     * Crea y muestra una notificación
     */
    private fun sendNotification(title: String?, messageBody: String?) {
        val intent = Intent(this, HomeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = getString(R.string.default_notification_channel_id)
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title ?: "Comedor UNTELS")
            .setContentText(messageBody ?: "Tienes una nueva notificación")
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(messageBody)
            )

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Para Android 8.0 y superior, crear un canal de notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notificaciones del Comedor",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones sobre reservaciones, menús y recordatorios"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Mostrar la notificación con un ID único
        val notificationId = System.currentTimeMillis().toInt()
        notificationManager.notify(notificationId, notificationBuilder.build())
    }

    companion object {
        private const val TAG = "FCMService"

        /**
         * Obtiene el token FCM almacenado localmente
         */
        fun getSavedToken(context: Context): String? {
            val prefs = context.getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)
            return prefs.getString("fcm_token", null)
        }
    }
}
