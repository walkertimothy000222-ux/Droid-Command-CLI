# Tools to add

This inventory separates tools Xynnyx uses to build the APK from capabilities exposed to the eventual user. Items are proposals; each needs scope, permission, failure behavior, tests, and an oversight review before implementation.

## Build, test, and release tools

| Tool | Purpose | Stage |
|---|---|---|
| Pinned JDK, Gradle Wrapper, Android Gradle Plugin, Android SDK Platform and Build Tools | Reproducible source-to-APK build | Foundation |
| Android Studio or another Kotlin/Android IDE | Editing, emulator management, debugger, layout/accessibility inspection | Foundation |
| Emulator plus at least one physical Android device | Test API levels, Termux handoff, install/update flow, and vendor background restrictions | Foundation |
| Gradle unit, instrumentation, and UI test runners | Test policy rules, file access, approval screens, and Android integration | MVP |
| Android Lint, formatting, dependency/license review, and static analysis | Catch platform, quality, and dependency risks before release | MVP |
| Debug/release APK build tasks, `apksigner`, and SHA-256 tooling | Produce and verify APK artifacts | MVP release rehearsal |
| Protected signing-key storage and release artifact channel | Keep release identity private and distribute signed APKs outside Play Store | Before any external release |
| Changelog, version code/name, signer fingerprint, checksums, and upgrade test | Make manual installation and later updates understandable/verifiable | Before any external release |

## MVP product tools

| Tool | What it does | Permission/safety boundary |
|---|---|---|
| Workspace picker | Lets the user choose a project folder/document tree | Use a user-granted scope; no whole-device scan |
| Workspace reader | Lists and reads supported project files | Exclude secrets and paths outside the grant |
| Plan builder | Converts a request into a task graph with dependencies, files, tools, and expected effects | No execution authority |
| Read-only plan overseer | Finds missing steps, scope drift, unsafe permissions, and vague success criteria | Cannot edit, execute, approve, or grant access |
| Rule-tree policy engine | Deterministically allows, denies, or requires confirmation for each action | Default deny; personality never overrides it |
| Approval broker | Shows one exact action/patch and records a one-time user decision | Never “approve all”; approval expires and is action-bound |
| Patch preview/apply/undo | Shows a diff, applies an approved patch in scope, and retains recovery information | No write before explicit approval; stop if scope cannot be guaranteed |
| Termux command handoff | Presents a command and working directory for the user to copy/run manually | No app-launched command execution in the first prototype |
| Task manager | Stores tasks, status, dependencies, and user-entered due dates | Scheduling is informational until Android execution is proven |
| Model-provider interface and stub | Keeps planner interfaces replaceable during the prototype | No model calls or project-data upload until a provider is selected |
| Preference editor | Stores only preferences the user deliberately saves | Visible, editable, and deletable; no silent profiling |
| Minimal action receipt | Records tool, target, policy result, approval, and outcome | No hidden chain-of-thought or transcript archive |
| Cancellation and recovery controller | Stops work, expires pending approvals, and reports partial results | Must not claim success after interruption |

## Later opt-in capability tools

| Tool | Potential use | Required design gate |
|---|---|---|
| Direct Termux command adapter | Run a narrow allowlist without manual copy/paste | Separate review of Android permission, argument validation, workspace containment, and Termux-user authority |
| GitHub/MCP connector catalog | Read issues/PRs, propose changes, and use specific agent hosts | Per-host OAuth/token consent, narrow repository scope, and separate action approvals |
| Cited web research reader | Fetch documentation/articles and return source-backed notes | URL/domain policy, prompt-injection isolation, citations, and no logged-in web actions |
| Android accessibility service | Help complete visible UI workflows | User-enabled service, per-session target, visible stop control, and no secure-field/stealth actions |
| Media import/editor/export | Transform user-selected images/audio/video | Scoped media access, preview, export-to-new-file default, and no automatic upload |
| Notifications and task scheduler | Reminders and opt-in recurring work | WorkManager/Android background limits; exact alarms only if justified and user-authorized |
| Device/battery advisor | Explain battery state and settings; suggest optimizations | Prefer read-only signals; never promise to override Android power management |
| Secure connector/secret manager | Store provider credentials and manage revocation | Android Keystore/platform security APIs; secrets never enter prompts, logs, or Git |
| Local-model runtime | Keep inference on-device if feasible | Device memory/thermal tests, model licensing, storage, and battery-cost review |
| Voice input/output | Optional hands-free interaction | Explicit microphone permission, clear recording indicator, and no always-listening default |
| Update verifier | Check release signatures and version continuity | Verify package identity and signer; never silently install an APK |

## Termux:API capability inventory to evaluate

The official [Termux API command catalog](https://github.com/termux/termux-api-package/tree/master/scripts) lists many more device capabilities than the current MVP needs. These are candidates for research, not a feature commitment. Termux:API's own repository says its API methods are restricted to the main Termux app, so a direct Xynnyx-to-plugin call must not be assumed.

| Capability family | Examples from the catalog | Initial stance |
|---|---|---|
| Status and diagnostics | Battery status, audio/camera info, sensors, Wi-Fi connection info | Consider read-only, on-demand views after permission/data review |
| User-started media and interaction | Camera photo, microphone recording, media player, speech-to-text, text-to-speech, clipboard, sharing, notifications, vibration, torch, volume, brightness | Separate per-capability consent; no background capture or silent clipboard reads |
| User-selected storage | Storage picker and SAF list/read/write/mkdir/remove commands | Restrict to a user-picked tree; preview destructive operations |
| Sensitive personal data | Location, contacts, call log, SMS inbox/list/send, telephony and cell information | Exclude initially; require an explicit feature need, Android permission review, and per-action consent |
| Device/network controls | Wi-Fi enable/scan, NFC, USB, infrared, keystore, fingerprint | Exclude initially; review each command for state change, security implications, and device support |

## Deliberately not an MVP tool

No root shell, arbitrary command runner, background screen scraper, auto-installer, purchasing/messaging agent, or “connect every agent” button. A capability should be added only when its job, permission, source/data flow, and stop/undo path are clear.
