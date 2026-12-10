# FitProgress

**FitProgress** is a native Android application designed to help users track their personal fitness progress and monitor changes over time.

## ✨ Functionality Overview

The application focuses on the following core areas:

| Feature                  | Description                                             |
| ------------------------ | ------------------------------------------------------- |
| **Fitness Tracking**     | Capture and maintain personal fitness progress.         |
| **Progress Overview**    | Get an overview of recorded fitness data.               |
| **Progress History**     | Keep track of changes over time.                        |
| **Personal Development** | Make individual fitness improvements easier to monitor. |

*The feature overview describes the intended application scope; individual implementation details may evolve.*

## 🏗️ Architecture Overview

The following diagram illustrates the conceptual application structure and the relationship between the user interface, application logic, and fitness data.

```mermaid
flowchart TB
    USER(["👤 User"])

    subgraph APP["FitProgress · Android Application"]
        UI["📱 User Interface"]
        LOGIC["⚙️ Application Logic"]
        TRACK["💪 Fitness Tracking"]
        PROGRESS["📊 Progress Overview"]
        HISTORY["📈 Progress History"]
        DATA[("💾 Fitness Data")]
    end

    USER --> UI
    UI --> LOGIC
    LOGIC --> TRACK
    LOGIC --> PROGRESS
    LOGIC --> HISTORY
    TRACK <--> DATA
    PROGRESS --> DATA
    HISTORY --> DATA

    classDef user fill:#e8f0fe,stroke:#4285f4,color:#17365d
    classDef ui fill:#dceeff,stroke:#3182ce,color:#17365d
    classDef logic fill:#e5e1f7,stroke:#7564b5,color:#30265c
    classDef feature fill:#e1f3eb,stroke:#32966b,color:#174d36
    classDef data fill:#fff0d9,stroke:#d69b36,color:#684510

    class USER user
    class UI ui
    class LOGIC logic
    class TRACK,PROGRESS,HISTORY feature
    class DATA data
```

## 🚀 Getting Started

### Prerequisites

- Android SDK
- JDK (version required by the Gradle build)

### Installation

Clone the repository:

```bash
git clone https://github.com/ronnyfriedland/android-fitprogress.git
cd android-fitprogress
```

Open the project in Android Studio, allow Gradle synchronization to finish, and run the application on an Android emulator or physical device.

Alternatively, build the project from the command line:

```bash
./gradlew build
```

## 📁 Project Structure

```text
android-fitprogress/
├── app/                  # Android application
├── specs/                # Project specifications
├── build.gradle.kts      # Root Gradle build configuration
├── gradle.properties     # Gradle configuration
└── settings.gradle.kts   # Project module configuration
```

*Developed by [Ronny Friedland](https://github.com/ronnyfriedland).*
