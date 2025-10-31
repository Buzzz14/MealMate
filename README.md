# MealMate

MealMate is an Android application designed to help users manage their meals, recipes, and nutrition tracking. The app provides a seamless experience for users to discover, save, and organize their favorite recipes while maintaining their nutritional goals.

## Features

- User Authentication with Firebase
- Recipe Discovery and Management
- Real-time Data Synchronization
- Interactive UI with Material Design
- Image Loading and Caching
- Pull-to-Refresh Functionality
- Navigation Component Implementation

## Project Structure

The project follows the standard Android project structure:
- `/app` - Contains the main application code
  - `/src/main` - Main source directory
    - `/java` - Java source files
    - `/res` - Resource files (layouts, drawables, values, etc.)
  - `build.gradle` - App-level build configuration
- `build.gradle` - Project-level build configuration
- `settings.gradle` - Project settings
- `gradle/` - Gradle wrapper and configuration

## Screen Hierarchy

Below is the screen hierarchy diagram showing the navigation flow of the application:

![Screen Hierarchy](screen-hierarchy.png)

## Technology Stack

- Java 11
- Android SDK (API Level 28+)
- Firebase Authentication and Firestore
- AndroidX Libraries
  - Navigation Component (v2.7.7)
  - SwipeRefreshLayout
  - AppCompat
  - ConstraintLayout
- Third-party Libraries
  - Glide (v4.16.0) for image loading
  - OkHttp (v4.9.1) for networking
  - Commons IO (v2.11.0)
  - Material Design Components

## Requirements

### Development Environment
- Android Studio Hedgehog (2023.1.1) or later
- Gradle 8.0+
- JDK 11 or later

### Device Requirements
- Minimum SDK: Android 9.0 (API Level 28)
- Target SDK: Android 14 (API Level 35)
- Adequate storage space for app installation
- Internet connectivity for recipe fetching and synchronization

## Building the Project

1. Clone the repository:
```bash
git clone [repository-url]
cd MealMate
```

2. Open Android Studio
3. Select "Open an Existing Project"
4. Navigate to the cloned directory and click "OK"
5. Wait for the Gradle sync to complete
6. Run the application using Shift + F10 or the "Run" button

## Testing

The project includes both unit tests and instrumentation tests:
- Unit Tests: Located in the `app/src/test` directory
- Instrumentation Tests: Located in the `app/src/androidTest` directory

To run tests:
- Unit Tests: `./gradlew test`
- Instrumentation Tests: `./gradlew connectedAndroidTest`

## Version

Current Version: 1.0 (Build 1)

## Contributors

- Sushan Bajracharya - Developer

---
Built with ❤️ for Android Mobile Development Module 