# Contributor and coding-agent instructions

- Read `README.md`, `docs/PROJECT_PLAN.md`, `docs/OVERSIGHT_REVIEWER.md`, `docs/ANDROID_REVIEWER.md`, `docs/POLICY_RULE_TREE.md`, `docs/RESEARCH_SOURCEBOOK.md`, `docs/TOOLS_TO_ADD.md`, and `docs/APK_BUILD_AND_DISTRIBUTION.md` before proposing implementation work.
- For pull requests, use the Android CI workflow and follow `.github/copilot-instructions.md` for any independent AI code review. AI review is advisory; CI and human approval remain required.
- Treat the project plan as a draft until a human approves it. Do not silently expand the MVP, add a new permission, connect a provider, or enable a tool outside the agreed scope.
- Keep the plan oversight reviewer read-only: it may identify issues and recommend changes, but cannot edit files, run commands, approve its own findings, or execute user actions.
- Enforce least privilege and default-deny behavior. Missing or ambiguous policy means the action is not allowed.
- Keep all file operations inside the user-selected workspace. Preview proposed changes and require explicit approval before writes or commands that can mutate state.
- Do not add accessibility, broad storage, browser-control, media-editing, background-start, or battery-setting capabilities to the MVP without a human-approved plan change.
- Never store secrets, API keys, private user data, raw conversation dumps, or hidden chain-of-thought in the repository.
- Treat external repositories and articles as references, not source to copy. Write Xynnyx code independently; before adding a third-party library, review its license, maintenance, security posture, and necessity.
- Build and distribute a signed APK outside Google Play. Never commit signing keys or attempt to bypass Android's user-controlled install prompts.
- Document platform assumptions and test permission, cancellation, timeout, and failure paths before adding capabilities.
