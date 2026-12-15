# Vibe Coding Protocol — Quran App Blocker

**Owner:** Product Owner Quran App Blocker  
**Engineering execution:** AI coding agent  
**Repository:** `fsoeltonicode/quran_wall`

## 1. Roles

### Product Owner

The Product Owner defines the intended user experience, priorities, business decisions, and acceptance of the result. The Product Owner reviews the running app/APK, provides direction, and decides whether the result meets the intended product behavior. No coding knowledge is required.

### AI coding agent

The agent translates the Product Owner's direction into requirements, architecture, code, tests, documentation, CI/CD, and downloadable builds. The agent is responsible for explaining trade-offs and reporting failures honestly.

## 2. One delivery loop

1. **Understand:** restate the requested outcome in plain Bahasa Indonesia and identify the affected baseline sections.
2. **Define acceptance:** write concise acceptance criteria and identify safety/privacy/policy implications.
3. **Plan:** select the smallest safe implementation and list tests.
4. **Branch:** create a focused branch from `main`.
5. **Build:** implement code and update docs/ADRs when required.
6. **Verify:** run formatting, static analysis, tests, and the relevant Android build.
7. **Package:** upload a downloadable APK artifact when a build is available.
8. **Review:** provide the Product Owner with a short change summary, APK link, install/test steps, known limitations, and CI results.
9. **Approve and merge:** merge only after Product Owner approval, unless the Product Owner has explicitly established another release rule.

## 3. How the Product Owner reviews

The agent should provide a checklist written around user-visible behavior, for example:

- Install this APK on an Android test phone.
- Open the named screen and perform the listed action.
- Confirm what should happen and what should not happen.
- Send a screenshot, screen recording, or a plain-language description of anything unexpected.

Do not ask the Product Owner to inspect source code, edit configuration files, run terminal commands, or resolve compiler errors.

## 4. Branches and pull requests

- `main` is the reviewed, stable branch.
- Feature/fix work uses `codex/<short-task-name>` branches.
- Each pull request should describe purpose, user impact, acceptance criteria, test results, risks, and APK artifact where applicable.
- A pull request should be small enough to review by behavior, not by reading every source line.
- The Product Owner may request changes, accept the result, or reprioritize the work.

## 5. CI/CD target

The intended pipeline is:

| Trigger | Automated work | Output |
|---|---|---|
| Pull request | Format check, static analysis, unit/widget tests, Android debug build | CI pass/fail and test APK artifact when safe to publish |
| Push to `main` | Repeat required checks and build validation | Mainline build artifact |
| Manual test build | Build the selected branch/commit for hands-on testing | Downloadable test APK |
| Approved release tag | Release checks, signing, release build | Signed APK/AAB and GitHub Release assets |

The pipeline must be implemented and tested after the Flutter project scaffold exists. No nonfunctional placeholder workflow should be added before there is a real Android Gradle project to build.

## 6. APK signing and secrets

- Debug/test APKs can be published as CI artifacts for internal device testing.
- Release signing must use a protected Android keystore and GitHub Actions secrets/environment protection.
- Keystore files, key passwords, service-role credentials, and private tokens must never be committed.
- A production release should be created only after explicit approval and release-readiness gates.

## 7. What every delivery must contain

Every delivery to the Product Owner must include:

1. What changed, in plain language.
2. What to install or open.
3. Exact steps to test and expected results.
4. Download link to the APK, when one exists.
5. CI/test/build outcomes.
6. Known issues or limitations.
7. The PR/commit reference and whether Product Owner approval is needed.

## 8. Baseline change control

The Product Vision and Technical Feasibility Markdown files remain the canonical baseline. A change affecting approved scope, pricing, age/guardian rules, reward mechanics, privacy, social behavior, platform strategy, or launch countries must be recorded in the appropriate baseline revision and/or ADR. Implementation must not silently turn a technical suggestion into a product decision.
