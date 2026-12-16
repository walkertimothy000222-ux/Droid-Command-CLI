# Contributor and coding-agent instructions

- Read `README.md`, `docs/PROJECT_PLAN.md`, `docs/OVERSIGHT_REVIEWER.md`, and `docs/POLICY_RULE_TREE.md` before proposing implementation work.
- Treat the project plan as a draft until a human approves it. Do not silently expand the MVP, add a new permission, connect a provider, or enable a tool outside the agreed scope.
- Keep the plan oversight reviewer read-only: it may identify issues and recommend changes, but cannot edit files, run commands, approve its own findings, or execute user actions.
- Enforce least privilege and default-deny behavior. Missing or ambiguous policy means the action is not allowed.
- Keep all file operations inside the user-selected workspace. Preview proposed changes and require explicit approval before writes or commands that can mutate state.
- Do not add accessibility, broad storage, browser-control, media-editing, background-start, or battery-setting capabilities to the MVP without a human-approved plan change.
- Never store secrets, API keys, private user data, raw conversation dumps, or hidden chain-of-thought in the repository.
- Document platform assumptions and test permission, cancellation, timeout, and failure paths before adding capabilities.
