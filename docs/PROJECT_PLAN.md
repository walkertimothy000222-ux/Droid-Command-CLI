# Xynnyx.ai MVP project plan

**Status:** Draft; the prior oversight review returned `REVISE`; this updated plan awaits a fresh review and human approval
**Product shape:** Android-first personal coding agent with a dashboard-led workflow and optional Termux/CLI tools
**Decision gate:** No implementation task should expand beyond this MVP without an approved plan update.

**Artifact goal:** Build a self-authored Android APK and distribute it directly, without Google Play. This is a build-and-release requirement, not a Play Store submission plan.

## Product intent

Help a developer move from an idea to a reviewed code change on an Android device. The app opens to a personalized overview of user-selected projects, active work, reminders, pending approvals, and available tools. The terminal is one optional tool—not the app's home screen or core interaction model. A prominent new-task flow turns a goal into a reviewable task plan, then proposes bounded changes in a project folder selected by the user. A separate oversight reviewer checks the plan; a deterministic policy layer and the user control every change.

The goal is not to make a phone an unrestricted autonomous computer. It is to make a free-by-default, understandable Android developer cockpit whose core planning and project workflow does not require a paid provider or a terminal session. No paid API or subscription is required for the MVP; any optional external service must be disabled until selected, with data sharing and possible cost disclosed first.

## Dashboard and navigation

The dashboard is the primary entry point. Its personalized overview is based only on projects, tasks, reminders, and preferences the user has selected or entered; it does not scan the device or silently profile the user.

- **Overview:** current focus, active projects, in-app due-date reminders, and recent task status.
- **Needs your attention:** plans awaiting review, proposed edits awaiting approval, and blocked or failed work.
- **Projects and tasks:** user-selected workspaces and their task graphs.
- **Tools:** launch or inspect available tools, including the optional Termux command handoff. Tools are not automatically connected or granted permissions.
- **New task:** always easy to reach; starts the planning and review flow.

The first release may display due dates and reminders in the app. Scheduled notifications and unattended background work are separate capabilities and remain out of scope until separately reviewed.

## MVP users and core flow

**Primary user:** A developer who wants to inspect and make bounded changes to a project from Android using Termux.

1. The user opens the dashboard, chooses a project/workspace, and starts a task.
2. The planner drafts a task graph with completion criteria, ordered steps and dependencies, likely files/tools, data flows, risks, and approvals needed. It has no execution authority.
3. The read-only oversight reviewer checks the draft and returns findings; it cannot edit the plan, create approvals, or perform actions. A `REVISE` verdict with blockers sends the draft back for changes; it cannot proceed to execution.
4. Once blockers are resolved and the reviewer marks the plan `READY_FOR_HUMAN_REVIEW`, the user reviews it, changes it if needed, and explicitly accepts a specific plan version. That verdict is not approval; only the user can accept the plan.
5. The policy engine checks each action against that accepted plan, the selected workspace, current permissions, and default-deny rules.
6. For a code change, the app proposes a patch without writing it, then shows the exact diff, target, expected effects, and recovery information. The user explicitly approves or rejects that exact patch.
7. After approval, the app applies only the approved patch in scope, verifies the resulting files/diff, and reports success or failure. If scope, target, or patch changes, stop and return to review and approval.
8. For command-line work, the app shows the exact command and working directory as a separate user-initiated handoff; the user copies/runs it in Termux and returns results. Xynnyx does not execute it in the first prototype.
9. The dashboard and task manager show status, dependencies, due dates, and next actions. Only reusable, user-approved preferences may be saved.

The workflow is a reviewed task graph: steps and dependencies are visible before execution. If execution discovers a new step, tool, target, or side effect not in the accepted plan, pause and request a new plan review and approval.

## MVP scope

### Included

- Android app shell and a technical spike for safe workspace access and a user-driven Termux handoff.
- Dashboard-led home screen with project/task overview, in-app due-date reminders, attention items, and a tools area.
- One user-selected project workspace; no access to the whole device by default.
- Read-only project inspection, structured task planning with dependencies and completion criteria, and change proposals.
- Explicit diff/command previews before file writes or state-changing commands.
- Per-change approval with the exact patch, target, expected effects, and recoverability shown before any write.
- Command handoff only: show the exact prepared command and working directory; the user copies it, switches to Termux, and runs it themselves.
- No command execution from the app in the first prototype. A direct Termux bridge is a later design decision, not an implied permission.
- Task list with status and dependencies. Scheduling is a plan field only until reliable Android execution is proven.
- Dashboard reminders are informational/in-app in the MVP; scheduled notifications and recurring background work are not included.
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

