package com.aido.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class EmergencyAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            EmergencyAlertManager.ACTION_MUTE -> {
                EmergencyAlertManager.stopAlert(context)
                // Stop remote ESP32 physical alarm as well
                ServiceLocator.mqttManager.publishCommand("STOP_EMERGENCY")
            }
            EmergencyAlertManager.ACTION_CHECK -> {
                EmergencyAlertManager.stopAlert(context)
                // Stop remote ESP32 physical alarm as well
                ServiceLocator.mqttManager.publishCommand("STOP_EMERGENCY")
                val mainIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                context.startActivity(mainIntent)
            }
        }
    }
}
