# Contributing to Sonixa 🎵

Thank you for your interest in contributing to **Sonixa**! We welcome contributions from developers, audiophiles, designers, and testers of all skill levels.

---

## 📜 Table of Contents

1. [Code of Conduct](#-code-of-conduct)
2. [How Can I Contribute?](#-how-can-i-contribute)
3. [Development Setup](#-development-setup)
4. [Coding Standards & Style Guide](#-coding-standards--style-guide)
5. [Submitting a Pull Request](#-submitting-a-pull-request)
6. [Reporting Bugs](#-reporting-bugs)

---

## 🤝 Code of Conduct

This project and everyone participating in it is governed by the [Sonixa Code of Conduct](CODE_OF_CONDUCT.md). By participating, you are expected to uphold this code.

---

## 🛠️ How Can I Contribute?

- **Bug Fixes**: Resolve open issues or fix unexpected behavior.
- **Feature Enhancements**: Implement strategic items from the [Future Roadmap](README.md#-key-features-v240) or propose new audiophile features.
- **UI & Accessibility**: Polish Jetpack Compose components, Material 3 compliance, or liquid glassmorphic themes.
- **Documentation**: Improve code comments, KDoc, or setup guides.
- **Testing**: Expand unit tests for parsers, ViewModels, or repository layers.

---

## 💻 Development Setup

### Prerequisites
- **Android Studio**: Ladybug / Jellyfish (or newer)
- **Android SDK**: Target & Compile SDK 37 (Min SDK 26)
- **JDK**: Java 11+
- **Gradle**: 8.x+ (handled via Gradle Wrapper)

### Quick Start
1. Fork the repository on GitHub.
2. Clone your fork locally:
   ```bash
   git clone https://github.com/YOUR_USERNAME/Sonixa.git
   cd Sonixa
   ```
3. Open the project in Android Studio.
4. Build and run unit tests to verify your environment:
   ```bash
   ./gradlew testDebugUnitTest
   ```

---

## 🎨 Coding Standards & Style Guide

- **Language**: 100% Kotlin with idiomatic coroutines, flows, and structured concurrency.
- **UI Framework**: Declarative Jetpack Compose with Material 3 styling and Unidirectional Data Flow (UDF).
- **Architecture**: MVVM with Dagger Hilt dependency injection.
- **Code Style**:
  - Keep Composable functions modular and lightweight.
  - Expose read-only `StateFlow` from ViewModels instead of mutable state wrappers.
  - Ensure all database/I/O queries execute off the main thread (`Dispatchers.IO`).
  - Annotate domain entities with `@Immutable` or `@Stable` for Compose compiler optimization.

---

## 🚀 Submitting a Pull Request

1. Create a descriptive topic branch off `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Make your changes cleanly and write tests where applicable.
3. Ensure all unit tests pass locally:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Commit your changes using conventional commit messages (`feat:`, `fix:`, `refactor:`, `docs:`, `test:`).
5. Push to your fork and submit a Pull Request targeting the `main` branch.

---

## 🐛 Reporting Bugs

When submitting a bug report via [GitHub Issues](https://github.com/pixelpushers7/Sonixa/issues), please include:
- Android OS version and device model.
- Clear steps to reproduce the issue.
- Expected vs. actual behavior.
- Relevant logcat snippets or local crash log contents (`Sonixa_Debug_Log.txt`).
