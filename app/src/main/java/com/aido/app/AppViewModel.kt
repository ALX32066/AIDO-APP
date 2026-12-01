package com.aido.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aido.app.data.AidoRepository
import com.aido.app.data.EmergencyContact
import com.aido.app.data.Hopper
import com.aido.app.data.MedicalAllergy
import com.aido.app.data.MedicalCondition
import com.aido.app.data.UserPrefs
import kotlinx.coroutines.launch

class AppViewModel(
    private val repo: AidoRepository,
    private val prefs: UserPrefs,
    private val context: Context,
) : ViewModel() {

    val isDemo = repo.isDemo
    val schedules = repo.schedules
    val device = repo.device
    val vitals = repo.vitals
    val medicineLog = repo.medicineLog
    val deviceLog = repo.deviceLog
    val weekly = repo.weekly

    val reduceMotion = prefs.reduceMotion
    val largerText = prefs.largerText
    val notificationsEnabled = prefs.notificationsEnabled
    fun setReduceMotion(v: Boolean) = prefs.setReduceMotion(v)
    fun setLargerText(v: Boolean) = prefs.setLargerText(v)
    fun setNotificationsEnabled(v: Boolean) = prefs.setNotificationsEnabled(v)

    val profileName = prefs.profileName
    val profileDob = prefs.profileDob
    val profilePhone = prefs.profilePhone
    val profileMedical = prefs.profileMedical
    val profileBlood = prefs.profileBlood
    val profileImageUri = prefs.profileImageUri
    val emergencyContacts = prefs.emergencyContacts
    val medicalConditions = prefs.medicalConditions
    val medicalAllergies = prefs.medicalAllergies
    val hopperMedicines = prefs.hopperMedicines

    fun updateProfile(name: String, dob: String, phone: String, medical: String, blood: String, imageUri: String) =
        prefs.updateProfile(name, dob, phone, medical, blood, imageUri)

    fun saveEmergencyContacts(contacts: List<EmergencyContact>) =
        prefs.saveEmergencyContacts(contacts)

    fun saveMedicalConditions(list: List<MedicalCondition>) =
        prefs.saveMedicalConditions(list)

    fun saveMedicalAllergies(list: List<MedicalAllergy>) =
        prefs.saveMedicalAllergies(list)

    fun updateHopperMedicine(hopper: Hopper, medName: String) {
        prefs.updateHopperMedicine(hopper, medName)
        repo.updateMedicineNameForHopper(hopper, medName)
    }

    var emergencyBusy by mutableStateOf(false)
        private set
    var emergencyMessage by mutableStateOf<String?>(null)
        private set

    fun sendEmergency(isTest: Boolean) {
        if (emergencyBusy) return
        emergencyBusy = true
        viewModelScope.launch {
            val r = repo.sendEmergency(isTest)
            emergencyMessage = r.message
            emergencyBusy = false
            // Publish plain text EMERGENCY command to topic: aido_box_01/command
            ServiceLocator.mqttManager.publishCommand("EMERGENCY")
            EmergencyAlertManager.triggerEmergencyAlert(
                context,
                if (isTest) "⚠️ AIDO Test Emergency Alert" else "🚨 AIDO Emergency SOS Alert!",
                r.message
            )
        }
    }

    fun dismissEmergencyMessage() {
        EmergencyAlertManager.stopAlert(context)
        emergencyMessage = null
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AppViewModel(ServiceLocator.repo, ServiceLocator.prefs, ServiceLocator.appContext) as T
        }
    }
}
