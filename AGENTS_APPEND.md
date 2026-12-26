## Fork-specific project instructions

Before proposing or making changes for the Hybrid Local LLM project,
read `PROJECT_NOTES.md`. It records the agreed goals, verified
repository facts, decisions, open audit questions, performance
constraints, implementation sequence, and work log.

-   Treat `PROJECT_NOTES.md` as the project-specific source of truth;
    update it when a decision, verified fact, implementation status, or
    test result changes.
-   Before every code edit, identify the reason, exact files, expected
    observable result, risks, and verification plan.
-   Do not infer that a setting is exposed because a Kotlin/native field
    exists. Verify the actual UI and the full UI-to-native path.
-   Preserve existing inference optimizations and built-in tools unless
    a documented, evidence-based decision says otherwise.
-   Record every functional change using the change-entry template in
    `PROJECT_NOTES.md`.
-   This repository is the user's fork. Upstream author identity,
    remotes, and environment details in inherited instructions are
    historical context; do not assume they describe the user's
    development environment.