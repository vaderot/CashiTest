# CashiTest

A Kotlin Multiplatform (KMP) demo project for Android and iOS, featuring payment sending and transaction history. The project demonstrates clean architecture, multiplatform code sharing, and modern Android development practices.

## Project Overview

- **Send payments** with email, amount, and currency
- **View transaction history**
- **Kotlin Multiplatform**: shared business logic for Android and iOS
- **Dependency Injection**: Koin
- **Navigation**: Jetpack Compose Navigation (Android)

## 🎥 Demo

![Demo](CashiTest_demo.gif)

## Folder Structure

```
CashiTest/
├── androidApp/         # Android-specific code (UI, DI, entry point)
├── iosApp/             # iOS-specific code (UI, entry point)
├── shared/             # Shared KMP module (business logic, domain, data, tests)
│   ├── src/
│   │   ├── commonMain/         # Shared Kotlin code
│   │   ├── androidMain/        # Android-specific implementations
│   │   ├── iosMain/            # iOS-specific implementations
│   │   ├── androidUnitTest/    # JVM/Android unit & BDD tests
│   │   └── commonTest/         # KMP common tests
├── gradle/             # Gradle wrapper and version catalogs
├── build.gradle.kts    # Root Gradle build script
├── settings.gradle.kts # Gradle settings
└── README.md           # This file
```

## Prerequisites

- **JDK 11** (recommended)
- **Android Studio Hedgehog+** (or IntelliJ IDEA with KMP plugin)
- **Android SDK 33+**
- **Gradle 8+** (wrapper included)
- **Kotlin 2.2+**

## Setup Instructions

1. **Clone the repository**
   ```sh
   git clone <your-repo-url>
   cd CashiTest
   ```
2. **Set JAVA_HOME to JDK 11**
   - Windows: `setx JAVA_HOME "C:\Program Files\Java\jdk-11"`
   - Linux/macOS: `export JAVA_HOME=/path/to/jdk-11`
3. **Open in Android Studio**
   - File → Open → Select project root
   - Let Gradle sync finish
4. **Configure Android emulator or connect a device**

## Running the App (Android)

- In Android Studio: Select `androidApp` and click **Run** (green arrow)
- Or from terminal:
  ```sh
  ./gradlew :androidApp:installDebug
  adb shell am start -n com.vaderot.cashi_test.android/.MainActivity
  ```

## Running Tests

### Unit & BDD Tests (JVM/Android)

```sh
./gradlew :shared:testDebugUnitTest
```

- To run only BDD tests:
  ```sh
  ./gradlew :shared:testDebugUnitTest --tests "*PaymentFeatureSpecTest*"
  ```
- To run only unit tests:
  ```sh
  ./gradlew :shared:testDebugUnitTest --tests "*PaymentValidatorTest*"
  ./gradlew :shared:testDebugUnitTest --tests "*ProcessPaymentUseCaseTest*"
  ./gradlew :shared:testDebugUnitTest --tests "*SavePaymentUseCaseTest*"
  ./gradlew :shared:testDebugUnitTest --tests "*GetPaymentsUseCaseTest*"
  ```

### Common KMP Tests

```sh
./gradlew :shared:allTests
```

## Troubleshooting / FAQ

- **Build fails with Java version error:** Ensure JAVA_HOME points to JDK 11.
- **Gradle sync issues:** Try `./gradlew --refresh-dependencies`.
- **Android Studio cannot find device:** Check that an emulator is running or a device is connected.
- **Spek BDD tests not found:** Make sure you use the correct test runner (JUnit5) and dependencies are synced.

## Documentation & Links

- [Kotlin Multiplatform Docs](https://kotlinlang.org/docs/multiplatform.html)
- [Koin DI](https://insert-koin.io/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Spek BDD](https://spekframework.org/)
