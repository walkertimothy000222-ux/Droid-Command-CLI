# Xynnyx.ai MVP project plan

**Status:** Draft; oversight returned `REVISE`, pending human decisions  
**Product shape:** Android-first, Termux-backed personal coding agent  
**Decision gate:** No implementation task should expand beyond this MVP without an approved plan update.

## Product intent

Help a developer move from an idea to a reviewed code change on an Android device. The agent can break work into tasks, work in a project folder selected by the user, and propose coding actions. A separate oversight reviewer checks the plan before execution. A deterministic policy layer and the user control what actually runs.

The goal is not to make a phone an unrestricted autonomous computer. It is to make a small, capable, understandable developer cockpit.

## MVP users and core flow

**Primary user:** A developer who wants to inspect and make bounded changes to a project from Android using Termux.

1. The user selects a project workspace and enters a task.
2. The planner returns a structured plan: steps, files/resources, tools, expected changes, risks, and required approvals.
3. The read-only oversight reviewer checks the plan and returns findings; it cannot change the plan or perform actions.
4. The user reviews and accepts or edits the plan.
5. The policy engine checks each proposed action against the approved scope and current rules.
6. The app applies only user-approved file changes in the selected workspace and presents command handoffs for the user to run in Termux.
7. The app shows a diff, user-provided command results, and remaining tasks; the user approves further changes individually.
8. The task manager records status and dependencies. Only reusable, user-approved preferences may be saved.

The workflow is a reviewed task graph: steps and dependencies are visible before execution. If execution discovers a new step, tool, target, or side effect not in the accepted plan, pause and request a new plan review and approval.

## MVP scope

### Included

- Android app shell and a technical spike for safe workspace access and a user-driven Termux handoff.
- One user-selected project workspace; no access to the whole device by default.
- Read-only project inspection, structured task planning, and change proposals.
- Explicit diff/command previews before file writes or state-changing commands.
- Command handoff only: show the exact prepared command and working directory; the user copies it, switches to Termux, and runs it themselves.
- No command execution from the app in the first prototype. A direct Termux bridge is a later design decision, not an implied permission.
- Task list with status and dependencies. Scheduling is a plan field only until reliable Android execution is proven.
- Read-only plan oversight reviewer with a fixed review format and severity levels.
- Deterministic policy evaluation with default-deny behavior and a minimal audit trail of decisions, not private reasoning.
- User-visible, editable preferences; no silent profiling or automatic long-term memory in the MVP.

### Explicitly out of scope

- Root access, arbitrary shell access, unattended installs, or autonomous production changes.
- Accessibility service, screen scraping, input injection, or broad device-control actions.
- Whole-device file access or silent access to photos, downloads, contacts, or messages.
- General-purpose web browsing or posting/sending messages on the user's behalf.
- Built-in media editing, publishing, or purchases.
- Changing Android battery-optimization settings. The app may explain system settings, but Android retains control.
- Always-on/background agent guarantees. Android may pause or stop background work.
- Automatic connection to every AI provider or agent. Each provider/host requires deliberate setup, authorization, and a narrow permission scope.

## Longer-term capability ideas

These are possible modules, not promises or MVP scope. Each needs its own plan review, permission manifest, tests, and user opt-in.

| Idea | Could grow into | Boundary |
|---|---|---|
| Tool and agent catalog | Discover a suitable app/command/agent only when needed; show its inputs, permissions, data flow, and cost | Never silently install tools, share credentials, or connect every agent |
| Accessibility automation | User-started, visible UI tasks with a clear target app and stop control | No stealth screen scraping, secure-field interaction, or unbounded tapping |
| Folder and document access | User-picked folders and individual files, scoped to a task | No whole-device scan or silent photo/message access |
| Media editor | Previewed edits on user-selected copies, with export and undo | No automatic publishing, upload, or destructive overwrite |
| Web browser | Isolated research and page summaries with source links | No logged-in account actions, purchases, or message sending without a separate approved flow |
| Task manager and scheduler | Reviewable task graph, dependencies, reminders, and opt-in recurring runs | No guarantee that Android will keep background work alive |
| Battery helper | Explain battery use and guide the user to Android settings | Do not claim to override OS power management or change settings silently |
| Preference learner and personality | User-visible preferences that can be inspected, edited, and forgotten; personality affects tone | No hidden profiling; personality never outranks the policy tree |

## Proposed architecture

These are component boundaries, not locked technology choices.

- **Android shell:** workspace selection, task views, plan/diff review, approvals, and permission explanations.
- **Planner:** converts a request into a typed plan; proposes tools but has no direct execution authority.
- **Oversight reviewer:** separate read-only review of the proposed plan (see `OVERSIGHT_REVIEWER.md`).
- **Policy engine:** deterministic rule tree that allows, denies, or requires confirmation for each action (see `POLICY_RULE_TREE.md`).
- **Termux handoff:** prepare a structured command preview for the user to run manually in Termux. Do not launch Termux with an auto-run intent or send commands through a permission bridge in the first prototype. Evaluate direct integration only after the manual workflow is proven.
- **Model adapter:** provider interface with a deterministic stub during the Termux feasibility prototype. The user chose to defer selecting a real provider until the prototype is proven; send no project content to a model during that spike.
- **Capability catalog:** future registry of tool/agent adapters with declared permissions, data flows, side effects, and confirmation needs. Nothing is connected or enabled merely because it appears in the catalog.
- **Task store:** local task status, dependencies, timestamps, and user-approved settings. Keep secrets in platform-appropriate secure storage, not task records or Git.

