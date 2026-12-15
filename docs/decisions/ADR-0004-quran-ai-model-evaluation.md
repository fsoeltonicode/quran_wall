# ADR-0004: Tilawa v3 Lite is the primary AI PoC candidate; production remains unselected

**Date:** 15 December 2026  
**Status:** Accepted for PoC priority by Product Owner; production model not selected  
**Decision authority:** Product Owner approval recorded in this repository update

## Context

Product Vision v1.0 originally listed Tilawa v2 Lite as the first PoC candidate and quran-asr-small as its comparator. The Product Owner has now explicitly approved replacing the initial AI PoC priority with the newer Tilawa v3 Lite. Product Vision v1.1 records this change while preserving all other product decisions from v1.0.

Published model metrics remain developer/model-card claims. The candidates do not perform identical tasks, use identical data, or report directly comparable metrics. Approval of Tilawa v3 Lite as the primary PoC candidate is not a production model approval, a certification of recitation accuracy, or a decision that AI outputs establish reward eligibility by themselves.

## Decision

1. **Tilawa v3 Lite is the primary AI PoC candidate** for on-device recitation tracking and basic memorization mismatch, within the model's documented scope.
2. **Golden Quran Tasmee Engine is the Android-native comparator** for a separate bake-off, including C11/JNI integration, ABI, runtime, maintenance, and CC BY-SA obligations.
3. **Abdou quran-asr-small is an ASR/transcription baseline only.** It is not a Tajweed grader, full recitation scorer, or reward verifier.
4. **Tilawa v2 Lite is superseded as the active PoC priority.** Its original role is preserved in Product Vision v1.0 as historical decision context; it is not an active implementation instruction.
5. No model is selected for production by this ADR. Product Owner approval selects PoC order only; production requires benchmark reproduction, domain review, device validation, and complete license clearance.

Do not compare WER/PER values across unrelated corpora as if they were one ranking.

## Evaluation protocol

- Use a blind speaker-disjoint holdout with a documented train/validation/test split and contamination check.
- Evaluate adult and child voices separately; no child model use until suitable child data, consent, privacy, and false-positive review are available.
- Stratify Hafs, supported qira'at, studio/phone, near/far microphone, quiet/noise, tempo, accent, pauses, breathing, and reciter skill.
- Measure WER/CER/PER as appropriate to the model's task, mistake-level precision/recall, false accusations on clean recitation, missed errors, uncertain rate, calibration, latency, cold start, RAM, CPU, battery, thermal, crash, and download/storage.
- Keep task metrics separate; do not reduce different tasks to a single cross-model score.
- Keep AI feedback advisory; do not convert UNCERTAIN to failure or automatic religious judgement.
- Maintain SELF_CONFIRMED separately from AI_VERIFIED.
- Create a model/software bill of materials for code, weights, tokenizer, reference text, datasets, runtime, SDK, dependencies, notices, and every license.
- Exclude non-commercial/restricted models from the paid app unless written commercial permission is obtained.

## Candidate notes (developer-reported)

| Candidate | Evaluation role | Reported characteristics | License and limitations |
|---|---|---|---|
| Tilawa v3 Lite | Primary PoC candidate for recitation tracking/memorization mismatch | ~24.87 MB Lite; model card reports 98.3% precision / 82.9% recall over 388 held-out learner clips, phone PER 16.06%, qdat PER 2.68% | SDK code MIT; weights CC BY 4.0. Hafs; child voices not evaluated; hadr outside reported scope. Verify package, hashes, runtime, and Android device performance. |
| Golden Quran Tasmee Engine | Android-native comparator | ~24.6 MB weights; repo reports 0.92% studio PER, 1.04% noisy three-ayah PER, 3.31% ordinary user recordings; 78.3% planted mistakes caught; 2.0% correct recitations had any marked word | Code Unlicense; weights CC BY-SA 4.0. Model license permits use in free/paid apps with attribution and training-data credits; changed/retrained weights stay CC BY-SA 4.0. Tanzil-derived token/span data has separate CC BY 3.0 terms. Hafs only; child voices harder; detailed Tajweed coverage incomplete. |
| Abdou quran-asr-small | ASR/transcription baseline only | 33M parameters, ~36 MB int8 ONNX; model card reports overall WER/CER 4.49/2.17 and phone WER/CER 10.45/2.84 | Model card lists MIT; training data has separate terms. ASR is not a Tajweed grader. |

All metrics are self-reported and have not been independently reproduced by Quran Wall.

## Validation / acceptance criteria

- Reproducible blind speaker-disjoint benchmark with licensed evaluation data and human-reviewed labels.
- Independent qualified reviewers approve error taxonomy and sample labels.
- Report benchmark protocol and confidence intervals; do not publish model metrics as Quran Wall performance before reproduction.
- Verify commercial distribution rights for every component, including weights, datasets, tokenizers, notices and derived assets.
- Profile the actual Android package on physical target devices, including low-end devices and supported ABIs.
- Keep uncertainty and unsupported recitation conditions visible to users.
- Do not use AI output as sole proof of recitation activity or automatic final reward authorization.

## References

- [Tilawa v3 model card](https://github.com/yazinsai/tilawa/blob/main/docs/model-card.md)
- [Tilawa repository and notices](https://github.com/yazinsai/tilawa)
- [Tilawa v3 model release](https://github.com/yazinsai/tilawa/releases/tag/models-v3)
- [Golden Quran Tasmee Engine](https://github.com/Golden-Quran/tasmee-engine)
- [Golden Quran model license](https://github.com/Golden-Quran/tasmee-engine/blob/main/MODEL_LICENSE.md)
- [Abdou quran-asr-small](https://huggingface.co/Abdou/quran-asr-small)