These are component boundaries; the native Android stack is selected for the initial build.

- **Android shell and dashboard:** personalized project/task overview, attention queue, new-task entry point, tool navigation, plan/diff review, approvals, and permission explanations. Terminal is a tool surface, not the default shell.
- **Planner:** converts a request into a typed plan; proposes tools but has no direct execution authority.
- **Oversight reviewer:** separate read-only review of the proposed plan (see `OVERSIGHT_REVIEWER.md`).
- **Policy engine:** deterministic rule tree that allows, denies, or requires confirmation for each action (see `POLICY_RULE_TREE.md`).
- **Termux handoff:** prepare a structured command preview for the user to run manually in Termux. Do not launch Termux with an auto-run intent or send commands through a permission bridge in the first prototype. Evaluate direct integration only after the manual workflow is proven.
- **Model adapter:** provider interface with a deterministic stub during the Termux feasibility prototype. The user chose to defer selecting a real provider until the prototype is proven; send no project content to a model during that spike.
- **Capability catalog:** future registry of tool/agent adapters with declared permissions, data flows, side effects, and confirmation needs. Nothing is connected or enabled merely because it appears in the catalog.
- **Task store:** local task status, dependencies, timestamps, and user-approved settings. Keep secrets in platform-appropriate secure storage, not task records or Git.

The planner, reviewer, policy engine, and executor should have separate interfaces and permissions. Prompt instructions are not a security boundary; enforce permissions in code and at the Android/Termux boundary.

## Research and source-use approach

- Learn from official Android/Termux documentation, maintained open-source projects, and technical articles; record only findings that affect architecture, permissions, reliability, or release safety in `RESEARCH_SOURCEBOOK.md`.
- Do not copy code or assets from reference projects. Implement Xynnyx independently. Any future dependency requires a separate license, maintenance, security, and necessity review.
- Label sources as reviewed or queued. Do not treat an unreviewed link or an agent summary as verified fact.
- Begin with a minimal Android shell that builds and installs as an APK before layering in the agent. Pin the JDK, Gradle wrapper, Android Gradle Plugin, SDK, and Build Tools after the documentation review.
- **Selected Android stack:** native Kotlin with Jetpack Compose and Gradle. The user approved this stack to keep Android permission/UI behavior explicit without a cross-platform layer.
- For direct distribution, keep release signing material out of Git, verify the artifact signature and checksum, and preserve the same signing identity for updates. The exact Android-version sideload and update instructions need source verification before release.

## Proposed approval and execution contract

These are concrete defaults for review, not yet user-approved:

- Approval is single-action, single-use, and expires after five minutes.
- Bind the approval to the current user session, workspace grant, policy version, action/tool, canonical target, exact arguments or patch hash, and relevant input version. Any change invalidates it.
- Never interpret model-provided text as a shell script. Represent commands as an executable plus validated argument array; do not allow shell chaining, redirection, glob expansion, or environment overrides.
- Suggested command recipes for manual handoff may initially include `git status --short`, `git diff --check`, `git diff --stat`, `git diff --name-only`, and `node --check <relative .js/.mjs/.cjs file>`. These are suggestions shown to the user, not an execution allowlist.
- The app executes no commands in the first prototype. Direct command execution, package installation, network access, and system changes remain disabled unless a later plan explicitly enables and reviews them.
- File edits are proposals first. On approval, apply only the exact reviewed patch within the selected workspace; create a recoverable backup and verify the resulting diff. If the selected Android storage provider cannot enforce these constraints, keep writes disabled.

The oversight review identified approval binding, command execution boundaries, and the initial model-provider path as blockers to implementation. The user chose manual Termux handoff for the first prototype, a provider interface with model selection deferred, Kotlin with Jetpack Compose for Android, and Android's system folder picker with a persistent read-only grant. The initial workspace spike requests read access only, lists immediate item names on demand, and does not read file contents or write. Provider behavior still needs device verification. Backup/recovery, interrupted writes, and audit-retention behavior remain open; make no model calls during the Termux prototype.

## Approval-gated edit lifecycle

