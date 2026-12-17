# xynnyx.ai

An Android-first personal agent that can help plan and carry out developer tasks through Termux, with a human-readable plan and explicit approval gates.

**Stage:** Minimal Android dashboard shell scaffolded; device install is not yet verified. The Android CI workflow builds, lints, and packages a debug APK. The project plan remains under review. Provider strategy is a replaceable interface with model selection deferred; this shell makes no model calls and has no workspace, network, or device-control access.

## Current shell

- Dashboard-led home screen with Overview, Projects, and Tools destinations.
- A visible New task entry point that clearly explains planning is not connected yet.
- No permissions, account setup, model provider, or command execution.

## Build the starter APK

The project uses Kotlin, Jetpack Compose, and Gradle. With JDK 17+ and Android SDK Platform 36 installed:

```sh
./gradlew lintDebug assembleDebug
```

With an emulator already running, also run `./gradlew connectedDebugAndroidTest` to execute the Compose UI tests. Emulator tests are not part of hosted CI because the available Linux runner cannot boot the Android emulator reliably. The first build should be installed and checked on a physical Android device before adding workspace or Termux integration.

The starter uses application ID `ai.xynnyx.app`, minimum API 24, target API 36, and compile API 36 as provisional build settings. Confirm these before any public release.

Pull requests run the Android CI workflow, which builds, lints, and uploads a debug APK. Request a separate Copilot code review on the pull request if your account has access; its availability and usage limits depend on your plan. No AI API key is used by CI. See [the Android reviewer contract](docs/ANDROID_REVIEWER.md).

## Design documents

- [Project plan](docs/PROJECT_PLAN.md)
- [Plan oversight reviewer](docs/OVERSIGHT_REVIEWER.md)
- [Android implementation reviewer](docs/ANDROID_REVIEWER.md)
- [Permission and rule tree](docs/POLICY_RULE_TREE.md)
- [Research sourcebook](docs/RESEARCH_SOURCEBOOK.md)
- [Tools to add](docs/TOOLS_TO_ADD.md)
- [APK build and distribution plan](docs/APK_BUILD_AND_DISTRIBUTION.md)

The first prototype will not execute commands through Termux; it will show/copy a prepared command for the user to run. A direct Termux bridge can be evaluated later. Accessibility automation, broad file access, media editing, general browser actions, and battery setting changes are explicitly outside the first milestone.

The target is a self-authored, signed APK distributed outside Google Play. Research sources are for learning and design constraints, not code to copy into the app.

## Safety stance

The agent should be useful without root access or blanket device permissions. Tools receive only the capability and workspace needed for the current action. High-impact actions require a clear preview and one-time user approval. Agent personality changes tone, never permission or policy.
