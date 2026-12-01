package com.aido.app

import android.content.Context
import android.util.Log
import com.aido.app.data.HardwareDosePayload
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

class AidoMqttManager(private val context: Context) {

    private val gson = Gson()
    private var mqttClient: MqttClient? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    private var watchdogJob: Job? = null
    private val connectionMutex = Mutex()
    private var subscriptionsReady = false

    companion object {
        private const val TAG = "AidoMqttManager"

        private const val BROKER_URL = "tcp://broker.hivemq.com:1883"

        private const val BASE_TOPIC = "aido_box_01"

        const val TOPIC_STATUS = "$BASE_TOPIC/status"
        const val TOPIC_TEMPERATURE = "$BASE_TOPIC/sensor/temperature"
        const val TOPIC_SOS = "$BASE_TOPIC/alert/sos"
        const val TOPIC_MEDICINE_LOGS = "$BASE_TOPIC/medicine_logs"

        const val TOPIC_SCHEDULES = "$BASE_TOPIC/schedules"
        const val TOPIC_COMMAND = "$BASE_TOPIC/command"

        private const val WATCHDOG_TIMEOUT_MS = 45000L // 45 seconds watchdog
    }

    // Reactive StateFlows for UI Binding
    private val _isDeviceOnline = MutableStateFlow(false)
    val isDeviceOnline: StateFlow<Boolean> = _isDeviceOnline.asStateFlow()

    private val _roomTemperature = MutableStateFlow<Double?>(28.5)
    val roomTemperature: StateFlow<Double?> = _roomTemperature.asStateFlow()

    private val _sosTriggered = MutableStateFlow(false)
    val sosTriggered: StateFlow<Boolean> = _sosTriggered.asStateFlow()

    private val _scheduleSynced = MutableStateFlow(false)
    val scheduleSynced: StateFlow<Boolean> = _scheduleSynced.asStateFlow()

    init {
        scope.launch { connectAndSubscribe() }
    }

