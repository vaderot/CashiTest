# Architecture Overview: Kotlin Multiplatform (KMP)

## High-Level Structure

```
+-------------------+         +-------------------+
|   androidApp/     |         |     iosApp/       |
| (Android UI, DI)  |         |  (iOS UI, entry)  |
+-------------------+         +-------------------+
           \                     /
            \                   /
             +-----------------+
             |    shared/      |
             | (KMP module)    |
             +-----------------+
             |  domain/        |
             |  data/          |
             |  network/       |
             |  utils/         |
             +-----------------+
```

## Description

- **shared/**: Contains all business logic, models, repositories, use cases, and utilities. Written in common Kotlin, compiled for both Android and iOS.
- **androidApp/**: Android-specific UI (Jetpack Compose), DI setup, navigation, and platform code.
- **iosApp/**: iOS-specific UI (SwiftUI), entry point, and platform code.

## Crossplatform Potential

- **Business logic** (validation, payment processing, networking, repository pattern) is shared between Android and iOS.
- **UI and DI** are platform-specific, but can use the same shared logic.
- **Adding new platforms** (desktop, web) is possible by adding new targets and minimal platform code.

## Benefits

- **Single source of truth** for business logic
- **Reduced code duplication**
- **Consistent behavior** across platforms
- **Easier maintenance and testing**

## More Info

- [Kotlin Multiplatform Docs](https://kotlinlang.org/docs/multiplatform.html)
