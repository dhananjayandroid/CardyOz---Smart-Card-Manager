# CardyOz - Smart Credit Card Manager

CardyOz is an Android app that reads credit card SMS from supported Indian banks to track statements, payments, and due dates.

[Get CardyOz on Google Play](https://play.google.com/store/apps/details?id=com.djay.cardyoz) · [Latest release notes](https://github.com/dhananjayandroid/CardyOz---Smart-Card-Manager/releases/latest)

<p align="center">
  <img src="https://github.com/dhananjayandroid/CardyOz---Smart-Card-Manager/blob/main/cardyoz-logo.png" alt="CardyOz Banner" width="100%"/>
</p>

## 🚀 Key Features

### 🤖 Smart SMS Automation
- **Zero Manual Entry**: Automatically detects credit card statements and payments from your SMS inbox.
- **Intelligent Parsing**: Supports major Indian banks including HDFC, ICICI, SBI, Axis, Kotak, Amex, and more.
- **Bank Detection**: Identifies bank names and last 4 digits of cards automatically.

### 📊 Powerful Analytics
- **Spending Dashboard**: Visualize your total spending at a glance.
- **Bank-wise Breakdown**: Circular charts showing spending distribution across different banks.
- **Card-wise Details**: Granular view of spending per specific credit card.
- **Financial Year View**: Toggle between Calendar Year and Financial Year (Apr-Mar) for better tax planning.

### 💳 Statement & Payment Tracking
- **Statement Management**: Tracks Total Due, Minimum Due, and Due Date.
- **Payment Linking**: Automatically links payments to their respective statements.
- **Unlinked Payments**: Identifies payments even if the statement hasn't arrived yet.
- **Status Indicators**: Clear visual indicators for Paid, Unpaid, and Overdue statements.

## Privacy and permissions

- CardyOz parses SMS on the device and stores statement and payment data, including some SMS text, in a local Room database.
- The app requests SMS access to read relevant messages and receive new ones. It also requests permission to show notifications on Android 13 and later.
- Android backup and device transfer can include the app database and preferences, depending on device settings.
- The app uses Google AdMob for ads, which requires network access. [Google's privacy policy](https://policies.google.com/privacy) describes how Google handles data.

## 🛠️ Tech Stack

Built with modern Android development standards:

- **Language**: Kotlin 100%
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: [Hilt](https://dagger.dev/hilt/)
- **Local Database**: [Room](https://developer.android.com/training/data-storage/room)
- **Background Tasks**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (for sync)
- **Async**: Coroutines & Flows
- **Navigation**: Compose Navigation

## 📱 Supported Banks (Auto-Detected)
- HDFC Bank
- ICICI Bank
- SBI Card
- Axis Bank
- Kotak Mahindra
- American Express (Amex)
- Citi Bank
- Standard Chartered
- IndusInd Bank
- RBL Bank
- IDFC First Bank
- And many more...

## Build and run

Use JDK 17 and Android SDK Platform 36. Open the repository in Android Studio and run the `debug` variant, or build it with the included Gradle wrapper.

```sh
./gradlew :app:assembleDebug
```

On Windows, run `gradlew.bat :app:assembleDebug`. Debug builds use Google's demo AdMob app and banner IDs by default. For a production build with ads, set `ADMOB_APP_ID` and `ADMOB_BANNER_ID_PROD` in your untracked `local.properties`.

Use the Android Emulator's SMS controls to send a made-up message when testing SMS import.

## Contributing

Use [GitHub Issues](https://github.com/dhananjayandroid/CardyOz---Smart-Card-Manager/issues) for bugs and feature requests. Include the app version, Android version, and steps to reproduce. Use synthetic examples in all public issues, pull requests, and tests. Report issues involving private user data to support@apprerum.com.

## 📄 License

Licensed under the [MIT License](LICENSE).

Copyright © 2025-2026 AppRerum.

<hr>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.djay.cardyoz">
    <img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="80"/>
  </a>
</p>
