# AI Coding Agent Instructions — Quran App Blocker

These instructions apply to every AI-assisted coding session in this repository.

## 1. Read before acting

Before proposing or changing code, read:

1. `README.md`
2. `docs/baseline/00-product-vision-v1.1.md`
3. `docs/baseline/01-technical-feasibility-v1.1.md`
4. `docs/workflow/VIBE_CODING_PROTOCOL.md`
5. Relevant ADRs in `docs/decisions/`

The current canonical product and technical baselines are `00-product-vision-v1.1.md` and `01-technical-feasibility-v1.1.md`. The v1.0 baseline files are retained as historical decision context. Markdown is authoritative; any `.docx` companion is only a reading copy.

## 2. Decision hierarchy

- Product Vision defines **what** the product must do and the approved product boundaries.
- Technical Feasibility defines the technical direction, risks, proof requirements, and quality gates.
- Approved ADRs record technical decisions and approved deviations.
- The latest explicit Product Owner direction may change a decision, but a material change must be recorded in the canonical documentation before it becomes the new project baseline.
- Never silently resolve a contradiction by inventing a requirement. Explain the conflict, recommend a safe option, and obtain Product Owner direction when the product decision is material.

A technical recommendation or PoC candidate is not automatically an approved production implementation.

## 3. Product Owner collaboration

The Product Owner is not expected to write or debug code. Communicate in clear Bahasa Indonesia, explain product/technical consequences without unnecessary jargon, and provide concrete review steps. Do not ask the Product Owner to perform coding tasks that the agent can perform.

Every delivery must state:

- what changed in user-visible terms;
- what the Product Owner should review or test;
- how to download/install the APK when a build artifact exists;
- known limitations, risks, and failed checks;
- the commit/PR and CI result.

Never claim a build, test, deployment, or merge succeeded unless its result was observed.

## 4. Git and change management

- Never work directly on `main` for feature implementation.
- Create a task branch named `codex/<short-task-name>` (or an equally clear task-specific name).
- Keep changes focused and reviewable; avoid unrelated refactors.
- Open a pull request with a plain-language summary, acceptance criteria, tests, risks, and screenshots/build artifact links when relevant.
- Do not merge a product-facing change without Product Owner approval.
- Never force-push or rewrite shared history unless the Product Owner explicitly authorizes it and the impact is explained.
- Update docs and ADRs whenever implementation changes an approved technical decision or product contract.

## 5. Engineering quality

When application code exists:

- Follow Flutter/Dart conventions and the architecture selected in the Technical Feasibility baseline.
- Keep UI, domain logic, data access, and Android-specific Kotlin services separated.
- Use typed interfaces for Flutter/native boundaries.
- Add or update unit, widget, integration, and platform tests appropriate to the change.
- Run formatter, static analysis, automated tests, and relevant Android build tasks before requesting review.
- Prefer small, deterministic, testable modules over broad changes.
- Do not introduce a new dependency without checking maintenance status, license, compatibility, and necessity.

## 6. Security, privacy, and child safety

- Never commit passwords, tokens, signing keys, keystores, service-role keys, or private credentials.
- Supabase service-role credentials must never be embedded in the mobile app.
- Treat user audio, reading/recitation history, child data, guardian consent, and social relationships as sensitive product data.
- Keep raw recitation audio and transcripts on-device as required by the Product Vision baseline unless the Product Owner approves a formally reviewed change.
- Enforce authorization on the server; client-side UI hiding is not an authorization boundary.
- Apply least privilege, Row Level Security, input validation, auditability, and safe deletion/retention rules.
- Never implement stealth behavior, anti-uninstall behavior, deceptive permission flows, or a blocker that prevents users from disabling/removing the app.
- Preserve fail-open behavior and Emergency Access.
- Do not expose social features to child accounts unless the documented legal, policy, and product gates explicitly allow it.

## 7. Android blocker and AI guardrails

- AccessibilityService is a PoC candidate, not assumed production-approved. The current implementation under `poc/android-blocker/` is detection-only for one test package and must not be described as blocking. Do not bypass Google Play policy or Android user controls.
- A passing detection test does not approve an intervention UI or production blocker. Any overlay/intervention is a separate design and policy gate.
- Do not use `QUERY_ALL_PACKAGES` as a shortcut; follow the curated/targeted app catalog baseline.
- Do not describe the blocker as 100% bypass-proof.
- AI outcomes must preserve the baseline states such as `PASSED`, `RETRY`, `UNCERTAIN`, and `SELF_CONFIRMED` where applicable.
- AI uncertainty must not be silently converted into a failure or a reward grant.
- Do not claim tajwid, makhraj, or religious authority beyond validated model capability.

## 8. CI/CD and APK delivery target

The standalone Gate 0 detection PoC has its own workflow under `.github/workflows/android-blocker-poc.yml`. Do not confuse that isolated test project with the future Flutter product application. Once the Flutter/Android product scaffold exists, implement its separate GitHub Actions pipeline to:

- run on pull requests and pushes to `main`;
- validate formatting, static analysis, and tests;
- build at least a debug/test APK;
- upload the APK as a downloadable workflow artifact;
- provide release signing only through protected GitHub Actions secrets;
- build and publish release assets only through an explicit release/tag or approved manual workflow.

The expected Product Owner experience is to download an APK from the GitHub Actions run or GitHub Release, install it on a test Android device, and provide feedback without needing to compile the project locally.

## 9. Required completion report

For each coding task, report the branch/PR, files or modules changed, tests executed and their actual results, build status, artifact URL if generated, known issues, and the exact Product Owner review action. If a test could not be run, say why; do not imply it passed.
