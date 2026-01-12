Android Number Game(Jovica0125@gmail.com)


# Sorteca App

An Android lottery betting application developed for TBC Esportes, featuring multiple lottery game types including Quininha, Seninha, and Lotinha.

## 📱 About

Sorteca is a mobile application that allows users to participate in various lottery games, manage their bets, check results, and review their betting history. The app provides a user-friendly interface for lottery enthusiasts to engage with different game types.

## ✨ Features

- **Multiple Lottery Games**
  - Quininha
  - Seninha
  - Lotinha

- **User Features**
  - User authentication and login
  - Shopping cart for managing bets
  - Betting history and consultation
  - Real-time quotations
  - Bluetooth connectivity for printing tickets
  - Results checking

## 🛠️ Technical Details

### Built With

- **Language**: Java
- **Min SDK**: 16 (Android 4.1 Jelly Bean)
- **Target SDK**: 33 (Android 13)
- **Compile SDK**: 33

### Dependencies

- AndroidX AppCompat 1.6.1
- Material Design Components 1.8.0
- ConstraintLayout 2.1.4
- Retrofit 2.4.0 (REST API client)
- Gson Converter (JSON parsing)
- OkHttp3 Logging Interceptor 3.10.0

### Permissions

- `BLUETOOTH` - For printing tickets via Bluetooth
- `BLUETOOTH_CONNECT` - For connecting to Bluetooth devices
- `INTERNET` - For API communication

## 🚀 Getting Started

### Prerequisites

- Android Studio Arctic Fox or later
- JDK 8 or higher
- Android SDK with API Level 33
- Gradle 7.0+

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   ```

2. Open the project in Android Studio

3. Sync Gradle files

4. Configure `local.properties` with your Android SDK path

5. Build and run the application on an emulator or physical device

### Build

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

## 📦 Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/tbcesportes/lotomais/
│   │   │       ├── MainActivity.java
│   │   │       └── activities/
│   │   │           ├── QuininhaActivity.java
│   │   │           ├── SeninhaActivity.java
│   │   │           ├── LotinhaActivity.java
│   │   │           ├── LoginActivity.java
│   │   │           ├── HomeActivity.java
│   │   │           ├── CarrinhoActivity.java
│   │   │           ├── ConsultaActivity.java
│   │   │           └── CotacoesActivity.java
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   ├── androidTest/
│   └── test/
└── build.gradle
```

## 🔧 Configuration

The app uses network security configuration for API communications. Ensure proper network settings are configured in `network_security_config.xml`.

## 📱 App Activities

- **MainActivity** - Main entry point of the application
- **LoginActivity** - User authentication
- **HomeActivity** - Main dashboard
- **QuininhaActivity** - Quininha lottery game interface
- **SeninhaActivity** - Seninha lottery game interface
- **LotinhaActivity** - Lotinha lottery game interface
- **CarrinhoActivity** - Shopping cart management
- **ConsultaActivity** - Results consultation
- **CotacoesActivity** - Betting quotations

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

## 📄 License

Copyright © TBC Esportes

## 👤 Author

Thales Myller

## 📞 Support

For support and inquiries, please contact TBC Esportes.

---

**Package**: `com.tbcesportes.lotomais`  
**Version**: 1.0 (versionCode 1)
