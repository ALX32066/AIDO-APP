<div align="center">
  <img src="app/src/main/res/drawable-nodpi/ic3d_capsule.png" alt="AIDO Logo" width="120">
  
  # 💊 AIDO - Smart Healthcare Companion

  **Care that never forgets.** <br>
  A fully integrated Android app and ESP32-based smart medication dispenser ecosystem.

  [![Download APK](https://img.shields.io/badge/Download_APK-Website-00A67E?style=for-the-badge&logo=android&logoColor=white)](https://aido-smartcare-sl.vercel.app/)
  [![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
  [![Jetpack Compose](https://img.shields.io/badge/Compose-Material3-4285F4?style=flat&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
  [![MQTT](https://img.shields.io/badge/MQTT-HiveMQ-8A2BE2?style=flat&logo=mqtt)](https://www.hivemq.com/)
  [![Gemini AI](https://img.shields.io/badge/AI-Google_Gemini-F9AB00?style=flat&logo=google)](https://ai.google.dev/)
</div>

<br>

## ✨ Overview
AIDO is a next-generation smart healthcare assistant designed to bridge the gap between patient compliance and technology. The AIDO ecosystem consists of an **Android application** (built with modern Jetpack Compose) and an **ESP32 hardware dispenser**. 

## 🚀 Key Features
*   **⏰ Smart Medication Scheduling:** Set Routine or Interval-based schedules for Hopper A, B, and C.
*   **🤖 AI Medical Report Scanner:** Uses **Google Gemini 1.5 Flash** to extract medical conditions and allergies directly from physical reports via the device camera.
*   **📡 Real-time Hardware Sync (MQTT):** Instant 2-way communication with the ESP32 hardware for dispensing, drop-failure (Incomplete), and Uncollected status tracking.
*   **🚨 Hardware SOS Alert:** Physical SOS button on the ESP32 triggers high-priority, screen-waking alerts on the Android app.
*   **📊 Vitals & Telemetry:** Monitor Room Temperature, Battery percentage, and medication supply levels in real-time.
*   **💅 Premium UI/UX:** Glassmorphism components, fluid animations, and custom interactive 3D elements for a modern feel.

## 📱 App Screenshots
<div align="center">
  <!-- TODO: Replace the 'src' links below with your actual screenshot image URLs or local paths like 'screenshots/home.png' -->
  <img src="https://via.placeholder.com/250x520/e8f0fe/1a73e8.png?text=Home+Screen" width="22%" alt="Home" />
  <img src="https://via.placeholder.com/250x520/e8f0fe/1a73e8.png?text=Medication" width="22%" alt="Medication" />
  <img src="https://via.placeholder.com/250x520/e8f0fe/1a73e8.png?text=History+Logs" width="22%" alt="History Logs" />
  <img src="https://via.placeholder.com/250x520/e8f0fe/1a73e8.png?text=AI+Scanner" width="22%" alt="AI Scanner" />
</div>

<br>

## 🛠️ Tech Stack
- **UI:** Jetpack Compose (Material 3)
- **Architecture:** MVVM (Model-View-ViewModel) with StateFlow
- **Hardware Communication:** Eclipse Paho MQTT (TCP)
- **AI Integration:** Google Generative AI (Gemini 1.5 Flash) via HTTP API
- **Navigation:** Jetpack Navigation Compose

## ⚙️ Local Setup & Building
To build the project locally, you must provide your own Gemini API Key. The key is securely loaded via `BuildConfig` to prevent accidental commits.

1. Clone the repository:
   ```bash
   git clone https://github.com/YourUsername/AidoApp.git
   ```
2. Create a `local.properties` file in the root directory.
3. Add your Gemini API key to `local.properties`:
   ```properties
   GEMINI_API_KEY="your_api_key_here"
   ```
4. Sync the Gradle project in Android Studio.
5. Build and Run! 🚀