The planner, reviewer, policy engine, and executor should have separate interfaces and permissions. Prompt instructions are not a security boundary; enforce permissions in code and at the Android/Termux boundary.

## Proposed approval and execution contract

These are concrete defaults for review, not yet user-approved:

- Approval is single-action, single-use, and expires after five minutes.
- Bind the approval to the current user session, workspace grant, policy version, action/tool, canonical target, exact arguments or patch hash, and relevant input version. Any change invalidates it.
- Never interpret model-provided text as a shell script. Represent commands as an executable plus validated argument array; do not allow shell chaining, redirection, glob expansion, or environment overrides.
- Suggested command recipes for manual handoff may initially include `git status --short`, `git diff --check`, `git diff --stat`, `git diff --name-only`, and `node --check <relative .js/.mjs/.cjs file>`. These are suggestions shown to the user, not an execution allowlist.
- The app executes no commands in the first prototype. Direct command execution, package installation, network access, and system changes remain disabled unless a later plan explicitly enables and reviews them.
- File edits are proposals first. On approval, apply only the exact reviewed patch within the selected workspace; create a recoverable backup and verify the resulting diff. If the selected Android storage provider cannot enforce these constraints, keep writes disabled.

The oversight review identified approval binding, command execution boundaries, and the initial model-provider path as blockers to implementation. The user chose manual Termux handoff for the first prototype and a provider interface with model selection deferred; use a stub and make no model calls during the Termux prototype. The Android/Termux path mapping, cancellation, crash recovery, and audit-retention behavior remain technical-spike questions.

## Milestones

1. **Plan review:** agree on MVP, threat boundaries, and oversight contract.
2. **Termux feasibility spike:** prove a user-selected workspace and clear command handoff (show/copy, manual run, user returns output) without a command-execution permission.
3. **Read-only prototype:** choose workspace, list/read files, create tasks, produce a plan, and run the reviewer without executing commands.
4. **Approval-gated edits:** propose a patch, show diff, approve once, apply inside the workspace, and retain a recoverable backup.
5. **Command handoff:** offer only readable, previewed command recipes; the user manually runs them in Termux and decides what output to share back.
6. **Hardening:** test path traversal, symlinks, permission denial, process death, timeouts, stale approvals, and interrupted operations.

Accessibility, browser, media, and other device tools may be considered later as separate opt-in modules with their own plan review and permission model.

## MVP acceptance criteria

- The reviewer can flag an out-of-scope action without receiving execution tools.
- No command is executed or launched by the app in the first prototype.
- A command handoff shows the exact command and working directory; copying is a separate user action.
- No file write runs before the user sees the exact patch and target and approves it; any direct file-write path must stay inside the selected workspace.
- Approval is single-action, time-limited, and cannot be reused for a different target or changed command.
- Approval expires after five minutes and is bound to the exact workspace, action, target, arguments or patch hash, policy version, and user session.
- File access and writes remain inside the selected workspace, including symlink/path traversal cases.
- Model output cannot be interpreted as shell syntax; an unknown command is denied rather than approved as free-form shell.
- The user can cancel work, revoke workspace access, inspect changes, and recover from a failed edit.
- The app never describes a proposed, denied, or failed action as completed.
- Tests cover policy allow/deny/confirm paths and workspace/handoff failure modes before broader tools are added.

## Open decisions for review

- Which Android UI stack should be used?
- What workspace access and command handoff UX can be delivered safely without direct Termux command execution?
- After the Termux prototype, which single provider should the adapter support first, and what project data may be sent?
- After validating the manual handoff, is a direct Termux bridge worth the extra permission and attack surface?
- Should task/action metadata be local-only with a 30-day default retention and user deletion, or use another policy?
- Where should edit backups live, and what recovery promise is realistic on the chosen Termux bridge?
- Which later feature is most valuable: GitHub workflow, browser research, accessibility, or media tools?

## Main risks

- A model can produce a dangerous or misleading plan; the reviewer can miss issues. Keep policy enforcement deterministic and user approval explicit.
- Future direct Termux commands would run with the Termux user's permissions; a path-validation or argument-construction bug could exceed the project workspace.
- Android background execution and battery policies vary. Do not promise reliable unattended scheduling.
- Accessibility and broad file permissions can expose highly sensitive data. They are excluded from MVP and require separate consent and review.
- A provider connection grants access according to that provider and host's permissions. Do not call a generic “connect all agents” feature safe or universal.
