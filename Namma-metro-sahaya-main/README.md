# ನಮ್ಮ ಮೆಟ್ರೋ ಸಹಾಯ — Namma Metro Sahaya

A first-timer's visual metro guide for Bengaluru's Namma Metro, targeted at rural visitors unfamiliar with urban transit. Offline-capable, Kannada-first, with AI-powered query support.

---

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### 1. Clone / Open the Project
Open the `Namma-Metro-Sahaya` folder in Android Studio.

### 2. Configure Groq API Key
1. Get a free API key from [Groq Cloud Console](https://console.groq.com/keys)
2. Open (or create) `local.properties` in the project root
3. Add:
   ```
   GROQ_API_KEY=your_actual_api_key_here
   ```
   > ⚠️ Never commit `local.properties` to version control.

### 3. Build & Run
```bash
./gradlew assembleDebug
```
Or press **Run ▶** in Android Studio.

---

## Architecture

```
MVVM + Clean Architecture
├── UI Layer       → Jetpack Compose screens + ViewModels
├── Domain Layer   → Use cases, models, Dijkstra pathfinder
└── Data Layer     → Room DB, Groq Cloud API, Repository
```

## Key Features

| Feature | Details |
|---|---|
| 🗺️ Route Finding | Dijkstra on full Purple + Green line graph |
| 🚉 Visual Guide | Step-by-step station cards with photos |
| 🔄 Interchange | Animated Majestic interchange navigator |
| 🚪 Exit Finder | 10+ pre-mapped exits with landmarks |
| 💰 Fare Summary | Calculated fare + travel time |
| 🤖 AI Help | Groq Llama-3.3 natural language queries |
| ✈️ Offline | All core features work in Airplane Mode |
| 🇮🇳 Kannada | Full Kannada UI with large font support |

## Metro Network

- **Purple Line**: Whitefield ↔ Mysuru Road (33 stations)
- **Green Line**: Nagasandra ↔ Silk Institute (27 stations)
- **Interchange**: Majestic (Krantivira Sangolli Rayanna)

## Offline Strategy

The `metro_graph.json` is bundled in `assets/` and seeded into Room DB on first launch. All routing, visual guide, fare calculation, and exit finder work with zero network. Only the AI Help feature requires internet.

## Screens

1. **Home** — Station search with voice input + AI query
2. **Fare Summary** — Fare, time, token/card instructions
3. **Visual Guide** — Step-by-step journey with interchange detection
4. **Interchange Navigator** — Animated Majestic platform switching guide
5. **Exit Finder** — Gate grid with landmark search
6. **Settings** — Language (English/ಕನ್ನಡ) + Font size toggle

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Hilt (DI) + Room (SQLite) + Retrofit (Groq API)
- Kotlin Coroutines + Flow + DataStore
- Coil (image loading) + Navigation Compose
