# Arise Free - Free Workout & Fitness Tracker

A completely free, open-source Android workout and fitness tracking app with no paywalls, no subscriptions, and no ads. Built as a free alternative to commercial fitness apps.

## Features

### Core Features (All Free)
- **200+ Exercises** - Comprehensive exercise library with instructions, muscle groups, and equipment
- **Workout Programs** - Pre-built programs for strength, hypertrophy, HIIT, cardio, yoga, and more
- **Custom Workout Builder** - Create your own workouts with drag-and-drop exercises
- **Workout Player** - Timer, rest periods, set logging with weight/reps/RPE tracking
- **Progress Tracking** - Body measurements, progress photos, weight/body fat trends
- **Strength Charts** - Volume over time, personal records (using Vico charts)
- **Achievements** - Gamified milestones for motivation
- **Dark/Light Theme** - System-aware theme with manual override
- **Offline-First** - Works completely offline, no account required
- **Data Export** - Export all your data as JSON/CSV
- **Health Connect** - Sync with Google Health Connect (optional)

### No Paywalls
- ✅ All exercises unlocked
- ✅ All programs unlocked
- ✅ All features free
- ✅ No subscription required
- ✅ No ads
- ✅ No data selling

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3)
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Hilt
- **Database**: Room (SQLite)
- **Async**: Coroutines + Flow
- **Navigation**: Navigation Compose
- **Images**: Coil
- **Video**: ExoPlayer (Media3)
- **Charts**: Vico Compose
- **Background Work**: WorkManager
- **Health**: Health Connect
- **Build**: Gradle Kotlin DSL with Version Catalogs
- **CI/CD**: GitHub Actions

## Project Structure

```
arise-free/
├── app/
│   ├── src/main/
│   │   ├── java/com/arisefree/
│   │   │   ├── data/           # Data layer (Repository, DAOs, Room DB, Network)
│   │   │   ├── domain/         # Domain layer (Use cases, Models)
│   │   │   ├── presentation/   # UI layer (Screens, ViewModels, Navigation)
│   │   │   ├── di/             # Hilt modules
│   │   │   └── util/           # Extensions, constants
│   │   ├── res/                # Resources (strings, colors, themes, XML)
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── .github/workflows/          # CI/CD workflows
├── gradle/
│   └── libs.versions.toml      # Version catalog
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Getting Started

### Prerequisites
- Android Studio Koala (2024.1.1) or later
- JDK 17
- Android SDK 34

### Building Locally

1. Clone the repository:
```bash
git clone https://github.com/yourusername/arise-free.git
cd arise-free
```

2. Open in Android Studio and let it sync Gradle

3. Build the debug APK:
```bash
./gradlew assembleDebug
```

4. Install on device:
```bash
./gradlew installDebug
```

### Building Release APK

For signed release builds, you'll need a keystore:

1. Generate a keystore:
```bash
keytool -genkey -v -keystore keystore/release.keystore -alias arise-free -keyalg RSA -keysize 2048 -validity 10000
```

2. Set environment variables:
```bash
export KEYSTORE_PASSWORD=your_keystore_password
export KEY_ALIAS=arise-free
export KEY_PASSWORD=your_key_password
```

3. Build release:
```bash
./gradlew assembleRelease
```

The signed APK will be at `app/build/outputs/apk/release/app-release.apk`

## GitHub Actions CI/CD

The project includes two workflows:

### Build Workflow (`.github/workflows/build.yml`)
- Runs on every push/PR to main/develop
- Lint, unit tests, UI tests (API 24, 28, 34)
- Builds debug and unsigned release APK/AAB
- Uploads artifacts

### Release Workflow (`.github/workflows/release.yml`)
- Runs on tag push (v*)
- Builds signed release APK and AAB
- Creates GitHub Release with artifacts
- Auto-generates release notes

#### Required GitHub Secrets
- `KEYSTORE_BASE64` - Base64 encoded keystore file
- `KEYSTORE_PASSWORD` - Keystore password
- `KEY_ALIAS` - Key alias
- `KEY_PASSWORD` - Key password

To create the base64 keystore:
```bash
base64 -i keystore/release.keystore | pbcopy  # macOS
base64 -w 0 keystore/release.keystore  # Linux
```

## Data Model

### Core Entities
- **Exercise** - 200+ exercises with muscle groups, equipment, difficulty
- **Workout** - Collection of exercises with sets/reps/weight/rest
- **Program** - Multi-week workout plans
- **WorkoutSession** - Completed workout with logged sets
- **SetLog** - Individual set with weight, reps, RPE
- **BodyMeasurement** - Weight, body fat, measurements
- **ProgressPhoto** - Progress photos with tags
- **UserProfile** - Goals, level, equipment, preferences
- **Achievement** - Gamified milestones

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests: `./gradlew test`
5. Submit a PR

## License

MIT License - see [LICENSE](LICENSE) for details.

## Acknowledgments

- Exercise data from [wger.de](https://wger.de) (CC BY 4.0)
- Icons from Material Design Icons
- Charts by [Vico](https://github.com/patrykvegy/vico)

## Roadmap

- [ ] Wear OS support
- [ ] More detailed charts (Vico)
- [ ] Exercise video integration
- [ ] Social features (challenges, friends)
- [ ] AI-powered workout recommendations
- [ ] Nutrition tracking
- [ ] iOS version (Kotlin Multiplatform)