# Namma Metro Sahaya - Master Build Prompt

🚇 Master Build Prompt — Namma Metro Sahaya

## SYSTEM CONTEXT

You are an expert Android developer. Build a complete, production-ready Android application called "Namma Metro Sahaya" — a first-timer's visual metro guide for Bengaluru's Namma Metro, targeted at rural visitors who are unfamiliar with urban transit systems. The app must be empathetic, offline-capable, and available in large-font Kannada.

## TECH STACK

- Language: Kotlin
- Min SDK: 24 (Android 7.0)
- Target SDK: 34
- UI Framework: Jetpack Compose (Material Design 3)
- Architecture: MVVM + Clean Architecture
- DI: Hilt
- Database: Room (SQLite)
- Navigation: Jetpack Navigation Component
- Async: Kotlin Coroutines + Flow
- Network: Retrofit 2 + OkHttp (for GenAI API)
- Image Loading: Coil
- AI Integration: Groq Cloud API (llama-3.3-70b-versatile)
- Build System: Gradle (Kotlin DSL)

## PROJECT STRUCTURE

```
app/
├── data/
│   ├── local/
│   │   ├── db/           # Room database, DAOs, entities
│   │   └── assets/       # Seeded JSON for metro graph + exits
│   ├── remote/           # Groq API Retrofit service
│   └── repository/       # Repository implementations
├── domain/
│   ├── model/            # Station, Route, Step, ExitGate, Fare
│   ├── usecase/          # FindRoute, GetVisualGuide, FindExit, AskAI
│   └── graph/            # Metro graph + Dijkstra engine
├── ui/
│   ├── home/             # Journey input screen
│   ├── guide/            # Stepper visual guide screen
│   ├── interchange/      # Interchange navigator screen
│   ├── exit/             # Exit finder screen
│   ├── fare/             # Fare & time summary screen
│   └── settings/         # Language + font size toggle
└── core/
    ├── di/               # Hilt modules
    ├── theme/            # Colors, Typography, Shapes
    └── util/             # Extensions, Constants
```

## SCREEN SPECIFICATIONS

### SCREEN 1 — Home / Journey Input
File: ui/home/HomeScreen.kt

UI Elements:
- App logo + tagline in Kannada ("ನಮ್ಮ ಮೆಟ್ರೋ ಸಹಾಯ")
- Two large TextFields:
  - "ನೀವು ಎಲ್ಲಿದ್ದೀರಿ?" (Where are you?)
  - "ನೀವು ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?" (Where do you go?)
- Autocomplete dropdown sourced from Room DB (all station names)
- Mic button → SpeechRecognizer for voice input (Kannada locale)
- "ದಾರಿ ತೋರಿಸಿ" (Show Route) CTA button — prominent, full-width
- Bottom sheet: "AI ಸಹಾಯ" — free text query input for GenAI

State: HomeUiState { fromStation, toStation, isLoading, error }
ViewModel: HomeViewModel — validates input, triggers FindRouteUseCase

### SCREEN 2 — Visual Step Guide (Core Feature)
File: ui/guide/VisualGuideScreen.kt

UI Elements:
- Top progress bar showing step X of N
- Stepper component: vertical list of Step cards, each containing:
  - Step number circle (Purple/Green based on line)
  - Station name in Kannada + English
  - Direction instruction (e.g., "ಹಸಿರು ಮಾರ್ಗ ಅನುಸರಿಸಿ")
  - Station photo (loaded from local assets via Coil)
  - Line color badge (Purple pill / Green pill)
- Interchange card (special highlighted card):
  - Red/Gold border
  - Text: "ಇಲ್ಲಿ ಲೈನ್ ಬದಲಿಸಿ" (Change line here)
  - Platform switching diagram (static vector drawable)
- "ಮುಂದಿನ ಹೆಜ್ಜೆ" (Next Step) / "ಹಿಂದೆ" (Previous) buttons
- Floating "ನನ್ನ ಸ್ಥಾನ" (My Stop) chip — highlights current step

### SCREEN 3 — Interchange Navigator
File: ui/interchange/InterchangeScreen.kt

Trigger: Automatically shown when route passes through Majestic (Krantivira Sangolli Rayanna) or any multi-line node.

UI Elements:
- Full-screen card with GOLD top border
- Station name: "ಮೆಜೆಸ್ಟಿಕ್ (ಕ್ರಾಂತಿವೀರ ಸಂಗೊಳ್ಳಿ ರಾಯಣ್ಣ)"
- Animated arrow diagram: Purple platform → stairs → Green platform
- Step list for platform switching
- "ಮುಂದುವರಿಯಿರಿ" (Continue Journey) button

### SCREEN 4 — Exit Finder
File: ui/exit/ExitFinderScreen.kt

UI Elements:
- Station name header
- Grid of ExitGate cards (2-column)
- Search bar for landmarks
- Highlighted recommended gate

### SCREEN 5 — Fare & Time Summary
File: ui/fare/FareSummaryScreen.kt

UI Elements:
- Journey summary card
- Large fare display
- Travel time
- Token/Card info box

## DATA MODELS

```kotlin
data class Station(
    val id: String,
    val nameEnglish: String,
    val nameKannada: String,
    val line: MetroLine,
    val sequenceNumber: Int,
    val isInterchange: Boolean,
    val photoAsset: String,
    val exits: List<ExitGate>
)

data class Edge(
    val fromId: String,
    val toId: String,
    val travelTimeSeconds: Int,
    val fareRupees: Int
)

data class JourneyStep(
    val stepNumber: Int,
    val stationName: String,
    val stationNameKannada: String,
    val instruction: String,
    val instructionKannada: String,
    val photoAssetPath: String,
    val lineColor: MetroLine,
    val isInterchange: Boolean,
    val interchangeInstruction: String?
)

data class ExitGate(
    val gateNumber: String,
    val landmarkKannada: String,
    val landmarkEnglish: String,
    val walkingDistanceMeters: Int,
    val category: LandmarkCategory,
    val photoAssetPath: String
)
```

## GENAI INTEGRATION

Interface: GroqService for llama-3.3-70b-versatile API
- Prompt template to extract station pairs from user queries
- Full conversation history support in Chat screen
- Graceful offline fallback with SnackBar message

## OFFLINE STRATEGY

- Bundle metro_graph.json in assets/
- On first launch: MetroGraphSeeder reads JSON → inserts into Room DB
- Station photos bundled in res/drawable/ (compressed WebP)
- Visual Guide MUST function with zero network

## DIJKSTRA PATHFINDING

Standard Dijkstra algorithm on weighted graph where weight = travelTimeSeconds.

## KEY QUALITY REQUIREMENTS

- ✅ App launch under 2 seconds
- ✅ Visual Guide works offline (Airplane Mode)
- ✅ Kannada text renders on all Android 7+ devices
- ✅ All touch targets minimum 48dp × 48dp
- ✅ No English-only screens
- ✅ Graceful error states
- ✅ Back navigation works correctly
- ✅ No crashes on Kannada Unicode characters
