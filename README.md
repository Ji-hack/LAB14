# Android Secure Storage — Lab 14

A demonstration Android application (Java) showcasing the different local storage strategies available on Android:

- **SharedPreferences** — plain key/value persistence
- **EncryptedSharedPreferences** — AES-256 encrypted token storage
- **Internal file storage** — private text and JSON files
- **Cache directory** — temporary data with bulk-purge support
- **External app-specific storage** — files accessible outside the sandbox

## Features

| Button | Action |
|---|---|
| Save Settings | Persists username, language, theme and optional API token |
| Load Settings | Restores saved session from SharedPreferences |
| Export JSON | Writes a sample student list to `students.json` |
| Import JSON | Reads and displays the stored student list |
| Clear All | Wipes every storage location and resets the UI |

## Project Structure

```
app/src/main/java/com/example/securestoragejava/
├── ui/          MainActivity.java
├── model/       Student.java
├── prefs/       AppPrefs.java · SecurePrefs.java
├── files/       StudentsJsonStore.java · InternalTextStore.java
├── external/    ExternalAppFilesStore.java
└── cache/       CacheStore.java
```

## Requirements

- Android Studio Hedgehog or later
- minSdk 26 · targetSdk 35
- Gradle 8.x

## How to Run

1. Clone or extract the project
2. Open in Android Studio
3. Run on an emulator or physical device (API 26+)

## Storage Overview

| Class | Mechanism | Encrypted |
|---|---|---|
| `AppPrefs` | SharedPreferences | No |
| `SecurePrefs` | EncryptedSharedPreferences (AES-256-GCM) | Yes |
| `StudentsJsonStore` | Internal JSON file | No |
| `InternalTextStore` | Internal text file | No |
| `ExternalAppFilesStore` | External app-specific dir | No |
| `CacheStore` | Cache directory | No |