1. **Draft:** The planner proposes a patch against files in the selected workspace. No file is changed.
2. **Review:** The oversight reviewer checks the task plan, while deterministic policy checks scope and permissions. If the verdict is `REVISE` with blockers, return to drafting; a `READY_FOR_HUMAN_REVIEW` verdict still requires explicit user acceptance. The reviewer can only report findings.
3. **Preview:** Show the complete diff, workspace-relative targets, expected side effects, and what recovery is available. If a safe backup/restore path cannot be established for the chosen storage provider, disable writes.
4. **Approve:** Require a fresh, explicit, single-use approval for that exact patch and target. Bind it to the user session, workspace grant, policy version, action, patch hash, and relevant input version; expire it after five minutes. Any change invalidates approval.
5. **Apply and verify:** Apply only the approved patch, read back the affected files, and verify the resulting diff. Do not apply a different or partial patch as a success-shaped fallback.
6. **Report or recover:** Show the actual result. On failure or interruption, preserve the original where possible, report partial state plainly, and offer the documented recovery path. Never claim completion if verification failed.

Approval authorizes only the displayed file patch; it does not authorize a shell command, package install, network request, or another edit. Such work needs its own plan membership, policy decision, and user action. The backup location and recovery guarantee must be decided through the workspace technical spike before writes are enabled.

## Android build and code-review gate

- Every pull request and push to `main` runs Android lint, compiles the Compose instrumentation-test sources, and builds a debug APK in GitHub Actions; the APK is retained as a short-lived artifact. The hosted workflow does not run instrumentation tests because the available Linux runner cannot boot the Android emulator reliably. Run `connectedDebugAndroidTest` on a connected emulator or device before treating UI behavior as verified. The workflow uses read-only repository permissions and no model API key.
- A separate Android-focused reviewer follows `docs/ANDROID_REVIEWER.md` and `.github/copilot-instructions.md`. Copilot review may be requested on a pull request if available to the account; it is advisory and may have plan limits.
- Require green CI and human approval before merging. Review findings must cite concrete file/line evidence, and unresolved behavior must be marked for emulator/device testing. No reviewer can guarantee that code has zero defects.

## Milestones

1. **Documentation and plan review:** verify platform constraints, dashboard scope, task-planning flow, approval contract, code-review gate, and out-of-scope capabilities.
2. **Minimal APK foundation:** use native Kotlin, Jetpack Compose, and Gradle; pin the toolchain after documentation review; build on a workstation or CI runner and install a self-authored debug APK manually on an emulator and target device. An on-device Termux build is a separate experiment, not a prerequisite.
3. **Workspace and handoff feasibility (in progress):** implement and device-test user-selected read-only SAF access, cancellation, permission revocation, and reads scoped to the selected folder; test path/symlink boundaries and the dashboard's user-driven Termux handoff (show/copy, manual run, user returns output) without command-execution permission.
4. **Dashboard and read-only planning:** implement the dashboard, project selection, task list, structured plans, and read-only oversight review; no file writes or command execution.
5. **Approval-gated edits:** prove the full draft-review-preview-approve-apply-verify-recover lifecycle. Keep writes disabled until workspace scoping and backup/recovery are reliable.
6. **Release rehearsal:** produce a signed release APK, verify signature/checksum, test clean install and same-signer upgrade, and rehearse direct distribution without Play Store.
7. **Hardening:** test path traversal, symlinks, permission denial, process death, timeouts, stale approvals, and interrupted edits.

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

- Does the selected SAF provider reliably enforce the read-only, selected-folder scope across supported Android versions?
- Where should edit backups live, and what recovery promise is realistic on the chosen storage provider?
- What should happen to partial edits if Android kills the app during an apply operation?
- What audit-metadata retention period is appropriate, and how should users inspect/delete it?
- How should the dashboard rank projects, reminders, pending approvals, and tools without silently profiling the user?
- After the Termux prototype, which single provider should the adapter support first, and what project data may be sent?
- After validating the manual handoff, is a direct Termux bridge worth the extra permission and attack surface?
- Which later feature is most valuable: GitHub workflow, browser research, accessibility, or media tools?

## Main risks

- A model can produce a dangerous or misleading plan; the reviewer can miss issues. Keep policy enforcement deterministic and user approval explicit.
- Future direct Termux commands would run with the Termux user's permissions; a path-validation or argument-construction bug could exceed the project workspace.
- Android background execution and battery policies vary. Do not promise reliable unattended scheduling.
- Accessibility and broad file permissions can expose highly sensitive data. They are excluded from MVP and require separate consent and review.
- A provider connection grants access according to that provider and host's permissions. Do not call a generic “connect all agents” feature safe or universal.
