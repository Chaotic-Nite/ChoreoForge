# ChoreoForge

ChoreoForge is an Android mobile application designed to help fight directors, choreographers,
instructors, and stage combat enthusiasts to be able to create, organize, and manage 
SAFD style stage combat choreography.

The application provides tools for organizing scenes, managing combatants, building choreography 
sequences, and maintaining a reusable library of stage combat movements. Its goal is to make 
choreography documentation more accessible, organized, and efficient while supporting the creative 
workflow of theatrical combat.

## Features
### Scene Management
- Create and manage scenes for a production and cluster simple sequences together.
- Record scene descriptions, combatant counts, and weapon classifications.
- Add, edit, and manage combatants within each scene.
- View scene information and associated choreography.
- Delete scenes and their associated choreography.

### Choreography Editor
- Create and organize choreography sequences within a scene.
- Add individual choreography actions and have them automatically counted for easy reading.
- Assign aggressors and one or more targets to actions.
- Record defensive responses for individual combatants.
- Include notes for actions and responses.
- Edit and delete existing choreography actions.
- Add additional sequences and manage count continuity between sequences.
- Switch between viewing and editing modes.
- Display choreography in a structured, combatant-oriented table.

### Movement Library
- Browse a collection of preloaded stage combat movements and terminology.
- Search movements by name or description.
- Filter movements by category.
- View movement descriptions, usage notes, and safety-related information.
- Create and edit custom movements.
- Define suggested responses for movements.
- Record edge-check requirements and off-hand support.

### Exporting
- Export choreography as a PDF document.
- Export choreography as an Excel spreadsheet.
- Preserve the structured combatant and count organization in exported documents.

## Technology Stack

ChoreoForge is developed using the following technologies:

| Technology | Purpose |
|---|---|
| Java | Application programming language |
| XML | Android user interface layouts |
| Android SDK | Mobile application development framework |
| Android Studio | Integrated development environment |
| Room | Local database abstraction layer |
| SQLite | Local relational data storage |
| RecyclerView | Dynamic lists and structured content |
| Gradle | Build automation and dependency management |
| JUnit | Unit testing |
| AndroidX Test / Espresso | Android instrumentation and UI testing |

## System Requirements

- Android Studio with Android SDK support.
- Java 11.
- Android SDK 37 for compilation.
- Android device or emulator running Android 8.0 (API 26) or higher.
- Gradle build support.

## Installation and Setup

1. Clone or download the ChoreoForge repository.
2. Open Android Studio.
3. Select **Open** and choose the project's root directory.
4. Allow Android Studio to synchronize the Gradle project and download required dependencies.
5. Connect an Android device or start an emulator running Android 8.0 or later.
6. Select the `app` run configuration.
7. Build and run the application.

### Building the APK

To build a debug APK from the project root, run:

```bash
./gradlew assembleDebug
```

On Windows, use:

```bash
gradlew.bat assembleDebug
```

The generated debug APK will be located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Application Architecture

ChoreoForge uses a local database architecture built around Android Room and SQLite. Application data is stored directly on the device, allowing the application to function without requiring an internet connection, remote server, or cloud database.

The application separates responsibilities across several components:

- **Activities:** Handle application screens, user interactions, and navigation.
- **Adapters:** Populate RecyclerViews with scenes, movements, and other dynamic content.
- **Entities:** Represent database records such as scenes, combatants, sequences, choreography rows, actions, and movement templates.
- **DAOs:** Provide database operations for inserting, retrieving, updating, and deleting records.
- **Room Database:** Coordinates local persistence and database access.
- **Export Components:** Generate PDF and Excel versions of choreography documentation.

### Data Organization

The primary application data is organized around the following relationships:

- A scene contains combatants and sequences.
- A sequence contains choreography rows.
- A choreography row contains individual combatant actions.
- Actions can reference aggressors, targets, movement, and defensive responses.
- Movement templates provide reusable descriptions and suggested responses.
- Custom movement templates can be created and maintained independently of the preloaded movement library.

## Data Storage and Privacy

ChoreoForge uses local device storage through Room and SQLite.

- Application data remains stored locally on the device.
- No application server or cloud database is required.
- An internet connection is not required for normal application functionality.
- Users can manage their choreography directly on their Android device.

Uninstalling the application or clearing its application data may remove locally stored information. 
Users should export important choreography documentation to retain an external copy.

## Testing

ChoreoForge includes unit and instrumentation tests to verify application functionality.

Testing covers areas such as:

- Database-backed scene and combatant management.
- Scene creation, display, and navigation.
- Choreography sequence and action management.
- Movement library searching and filtering.
- Custom movement creation and editing.
- Movement response management.
- Activity navigation and user interface behavior.

### Running Tests

To execute local unit tests:

```bash
./gradlew test
```

To execute Android instrumentation tests on a connected device or emulator:

```bash
./gradlew connectedAndroidTest
```

On Windows, use `gradlew.bat` in place of `./gradlew`.

## Project Structure

The Android application is organized into functional packages and supporting resources.

```text
ChoreoForge/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/choreoforge/
│   │   │   │   ├── database/
│   │   │   │   ├── dao/
│   │   │   │   ├── movement/
│   │   │   │   ├── scene/
│   │   │   │   ├── sequence/
│   │   │   │   └── ui/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

## Intended Users

ChoreoForge is intended for:

- Stage combat instructors.
- Fight directors.
- Theatrical fight choreographers.
- Students learning stage combat.
- Theater productions that need organized choreography documentation.
- Enthusiasts who enjoy SAFD fighting.

## Project Goals

The primary goal of ChoreoForge is to provide a practical, accessible tool for documenting and 
managing theatrical fight choreography.

By combining scene organization, combatant management, reusable movement templates, structured 
choreography editing, and document export, the application is intended to help users maintain quick
consistent and readable choreography records throughout the production process.