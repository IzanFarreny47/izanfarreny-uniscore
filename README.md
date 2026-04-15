# UniScore

UniScore is a native Android application designed to give university students a voice. It provides a collaborative platform where students can rate and review their academic experiences, including subjects, professors, and evaluation methods, while professors can view feedback and statistics.

## Features

* **Role-Based System:** Distinct interfaces and permissions for Students and Professors.
* **Comprehensive Review System:** Rate and comment on Subjects, Professors, Classes, and Evaluation Methods.
* **Real-time Statistics:** View aggregated data and average ratings for different academic modules.
* **Cloud Database:** Real-time data synchronization using Firebase Firestore.
* **Modern Architecture:** Strict adherence to Clean Architecture principles and MVVM pattern.

## Tech Stack & Architecture

* **Language:** Java
* **Platform:** Android SDK
* **Database & Auth:** Firebase Firestore
* **Architecture:** Clean Architecture (Multi-module) + MVVM (Model-View-ViewModel)
* **Build System:** Gradle

### Project Structure

The project is heavily decoupled into distinct modules to enforce separation of concerns:

* `presentation`: Contains all UI elements (Activities, Fragments, Adapters) and ViewModels.
* `domain`: The core business logic, entities (Models), and repository interfaces.
* `data`: Implementation of repositories, external API clients, and Firebase data sources.
* `features`: Specific use cases mapped to the application's core features.

## Getting Started

To get a local copy up and running, follow these simple steps.

### Prerequisites
* [Android Studio](https://developer.android.com/studio) (Latest version recommended)
* Java Development Kit (JDK 17 recommended)
* An Android device or Emulator for testing.

### Installation

1. **Clone the repository**
   ```sh
   git clone https://github.com/IzanFarreny47/izanfarreny-uniscore.git
   ```

2. **Open the project in Android Studio**
   * Open Android Studio and select `File -> Open`.
   * Navigate to the cloned folder and select it.

3. **Sync Gradle**
   * Wait for Android Studio to download dependencies and sync the Gradle files.

4. **Firebase Configuration**
   * The project relies on Firebase. Ensure the `google-services.json` file is present in the `app` (or `presentation`) directory to connect to the database. *(Note: If you are forking this, you will need to replace it with your own Firebase project credentials).*

5. **Build and Run**
   * Click on the green `Run 'app'` button in Android Studio or use the terminal:
   ```sh
   ./gradlew assembleDebug
   ```