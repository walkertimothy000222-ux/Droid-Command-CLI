# Research sourcebook

This is a curated set of useful evidence for Xynnyx's architecture and release plan, not a log of browsing or coding tasks. Sources are for learning and constraints; Xynnyx will be authored independently rather than copied from these projects.

**Research checked:** 2026-12-16  
**Access note:** GitHub repository READMEs/source were inspected through GitHub. External Android documentation sites could not be reached from this environment, so links in the reading queue are not yet verified here.

## Reviewed sources worth keeping

| Source | Useful finding for Xynnyx | How to use it |
|---|---|---|
| [Termux app](https://github.com/termux/termux-app) | Official Android terminal/Linux environment; its docs describe Android background-process limits and installation-source/signature compatibility among Termux plugins. | Treat Termux as an opt-in execution environment; never promise an always-on daemon. Verify app/plugin signing requirements before integration. |
| [Termux:Tasker](https://github.com/termux/termux-tasker) | Tasker can invoke Termux commands through a permission-protected plugin. Its docs warn that allowing external apps to run arbitrary paths expands authority. | Reference for mobile-trigger patterns and permission boundaries, not a dependency or a direct Xynnyx integration choice. |
| [Termux:Widget](https://github.com/termux/termux-widget) | User-triggered launcher shortcuts can run scripts from constrained Termux directories. | A possible future one-tap command-handoff pattern; keep scripts narrow and user-started. |
| [Termux:API](https://github.com/termux/termux-api) | Exposes Android APIs to Termux commands. The project states its API app is signed to work with the main Termux app and only that app may call its methods. | Do not assume Xynnyx can call Termux:API directly. Battery/sensor features need a separately reviewed interface and Android permission design. |
| [Termux API command catalog](https://github.com/termux/termux-api-package/tree/master/scripts) | Shows the real breadth of device commands: battery, camera, microphone, clipboard, media, storage, notifications, location, contacts, SMS, telephony, sensors, Wi-Fi, NFC, USB, and more. | Use this as a capability inventory, not an instruction to expose all commands. Many touch sensitive data or control device state; classify and gate each separately. |
| [GitHub MCP Server](https://github.com/github/github-mcp-server) and its [policies and governance](https://github.com/github/github-mcp-server/blob/main/docs/policies-and-governance.md) | Multiple compatible AI hosts can access GitHub through MCP, but authentication is configured per host and access remains bounded by GitHub permissions and organization policies. | Model agent interoperability as specific, user-authorized connectors—not a universal “connect all agents” switch. Distinguish sign-in approval from per-action approval. |
| [Obtainium](https://github.com/ImranR98/Obtainium) | Demonstrates direct app updates from source releases and exposes signer/certificate and PGP verification information. | Useful research for a later update channel; do not bundle an updater or trust an APK solely because it is hosted on GitHub. |
| [F-Droid Server tools](https://github.com/f-droid/fdroidserver) | The project supports maintaining F-Droid and custom/alternative repositories; its README links to [server/repository documentation](https://f-droid.org/docs/). | Optional later distribution research. Xynnyx does not need to be published in an app store to build or distribute a signed APK. |
| [AndroidIDE](https://github.com/AndroidIDEOfficial/AndroidIDE) | An on-device Android IDE example; the repository is archived. | Historical inspiration only. Do not base the build pipeline or dependency choices on it. |
| [Termux AI Coding Assistant](https://github.com/husein2014-well/termux-ai-coding-agent) | A community example of scoped workspaces, backups, command allowlists, and human approval. Source also shows why approvals matter: approved shell commands run with Termux-user authority, and some source edits are applied automatically. | Threat-model reference only; inspected, not installed or comprehensively audited. Do not reuse its code or run its installer as part of this project. |

## Official Android reading queue

These are high-priority platform references to verify and study before their related feature is designed. The links are canonical-looking destinations but were not fetched in this environment.

- [Build your app](https://developer.android.com/build) — Gradle, Android Gradle Plugin, SDK, and build variants.
- [Sign your app](https://developer.android.com/studio/publish/app-signing) — APK signing identity and release configuration.
- [Access documents and other files](https://developer.android.com/training/data-storage/shared/documents-files) — user-selected files and Storage Access Framework.
- [Request app permissions](https://developer.android.com/training/permissions/requesting) — runtime permission UX.
- [WorkManager persistent background work](https://developer.android.com/develop/background-work/background-tasks/persistent) — constraints and scheduling.
- [Foreground services](https://developer.android.com/develop/background-work/services/foreground-services) — visible, user-noticeable long-running work.
- [Accessibility services](https://developer.android.com/guide/topics/ui/accessibility/service) — later, high-risk UI automation; not MVP.
- [WebView](https://developer.android.com/develop/ui/views/layout/webapps/webview) — later isolated browser/research surface.
- [Shared media storage](https://developer.android.com/training/data-storage/shared/media) — later media import/export boundaries.
- [F-Droid reproducible builds](https://f-droid.org/docs/Reproducible_Builds/) — independent build verification as an optional release-quality direction.
- [Obtainium documentation](https://wiki.obtainium.imranr.dev/) — direct-source update workflow and verification details; linked from its repository but not yet reviewed.

## Research quality rules

- Record the source, date checked, what it supports, and what it does not prove.
- Prefer platform documentation for API contracts, source repositories for implementation examples, and independent articles for trade-offs—not as sole authority for security-sensitive behavior.
- Verify maintenance status, license, supported Android versions, and permission requirements before adopting any dependency or integration.
- Do not add a link merely to make the sourcebook longer. A source belongs here only if it changes a decision or gives a concrete testable constraint.
