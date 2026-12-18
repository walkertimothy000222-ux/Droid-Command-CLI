# xynnyx.ai

An Android-first personal agent that can help plan and carry out developer tasks through Termux, with a human-readable plan and explicit approval gates.

**Stage:** Minimal Android dashboard shell scaffolded; device install is not yet verified. The Android CI workflow builds, lints, and packages a debug APK. The project plan remains under review. Provider strategy is a replaceable interface with model selection deferred; this shell makes no model calls and has no workspace, network, or device-control access.

## Prioritized work list

Follow these steps in order. Keep the project plan in draft until its open decisions are reviewed and approved. Do not enable file writes, command execution, provider calls, or new Android permissions ahead of that approval.

1. **Set the supported Android floor:** Complete. The app must run on Android 10 or newer (API 29+); `minSdk` and this README specify API 29, and CI build/lint passed. Physical-device smoke testing remains in step 4.
2. **Resolve plan decisions:** Confirm the Kotlin/Jetpack Compose stack and decide the workspace access approach, backup and recovery behavior, interrupted-write handling, and audit-data retention. Keep model/provider selection deferred unless separately approved.
3. **Prove read-only workspace access:** Add a user-selected folder flow with no whole-device access. Test selection, cancellation, permission revocation, and that reads stay within the granted workspace. Keep writes and command execution disabled.
4. **Make verification representative:** CI now compiles the instrumentation-test sources and docs distinguish that from executing them. Run `connectedDebugAndroidTest` on a connected emulator or device, then smoke-test installation on an Android 10+ device.
5. **Build the reviewed planning flow:** After workspace scope and the plan are approved, implement project/task views and reviewable plans with a read-only oversight step. Keep Termux as a manual, user-initiated handoff; do not make model calls until a provider and data-sharing scope are approved.
6. **Enable edits only after recovery is proven:** Implement exact diff previews, one-time approval bound to the displayed patch and target, backup/recovery, and post-write verification. Test cancellation, process death, stale approval, and partial failure before enabling writes.
7. **Rehearse release separately:** Build a release-signed APK, verify its signature and checksum, and test clean installation and same-signer upgrade before distribution. Never commit signing keys.

## Current shell

- Dashboard-led home screen with Overview, Projects, and Tools destinations.
- A visible New task entry point that clearly explains planning is not connected yet.
- No permissions, account setup, model provider, or command execution.

## Build the starter APK

The project uses Kotlin, Jetpack Compose, and Gradle. With JDK 17+ and Android SDK Platform 36 installed:

```sh
./gradlew lintDebug assembleDebug
```

CI also compiles the Compose instrumentation-test sources with `compileDebugAndroidTestKotlin`, but does not execute them because the available Linux runner cannot boot the Android emulator reliably. With an emulator or Android device connected, run `./gradlew connectedDebugAndroidTest` to execute those tests. The first build should be installed and checked on a physical Android 10+ device before adding workspace or Termux integration.

The current build uses application ID `ai.xynnyx.app`, minimum API 29 (Android 10), target API 36, and compile API 36. Device installation still needs verification. Confirm SDK settings before any public release.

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
