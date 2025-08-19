**Bill_it** is a Point of Sale (POS) billing application designed to streamline the billing process
for businesses. It allows users to:

* Create and manage products/items with details like name, price, and category.
* Generate bills quickly by adding items to a cart.
* Calculate totals, apply discounts, and manage taxes.
* (Potentially) Track sales and generate reports.

This is a Kotlin Multiplatform project targeting Android, iOS, Desktop.

* `/composeApp` is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - `commonMain` is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    `iosMain` would be the right folder for such calls.
  - `desktopMain` is for code that’s specific to the Desktop target.
    To run desktop apps execute following commend `gradle run`.


* `/iosApp` contains iOS applications. Even if you’re sharing your UI with Compose Multiplatform, 
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

## Project Structure and Architecture

This project follows a Clean Architecture approach, separating concerns into distinct layers:

* **Data Layer:** Responsible for fetching and storing data.
    * Uses **Ktor** for network requests.
    * Uses **SQLDelight** for local database storage.
* **Domain Layer:** Contains the business logic of the application.
    * This layer is platform-agnostic and defines use cases and entities.
* **Presentation Layer:** Handles the UI and user interaction.
    * Uses **Compose Multiplatform** for building the UI across all platforms.
    * Employs the **Model-View-Intent (MVI)** pattern.
        * **Model:** Represents the state of the UI.
        * **View (Composable functions):** Renders the UI based on the Model and forwards user
          Intents.
        * **Intent:** Represents user actions or events that can modify the Model.
* **Navigation:**
    * Uses **Navigation3** for navigation between screens in a multiplatform context.
* **Dependency Injection:**
    * Uses **Koin** for managing dependencies throughout the application.
* **Image Loading:**
    * Uses **Coil** for efficiently loading and displaying images from network or local sources.
* **Coroutines:**
    * Leverages Kotlin Coroutines for asynchronous programming, making network calls and database
      operations non-blocking.

## Libraries Used

* **Compose Multiplatform:** For building shared UI across Android, iOS, and Desktop.
* **Ktor:** For making HTTP requests.
* **SQLDelight:** For type-safe SQL database interactions.
* **Koin:** For dependency injection.
* **Coil:** For asynchronous image loading.
* **Kotlin Coroutines:** For asynchronous programming.

# Add Firebase, Goolge OAuth

To support google and firebase add following config file to

1. Add your google-services.json in composeApp/<Here>.
2. Add your GoogleService-info.plist for in iosApp/<Here>.
3. Add config.json in root of the project with following keys. Its used for Desktop and other common
   config.

```json
{
  "GOOGLE_CLIENT": "<YOUR KEY>",
  "GOOGLE_SECRET": "<YOUR SECRET>"
}
```

# Shared Configuration Generation

This Gradle task, `generateSharedConfig`, is responsible for generating a Kotlin object file (
`Config.kt`)
that contains constants derived from a JSON configuration file (`config.json`).
This allows for easy sharing of configuration values across different platforms (Android, iOS,
Desktop)
in a Kotlin Multiplatform project.

## How to Add Configuration

1. *Create `config.json`:**
   In the root directory of your project, create a file named `config.json`.
   This file will hold your configuration key-value pairs.

   Example `config.json`:
2. Run Gradle Script
   gradle compileKotlinMetadata it will generate Config.kt file in build/generated/sharedConfig
   directory.

3. Use it in any platform
   By simply calling Config.<key> you can access the value of the key in anywhere in project.

Note: Its not encrypted

## TODO
1. Android TV support
2. Billing History
3. Invoice View
4. Desktop Keyboard action support
5. More existing feature

DM For collab

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…