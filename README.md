# xynnyx.ai

An Android-first personal agent that can help plan and carry out developer tasks through Termux, with a human-readable plan and explicit approval gates.

**Stage:** MVP plan is under review. The first oversight pass returned `REVISE`; provider choice and execution/approval details remain open. No device-control or broad-access features are enabled or promised.

## First milestone

- Coding help in a user-selected project workspace, backed by Termux.
- A task manager for plans, dependencies, and progress.
- A separate, read-only oversight reviewer that checks plans for scope, risk, permissions, and missing steps.
- A deterministic policy/rule tree that gates tool actions; the user, not either agent, grants approval.

## Design documents

- [Project plan](docs/PROJECT_PLAN.md)
- [Plan oversight reviewer](docs/OVERSIGHT_REVIEWER.md)
- [Permission and rule tree](docs/POLICY_RULE_TREE.md)

The proposed integration and implementation stack remain open until the MVP plan is reviewed. Accessibility automation, broad file access, media editing, general browser actions, and battery setting changes are explicitly outside the first milestone.

## Safety stance

The agent should be useful without root access or blanket device permissions. Tools receive only the capability and workspace needed for the current action. High-impact actions require a clear preview and one-time user approval. Agent personality changes tone, never permission or policy.