    // All callers run on Dispatchers.IO. One owner connects and subscribes;
    // publishers wait for that owner rather than starting another client.
    private suspend fun connectAndSubscribe(): MqttClient = connectionMutex.withLock {
        val client = mqttClient ?: MqttClient(
            BROKER_URL, MqttClient.generateClientId(), MemoryPersistence()
        ).also { newClient ->
            newClient.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    Log.i(TAG, "MQTT Connect Complete on $serverURI (reconnect=$reconnect)")
                }

                override fun connectionLost(cause: Throwable?) {
                    Log.w(TAG, "MQTT connection lost on $BROKER_URL; scheduling reconnect", cause)
                    _isDeviceOnline.value = false
                    ServiceLocator.repo.setDeviceOnline(false)
                    scope.launch { connectAndSubscribe() }
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val payload = message?.toString() ?: return
                    Log.d(TAG, "Message arrived on $topic: $payload")
                    handleIncomingMessage(topic.orEmpty(), payload)
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })
            mqttClient = newClient
        }
        val options = MqttConnectOptions().apply {
            isCleanSession = true
            connectionTimeout = 10
            keepAliveInterval = 20
            isAutomaticReconnect = false
        }
        var attempt = 0
        while (true) {
            try {
                if (!client.isConnected) {
                    subscriptionsReady = false
                    attempt++
                    Log.i(TAG, "Connecting to $BROKER_URL (attempt=$attempt, clientId=${client.clientId})")
                    client.connect(options)
                    Log.i(TAG, "Successfully connected to MQTT Broker: $BROKER_URL")
                }
                if (!subscriptionsReady) {
                    subscribeToTopics()
                    subscriptionsReady = true
                }
                if (client.isConnected) break
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "MQTT connect/subscribe failed on $BROKER_URL " +
                    "(reasonCode=${(e as? MqttException)?.reasonCode}); retrying in 3 seconds", e)
            }
            delay(3000L)
        }
        client
    }

    private fun subscribeToTopics() {
        try {
            mqttClient?.subscribe(
                arrayOf(TOPIC_STATUS, TOPIC_TEMPERATURE, TOPIC_SOS, TOPIC_MEDICINE_LOGS),
                intArrayOf(1, 1, 1, 1)
            )
            Log.i(TAG, "Subscribed to MQTT topics successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Subscription failed", e)
            throw e
        }
    }

    private fun resetWatchdogTimer() {
        watchdogJob?.cancel()
        watchdogJob = scope.launch {
            delay(WATCHDOG_TIMEOUT_MS)
            _isDeviceOnline.value = false
            ServiceLocator.repo.setDeviceOnline(false)
            Log.w(TAG, "Watchdog timeout: No heartbeat received in 45s. Marking device offline.")
        }
    }

    private fun handleIncomingMessage(topic: String, payload: String) {
        try {
            when (topic) {
                TOPIC_STATUS -> {
                    val json = gson.fromJson(payload, JsonObject::class.java)
                    val isOnline = if (json.has("online")) json.get("online").asBoolean else true
                    val battery = if (json.has("batteryPercent")) json.get("batteryPercent").asInt else null
                    val temp = if (json.has("roomTempC")) json.get("roomTempC").asDouble else null

                    _isDeviceOnline.value = isOnline
                    if (temp != null) _roomTemperature.value = temp
                    ServiceLocator.repo.updateDeviceTelemetry(isOnline, battery, temp)

                    if (isOnline) {
                        resetWatchdogTimer()
                    }
                }
                TOPIC_TEMPERATURE -> {
                    val json = gson.fromJson(payload, JsonObject::class.java)
                    if (json.has("roomTempC")) {
                        val temp = json.get("roomTempC").asDouble
                        _roomTemperature.value = temp
                        ServiceLocator.repo.setRoomTemperature(temp)
                    }
                }
                TOPIC_SOS -> {
                    val json = gson.fromJson(payload, JsonObject::class.java)
                    if (json.has("alert") && json.get("alert").asString == "SOS_TRIGGERED") {
                        _sosTriggered.value = true
                        EmergencyAlertManager.triggerEmergencyAlert(
                            context,
                            "🚨 AIDO Hardware SOS Alert!",
                            "Emergency button triggered on ESP32 device!"
                        )
                    }
                }
                TOPIC_MEDICINE_LOGS -> {
                    val json = gson.fromJson(payload, JsonObject::class.java)
                    if (json.has("event")) {
                        val event = json.get("event").asString
                        val hopper = if (json.has("hopper")) json.get("hopper").asString else "A"

                        when (event) {
                            "SCHEDULE_SYNCED", "SCHEDULE_CONFIRMED" -> {
                                _scheduleSynced.value = true
                                ServiceLocator.repo.markSchedulesActive()
                            }
                            "DISPENSED" -> {
                                ServiceLocator.repo.onMedicineDispensed(hopper)
                            }
                            "INCOMPLETE" -> {
                                ServiceLocator.repo.onMedicineIncomplete(hopper)
                            }
                            "UNCOLLECTED" -> {
                                ServiceLocator.repo.onMedicineUncollected(hopper)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing MQTT payload on topic: $topic", e)
        }
    }

    fun publishSchedules(hardwareDoses: List<HardwareDosePayload>) {
        scope.launch {
            try {
                val client = connectAndSubscribe()
                val jsonPayload = gson.toJson(hardwareDoses)
                val message = MqttMessage(jsonPayload.toByteArray()).apply { qos = 1 }
                client.publish(TOPIC_SCHEDULES, message)
                Log.i(TAG, "Published schedules to $TOPIC_SCHEDULES: $jsonPayload")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to publish schedules", e)
            }
        }
    }

    fun publishCommand(command: String) {
        scope.launch {
            try {
                val client = connectAndSubscribe()
                val message = MqttMessage(command.toByteArray()).apply { qos = 1 }
                client.publish(TOPIC_COMMAND, message)
                Log.i(TAG, "Published command to $TOPIC_COMMAND: $command")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to publish command", e)
            }
        }
    }

    fun dismissSos() {
        _sosTriggered.value = false
        EmergencyAlertManager.stopAlert(context)
    }

    fun resetScheduleSyncFlag() {
        _scheduleSynced.value = false
    }
}
