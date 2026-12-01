package com.aido.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val note: String,
    val isPrimary: Boolean
)

data class MedicalCondition(
    val id: String,
    val name: String,
    val status: String
)

data class MedicalAllergy(
    val id: String,
    val name: String,
    val severity: String
)

class UserPrefs(context: Context) {
    private val sp = context.getSharedPreferences("aido_prefs", Context.MODE_PRIVATE)

    private val _reduceMotion = MutableStateFlow(sp.getBoolean(KEY_REDUCE, false))
    val reduceMotion: StateFlow<Boolean> = _reduceMotion.asStateFlow()

    private val _largerText = MutableStateFlow(sp.getBoolean(KEY_LARGER, false))
    val largerText: StateFlow<Boolean> = _largerText.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(sp.getBoolean("notifications_enabled", true))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _profileName = MutableStateFlow(sp.getString(KEY_NAME, "Patient") ?: "Patient")
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _profileDob = MutableStateFlow(sp.getString(KEY_DOB, "1956.05.14") ?: "1956.05.14")
    val profileDob: StateFlow<String> = _profileDob.asStateFlow()

    private val _profilePhone = MutableStateFlow(sp.getString(KEY_PHONE, "+1 (555) 234-5678") ?: "+1 (555) 234-5678")
    val profilePhone: StateFlow<String> = _profilePhone.asStateFlow()

    private val _profileMedical = MutableStateFlow(sp.getString(KEY_MEDICAL, "Allergic to Penicillin") ?: "Allergic to Penicillin")
    val profileMedical: StateFlow<String> = _profileMedical.asStateFlow()

    private val _profileBlood = MutableStateFlow(sp.getString(KEY_BLOOD, "O+") ?: "O+")
    val profileBlood: StateFlow<String> = _profileBlood.asStateFlow()

    private val _profileImageUri = MutableStateFlow(sp.getString(KEY_IMAGE_URI, "") ?: "")
    val profileImageUri: StateFlow<String> = _profileImageUri.asStateFlow()

    private val _emergencyContacts = MutableStateFlow(deserializeContacts(sp.getString(KEY_CONTACTS, "") ?: ""))
    val emergencyContacts: StateFlow<List<EmergencyContact>> = _emergencyContacts.asStateFlow()

    private val _medicalConditions = MutableStateFlow(deserializeConditions(sp.getString(KEY_CONDITIONS, "") ?: ""))
    val medicalConditions: StateFlow<List<MedicalCondition>> = _medicalConditions.asStateFlow()

    private val _medicalAllergies = MutableStateFlow(deserializeAllergies(sp.getString(KEY_ALLERGIES, "") ?: ""))
    val medicalAllergies: StateFlow<List<MedicalAllergy>> = _medicalAllergies.asStateFlow()

    private val _hopperMedicines = MutableStateFlow(
        mapOf(
            Hopper.A to (sp.getString("hopper_med_A", "Medicine A") ?: "Medicine A"),
            Hopper.B to (sp.getString("hopper_med_B", "Medicine B") ?: "Medicine B"),
            Hopper.C to (sp.getString("hopper_med_C", "Medicine C") ?: "Medicine C"),
        )
    )
    val hopperMedicines: StateFlow<Map<Hopper, String>> = _hopperMedicines.asStateFlow()

    fun setReduceMotion(v: Boolean) {
        sp.edit().putBoolean(KEY_REDUCE, v).apply(); _reduceMotion.value = v
    }

    fun setLargerText(v: Boolean) {
        sp.edit().putBoolean(KEY_LARGER, v).apply(); _largerText.value = v
    }

    fun setNotificationsEnabled(v: Boolean) {
        sp.edit().putBoolean("notifications_enabled", v).apply(); _notificationsEnabled.value = v
    }

    fun updateProfile(name: String, dob: String, phone: String, medical: String, blood: String, imageUri: String) {
        sp.edit()
            .putString(KEY_NAME, name)
            .putString(KEY_DOB, dob)
            .putString(KEY_PHONE, phone)
            .putString(KEY_MEDICAL, medical)
            .putString(KEY_BLOOD, blood)
            .putString(KEY_IMAGE_URI, imageUri)
            .apply()
        _profileName.value = name
        _profileDob.value = dob
        _profilePhone.value = phone
        _profileMedical.value = medical
        _profileBlood.value = blood
        _profileImageUri.value = imageUri
    }

