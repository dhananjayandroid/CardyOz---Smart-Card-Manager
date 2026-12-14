# CardyOz - Smart Credit Card Manager

**Never miss a credit card payment again.**

CardyOz is a privacy-focused, automated credit card manager for Android. It intelligently parses transaction and statement SMS messages to track your spending and payment due dates without requiring any manual entry.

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

### 🔒 Privacy First
- **Offline Only**: All processing happens locally on your device using Android's Room Database.
- **No Data Collection**: Your financial data never leaves your phone.
- **Permissions**: Only requests READ_SMS permission to function.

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

## 💻 Setup & Installation

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/dhananjayandroid/CardyOz---Smart-Card-Manager.git
    ```

2.  **Open in Android Studio**:
    Open the project folder in the latest version of Android Studio.

3.  **Configure Secrets**:
    Create a `local.properties` file in the root directory if it doesn't exist. Add your AdMob keys (or leave blank for debug/test ids):
    ```properties
    ADMOB_APP_ID=your-admob-app-id
    ADMOB_BANNER_ID_PROD=your-prod-banner-id
    ADMOB_BANNER_ID_TEST=your-test-banner-id
    ```

4.  **Build & Run**:
    Run the app on an emulator or physical device.
    > **Note**: For SMS parsing to work on an emulator, you must mimic SMS messages using the emulator's extended controls.

## 🤝 Contributing

Contributions are welcome! Please fork the repository and submit a pull request.

## 📄 License

Licensed under the [MIT License](LICENSE).

Copyright © 2025-2026 AppRerum.

<hr>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.djay.cardyoz">
    <img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="80"/>
  </a>
</p>
