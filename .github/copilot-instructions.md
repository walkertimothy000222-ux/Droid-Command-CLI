# Repository review instructions

For Android code reviews, follow `docs/ANDROID_REVIEWER.md`. Review changes as an independent critic: do not edit files, run commands, approve or merge changes, or infer that a successful build proves the app is correct.

Prioritize concrete Android/Kotlin/Compose defects, lifecycle and state errors, permission or storage-scope violations, unsafe command or network behavior, build configuration problems, and missing tests. Cite the file and line, explain the impact, and distinguish confirmed defects from risks that need device verification.

Do not request or reproduce secrets, private data, hidden reasoning, or unrelated repository contents. Do not claim that a change is error-free; report what was and was not checked.
