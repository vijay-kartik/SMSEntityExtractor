# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an Android application called "SMSEntityExtractor" built with Kotlin and Jetpack Compose. The project uses:
- **Target SDK**: 34 (API level 34)
- **Min SDK**: 33 (API level 33) 
- **Compose**: For modern Android UI development
- **Kotlin**: Version 2.0.0
- **Android Gradle Plugin**: 8.7.3

## Architecture

MVVM architecture with clean code principles following SOLID design patterns:

### Project Structure
- `app/src/main/java/com/example/smsentityextractor/` - Main application code
- `MainActivity.kt` - Entry point with Compose UI setup
- `ui/theme/` - Compose theming (Color, Theme, Type)

### Core Components

**Data Layer:**
- `data/model/BillEntity.kt` - Data models for extracted bill information
- `data/repository/MLKitEntityExtractionRepository.kt` - ML Kit integration implementation

**Domain Layer:**
- `domain/model/ExtractionResult.kt` - Result wrapper for extraction operations
- `domain/repository/EntityExtractionRepository.kt` - Repository interface (abstraction)

**Presentation Layer:**
- `presentation/viewmodel/SMSEntityExtractorViewModel.kt` - ViewModel handling business logic
- `presentation/ui/screen/SMSEntityExtractorScreen.kt` - Main screen composable
- `presentation/ui/components/EntityResultCard.kt` - Reusable UI component for displaying results

### Key Features
- **ML Kit Entity Extraction**: Extracts money amounts, dates, and other entities from SMS text
- **Bill-Specific Pattern Matching**: Custom regex patterns for merchant names, payment types, due dates
- **Clean Architecture**: Separation of concerns with clear data flow
- **Compose UI**: Modern declarative UI with Material 3 design

## Development Commands

### Build Commands
```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK  
./gradlew assembleRelease

# Full build (includes tests)
./gradlew build

# Clean build artifacts
./gradlew clean
```

### Test Commands
```bash
# Run all checks (lint, tests, etc.)
./gradlew check

# Run unit tests
./gradlew test

# Install and run debug build on connected device
./gradlew installDebug

# Install debug tests on connected device
./gradlew installDebugAndroidTest
```

### Development Tools
```bash
# View signing configuration
./gradlew signingReport

# Check if Jetifier is needed
./gradlew checkJetifier

# List all available tasks
./gradlew tasks
```

## Key Configuration Files

- `build.gradle.kts` (root) - Project-level build configuration
- `app/build.gradle.kts` - App module build configuration with dependencies
- `gradle/libs.versions.toml` - Centralized dependency version management
- `settings.gradle.kts` - Project settings and module inclusion
- `app/src/main/AndroidManifest.xml` - App manifest with permissions and activities

## Dependencies

Dependencies are managed through the version catalog in `gradle/libs.versions.toml`. Key dependencies include:
- **Compose BOM** for UI components
- **AndroidX Core, Lifecycle, and Activity** libraries
- **ML Kit Entity Extraction** (`mlkit-entity-extraction`) for text analysis
- **Lifecycle ViewModel Compose** for state management
- **JUnit and Espresso** for testing

Use `libs.` references in build files to reference dependencies from the version catalog.

## Entity Extraction Features

The app extracts these bill-related entities from SMS text:

### Supported Entities
- **Merchant Display Name**: Business or service provider name
- **Amount**: Payment amounts with currency
- **Due Date**: Payment due dates in various formats
- **Payment Type**: Method of payment (UPI, credit card, debit card, etc.)

### Implementation Details
- Uses Google ML Kit for primary entity extraction (MoneyEntity, DateTimeEntity)
- Falls back to custom regex patterns for bill-specific entities
- Confidence scoring based on extracted field completeness
- Supports multiple date formats and currency representations