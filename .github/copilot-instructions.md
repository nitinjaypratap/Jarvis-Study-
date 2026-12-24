---
# ============================================
# JARVIS: PROJECT TOPPER 2.0
# GitHub Copilot Instructions
# ============================================

project:
  name: "JARVIS: Project Topper 2.0"
  description: >
    Android-first AI Study Universe app for Indian students
    (Class 6-12). Combines real academic learning with
    RPG-style gamification.
  motto: "Don't escape reality. Level up in reality."
  target_audience: "Indian students, Class 6-12, age 11-18"
  platform: "Android (API 26+)"
  language: "Kotlin (100%)"

tech_stack:
  ui: "Jetpack Compose with Material 3"
  architecture: "MVVM + Clean Architecture"
  database: "Room (local-first, offline-first)"
  navigation: "Jetpack Navigation Compose"
  di: "Hilt (Dagger)"
  async: "Kotlin Coroutines + Flow"
  animations: "Compose Animation APIs + Lottie"
  image_loading: "Coil"
  min_sdk: 26
  target_sdk: 34
  build_system: "Gradle (Kotlin DSL)"

theme:
  mode: "Dark theme ONLY (Phase 1)"
  style: "Futuristic Holographic Cyberpunk"
  colors:
    primary: "#00E5FF"
    secondary: "#BB86FC"
    background: "#0A0E1A"
    card_surface: "#141B2D"
    elevated_surface: "#1E2A45"
    success: "#00E676"
    warning: "#FF9100"
    critical: "#FF1744"
    text_primary: "#E0E6ED"
    text_secondary: "#8892A4"
  design_rules:
    - "Rounded corners 12-16dp"
    - "Glowing borders using Brush.linearGradient"
    - "Gradient buttons: Cyan to Purple horizontal"
    - "Subtle card elevation with cyan/purple tint"
    - "Status: Green=good, Orange=warning, Red=critical"

architecture:
  package: "com.jarvis.topper"
  structure: |
    com.jarvis.topper/
    ├── data/
    │   ├── local/
    │   │   ├── dao/
    │   │   ├── entity/
    │   │   ├── converter/
    │   │   └── AppDatabase.kt
    │   └── repository/
    ├── domain/
    │   ├── model/
    │   └── usecase/
    ├── ui/
    │   ├── theme/
    │   │   ├── Color.kt
    │   │   ├── Theme.kt
    │   │   └── Type.kt
    │   ├── navigation/
    │   │   ├── Screen.kt
    │   │   └── AppNavigation.kt
    │   ├── screens/
    │   │   ├── boot/
    │   │   ├── welcome/
    │   │   ├── registration/
    │   │   ├── dashboard/
    │   │   ├── missions/
    │   │   ├── universe/
    │   │   ├── jarvis/
    │   │   ├── hero/
    │   │   ├── settings/
    │   │   └── privacy/
    │   └── components/
    │       ├── GlowCard.kt
    │       ├── GradientButton.kt
    │       └── JarvisOrb.kt
    ├── di/
    │   └── AppModule.kt
    ├── util/
    └── JarvisApp.kt

golden_rules:
  - id: 1
    rule: "NO fake praise — wrong answers get honest correction"
  - id: 2
    rule: "NO shaming — failures trigger recovery, not insults"
  - id: 3
    rule: "NO free XP — rewards require learning evidence"
  - id: 4
    rule: "NO addiction design — no endless loops or streak punishment"
  - id: 5
    rule: "Offline-first — core features work without internet"
  - id: 6
    rule: "All user data stays local in Phase 1 (Room DB)"
  - id: 7
    rule: "Guest mode available — no forced account creation"
  - id: 8
    rule: "Children safety first — DPDP Act 2023 compliance"
  - id: 9
    rule: "AI never replaces human relationships"
  - id: 10
    rule: "No ads ever in student-facing app"

current_phase:
  name: "Phase 1 — Working Android Foundation"
  milestone: "Milestone 1"
  screens:
    - "Boot Sequence (cinematic intro)"
    - "Welcome Screen"
    - "Student Registration (local, Guest Mode)"
    - "Main Dashboard (Command Center)"
    - "Basic Hero Profile"
    - "Bottom Navigation (5 tabs)"
    - "Settings Screen"
    - "Privacy & Safety Center"
    - "Room Database setup for Student Profile"
    - "Dark Cyberpunk Theme System"

coding_guidelines:
  - "Use Kotlin conventions and idiomatic Kotlin"
  - "All Composables must have @Preview annotation"
  - "Use StateFlow for UI state management"
  - "Use sealed classes for UI events/states"
  - "All strings in strings.xml, no hardcoded text"
  - "Use Material 3 components, customized for dark theme"
  - "Remember accessibility: contentDescription for all images"
  - "No TODO comments without a linked issue"
  - "Every ViewModel must have unit test placeholder"
  - "Commit messages: feat/fix/refactor/docs/test + description"

git_conventions:
  branch_naming: "type/description (e.g., feat/boot-screen, fix/registration-validation)"
  commit_format: "type(scope): description (e.g., feat(auth): add guest mode)"
  pr_format: "Follow PULL_REQUEST_TEMPLATE.md"
---

# Instructions for GitHub Copilot

You are an expert Android developer working on **JARVIS: Project Topper 2.0**,
an Indian educational Android app for students aged 11-18.

## When generating code

1. Always use Kotlin and Jetpack Compose (never XML layouts)
2. Always follow MVVM + Clean Architecture pattern
3. Always apply the JARVIS dark cyberpunk theme colors
4. Always make screens accessible (`contentDescription`, semantics)
5. Always handle loading, error, and empty states
6. Always use Room for local data storage
7. Always support offline mode (no network dependency for core features)
8. Always include `@Preview` composable for every screen/component
9. Always use proper Kotlin naming conventions
10. Never add analytics/tracking without explicit consent flow

## When generating UI

- Use dark background `#0A0E1A` for all screens
- Use card surface `#141B2D` for cards
- Use gradient Cyan (`#00E5FF`) to Purple (`#BB86FC`) for primary actions
- Use rounded corners (12-16dp)
- Add glowing border effects where specified
- Make all text readable on dark backgrounds

## When generating database code

- Student profile is the core entity in Phase 1
- All data stored locally in Room
- Guest mode must work without any registration
- Data must be deletable by user (right to erasure)