    fun saveEmergencyContacts(contacts: List<EmergencyContact>) {
        val serialized = serializeContacts(contacts)
        sp.edit().putString(KEY_CONTACTS, serialized).apply()
        _emergencyContacts.value = contacts
    }

    fun saveMedicalConditions(list: List<MedicalCondition>) {
        val serialized = serializeConditions(list)
        sp.edit().putString(KEY_CONDITIONS, serialized).apply()
        _medicalConditions.value = list
    }

    fun saveMedicalAllergies(list: List<MedicalAllergy>) {
        val serialized = serializeAllergies(list)
        sp.edit().putString(KEY_ALLERGIES, serialized).apply()
        _medicalAllergies.value = list
    }

    fun updateHopperMedicine(hopper: Hopper, medName: String) {
        val map = _hopperMedicines.value.toMutableMap()
        map[hopper] = medName
        sp.edit().putString("hopper_med_${hopper.name}", medName).apply()
        _hopperMedicines.value = map
    }

    private companion object {
        const val KEY_REDUCE = "reduce_motion"
        const val KEY_LARGER = "larger_text"
        const val KEY_NAME = "profile_name"
        const val KEY_DOB = "profile_dob"
        const val KEY_PHONE = "profile_phone"
        const val KEY_MEDICAL = "profile_medical"
        const val KEY_BLOOD = "profile_blood"
        const val KEY_IMAGE_URI = "profile_image_uri"
        const val KEY_CONTACTS = "emergency_contacts"
        const val KEY_CONDITIONS = "medical_conditions"
        const val KEY_ALLERGIES = "medical_allergies"

        fun serializeContacts(contacts: List<EmergencyContact>): String {
            return contacts.joinToString(";;") { "${it.id}|${it.name}|${it.phone}|${it.note}|${it.isPrimary}" }
        }

        fun deserializeContacts(str: String): List<EmergencyContact> {
            if (str.isBlank()) return listOf(
                EmergencyContact("1", "Dr. Jane Smith", "+1 (555) 019-2834", "Primary Care Physician", true),
                EmergencyContact("2", "John Doe (Son)", "+1 (555) 847-2910", "Emergency contact & caregiver", false)
            )
            return str.split(";;").mapNotNull { part ->
                val tokens = part.split("|")
                if (tokens.size >= 5) {
                    EmergencyContact(tokens[0], tokens[1], tokens[2], tokens[3], tokens[4].toBoolean())
                } else null
            }
        }

        fun serializeConditions(list: List<MedicalCondition>): String =
            list.joinToString(";;") { "${it.id}|${it.name}|${it.status}" }

        fun deserializeConditions(str: String): List<MedicalCondition> {
            if (str.isBlank()) return listOf(
                MedicalCondition("1", "Type 2 Diabetes", "Controlled with Diet & Medication"),
                MedicalCondition("2", "Hypertension", "Stage 1 - Under Control")
            )
            return str.split(";;").mapNotNull { part ->
                val tokens = part.split("|")
                if (tokens.size >= 3) MedicalCondition(tokens[0], tokens[1], tokens[2]) else null
            }
        }

        fun serializeAllergies(list: List<MedicalAllergy>): String =
            list.joinToString(";;") { "${it.id}|${it.name}|${it.severity}" }

        fun deserializeAllergies(str: String): List<MedicalAllergy> {
            if (str.isBlank()) return listOf(
                MedicalAllergy("1", "Penicillin", "Severe - Anaphylaxis Risk"),
                MedicalAllergy("2", "Dust & Pollen", "Moderate Sensitivity")
            )
            return str.split(";;").mapNotNull { part ->
                val tokens = part.split("|")
                if (tokens.size >= 3) MedicalAllergy(tokens[0], tokens[1], tokens[2]) else null
            }
        }
    }
}
