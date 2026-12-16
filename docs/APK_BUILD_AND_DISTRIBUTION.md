# APK build and direct distribution

## Goal

Build Xynnyx from its own source as a signed Android APK. Google Play is not required for compilation, testing, or direct distribution. The release plan must preserve user control over installation and updates.

## Build path

1. Choose and pin the JDK, Gradle Wrapper, Android Gradle Plugin, compile/target SDK, and Build Tools after reviewing the Android documentation sourcebook.
2. Build a minimal debug APK before agent features. Test installation on an emulator and a physical device; do not treat a successful compile as proof that Android permissions or Termux behavior work.
3. Add unit tests for the rule tree and approval contract, then Android UI/instrumentation tests for workspace selection, cancellation, and patch review.
4. Keep debug and release signing separate. Never commit keystores, passwords, API keys, or signing configuration containing secrets.
5. Build a release APK with Gradle, verify its signature/certificate and checksum, install it cleanly, then test upgrading an earlier build signed with the same release identity.
6. Publish only after the reviewer and a human approve the release plan. Include the source commit, version, SHA-256 checksum, signing-certificate fingerprint, supported Android range, permissions, and known limitations.

The first reliable build should come from a controlled workstation or CI runner. Building the app itself inside Termux is a separate feasibility question; an on-device IDE example in the research sourcebook is archived, so it is not a foundation.

## Direct distribution options

- **Initial alpha:** private GitHub Releases or another authenticated HTTPS location, followed by user-initiated download and Android's own installation confirmation.
- **Later public distribution:** evaluate a signed release page, an independently operated F-Droid-compatible repository, or another user-chosen source. Do not assume one is selected.
- **Updates:** preserve the package name and signing identity; verify the signature before presenting an update. Start with manual updates. Do not build an auto-updater until its trust, rollback, and key-rotation design has been reviewed.

## Security and research gates

- Release signing keys are high-value assets. Store them outside Git in controlled secret storage and maintain a secure backup/recovery plan.
- Record a checksum and certificate fingerprint for each release. Hosting alone does not prove an APK is authentic.
- Android controls installation from outside Play Store. Never try to bypass the user's system confirmation or silently install/update the package.
- Verify current Android-version behavior for install-source permission prompts, package/signature continuity, SDK targets, and direct updates before publishing. See the unverified official-doc reading queue in `RESEARCH_SOURCEBOOK.md`.
- Decide whether a release is private, public, or internal before publishing; the repository's current privacy setting does not itself define the final distribution channel.
