# xynnyx.ai

An Android-first personal agent that can help plan and carry out developer tasks through Termux, with a human-readable plan and explicit approval gates.

**Stage:** MVP plan is under review. The first oversight pass returned `REVISE`; provider strategy is to use an interface and defer model selection until the Termux prototype. No model calls or device-control features are enabled in that prototype.

## First milestone

- Coding help in a user-selected project workspace, with commands prepared for the user to run in Termux.
- A task manager for plans, dependencies, and progress.
- A separate, read-only oversight reviewer that checks plans for scope, risk, permissions, and missing steps.
- A deterministic policy/rule tree that gates tool actions; the user, not either agent, grants approval.

## Design documents

- [Project plan](docs/PROJECT_PLAN.md)
- [Plan oversight reviewer](docs/OVERSIGHT_REVIEWER.md)
- [Permission and rule tree](docs/POLICY_RULE_TREE.md)
- [Research sourcebook](docs/RESEARCH_SOURCEBOOK.md)
- [Tools to add](docs/TOOLS_TO_ADD.md)
- [APK build and distribution plan](docs/APK_BUILD_AND_DISTRIBUTION.md)

The first prototype will not execute commands through Termux; it will show/copy a prepared command for the user to run. A direct Termux bridge can be evaluated later. Accessibility automation, broad file access, media editing, general browser actions, and battery setting changes are explicitly outside the first milestone.

The target is a self-authored, signed APK distributed outside Google Play. Research sources are for learning and design constraints, not code to copy into the app.

## Safety stance

The agent should be useful without root access or blanket device permissions. Tools receive only the capability and workspace needed for the current action. High-impact actions require a clear preview and one-time user approval. Agent personality changes tone, never permission or policy.
