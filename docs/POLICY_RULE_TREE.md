# Permission and policy rule tree

## Governing rule

Default deny. A tool is usable only when the user has granted the required capability, the target is inside its scope, and the action matches a rule. The planner and reviewer cannot grant capabilities. Personality changes voice, never authority.

## Evaluation order

For every proposed tool call in the reviewed task graph:

1. **Plan membership:** Is this exact step in the user-accepted plan? If not, pause and request a revised plan.
2. **MVP capability:** Is this tool/action enabled in the current release? If not, deny.
3. **User grant:** Has the user granted the required capability through the app/Android permission flow? If not, deny and explain how to enable it, if applicable.
4. **Target scope:** Is the file, command, repository, or device target within the user's selected scope? If not, deny.
5. **Action class:** Classify as read, local write, command execution, network access, external communication, or device control.
6. **Risk rule:** Apply the narrowest matching rule. Deny takes precedence over confirmation; confirmation takes precedence over an allow rule.
7. **Approval:** If required, show the exact action, target, expected side effects, and rollback option. Bind approval to the exact action and expire it after five minutes.
8. **Execution and result:** Execute only the approved action. Return an explicit success, failure, or denial and minimal audit metadata.

If two rules conflict, choose the more restrictive result. If no rule matches, deny.

## Initial MVP rules

| Action | Default |
|---|---|
| Read/list files in the selected workspace | Allow only after workspace selection and only within that workspace |
| Read files outside the selected workspace | Deny |
| Propose a code change | Allow; do not write yet |
| Apply a proposed patch | Require a fresh preview and one-time user approval bound to the exact patch hash and target |
| Prepare a command recipe for Termux | Show exact command and working directory; user must explicitly copy it and run it manually |
| Launch Termux or execute a command through an Android intent/permission bridge | Deny in first prototype |
| Run a command inside Xynnyx | Deny in first prototype |
| Install packages, change system settings, use root, or access credentials | Deny in MVP |
| Network access or external service calls | Deny unless a separately approved integration and scope exist |
| Accessibility, screen capture, input injection, media, contacts, or messages | Disabled in MVP |

The initial SAF workspace spike requests and retains read access only. It lists at most 100 immediate child names on explicit user action; it does not read file contents, recurse into subfolders, or write. No broad storage permission is declared.

The first prototype does not execute commands, so it has no command execution allowlist. For a displayed command recipe, validate that paths and working directory refer to the selected workspace, show the full text, and require a deliberate copy action. Do not auto-launch Termux, inject input, or copy to the clipboard in the background. Never present a displayed recipe as executed. Any future bridge must use a pinned executable and validated argument array—not model text sent to a shell parser—and receive a separate plan review.

## Approval requirements

- Approval is bound to the current user session, workspace grant, policy version, action/tool, canonical target, exact arguments or patch hash, and relevant input version.
- Approval expires after five minutes, is single-use, and is invalidated by any plan/action change or app process restart.
- The user sees the exact action and expected side effects before approval. A patch approval applies only to that reviewed patch and target.
- Do not allow blanket “approve everything” tokens, persistent shell permission, or approval by the planner/reviewer.
- Destructive or external actions need an undo/rollback explanation where possible.
- The user can cancel, revoke a grant, or reject an action without losing the rest of the task.

## Audit and memory

Record action type, workspace-relative target, policy result, approval time, and final status as needed for debugging and user trust. Do not persist hidden chain-of-thought, full private prompts, credentials, or unrelated screen/file contents. Save preferences only when visible, editable, and explicitly approved by the user. Retention period remains a human decision.
