package com.example.qbuv4p.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.qbuv4p.data.AppDatabase
import com.example.qbuv4p.data.Transaction
import com.example.qbuv4p.util.NotificationParser
import com.example.qbuv4p.util.TTSManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class UPIListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val TAG = "UPIListenerService"
    private lateinit var ttsManager: TTSManager

    override fun onCreate() {
        super.onCreate()
        ttsManager = TTSManager(applicationContext)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let {
            val packageName = it.packageName
            val extras = it.notification.extras
            val title = extras.getCharSequence("android.title")?.toString() ?: ""
            val text = extras.getCharSequence("android.text")?.toString() ?: ""
            val fullText = "$title $text"

            if (NotificationParser.isUpiNotification(fullText, packageName)) {
                processNotification(it, fullText)
            }
        }
    }

    private fun processNotification(sbn: StatusBarNotification, fullText: String) {
        val amount = NotificationParser.parseAmount(fullText) ?: return
        val payerName = NotificationParser.parsePayerName(fullText, sbn.packageName)
        val timestamp = sbn.postTime

        Log.d(TAG, "UPI Payment Detected: ₹$amount from $payerName via ${sbn.packageName}")

        val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(applicationContext)
        val enabledApps = prefs.getStringSet("pref_app_filters", setOf(
            "com.google.android.apps.nbu.paisa.user",
            "com.phonepe.app",
            "net.one97.paytm"
        ))

        if (sbn.packageName !in enabledApps!!) {
            Log.d(TAG, "App ${sbn.packageName} is disabled in filters. Skipping announcement.")
            return
        }

        serviceScope.launch {
            val database = AppDatabase.getDatabase(applicationContext)
            val transaction = Transaction(
                amount = amount,
                payerName = payerName,
                timestamp = timestamp,
                sourceApp = sbn.packageName,
                notificationText = fullText
            )
            database.transactionDao().insertTransaction(transaction)
            
            announceTransaction(amount, payerName)
        }
    }

    private fun announceTransaction(amount: Double, payerName: String?) {
        val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(applicationContext)
        val announceName = prefs.getBoolean("pref_announce_name", true)
        val announceAmount = prefs.getBoolean("pref_announce_amount", true)
        val language = prefs.getString("pref_language", "en")

        val speechText = if (language == "hi") {
            buildString {
                if (announceName && !payerName.isNullOrEmpty() && payerName != "Unknown") {
                    append("${payerName} से ")
                }
                if (announceAmount) {
                    append("₹$amount ")
                }
                append("प्राप्त हुए")
            }
        } else {
            buildString {
                append("Received ")
                if (announceAmount) {
                    append("₹$amount ")
                }
                if (announceName && !payerName.isNullOrEmpty() && payerName != "Unknown") {
                    append("from $payerName")
                }
            }
        }

        ttsManager.speak(speechText)
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsManager.shutdown()
        // serviceScope.cancel()
    }
}
