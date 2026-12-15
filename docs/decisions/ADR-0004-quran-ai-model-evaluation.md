# ADR-0004: Quran AI model selection is a comparative PoC, not a production choice

**Date:** 15 December 2026  
**Status:** Proposed evaluation baseline; Product Vision v1.0 AI candidate priority retained pending Product Owner approval; production model not selected

## Context

Product Vision v1.0 menetapkan Tilawa v2 Lite sebagai kandidat PoC awal dan quran-asr-small sebagai pembanding. Revalidasi teknis v1.1 menambahkan Tilawa v3 Lite dan Golden Quran Tasmee Engine ke pool evaluasi. Penambahan ini tidak otomatis mengganti prioritas baseline produk; Product Owner harus menyetujui perubahan prioritas sebelum implementasi mengikuti kandidat pengganti. Published metrics are developer/model-card claims, and the candidates do not perform identical tasks.

## Decision

Run a controlled bake-off/screening with four candidates:
- Tilawa v2 Lite: retain as the original Product Vision v1.0 baseline candidate; first verify current availability, maintenance, license, and Android compatibility.
- Tilawa v3 Lite: evaluate as an alternative/successor for recitation tracking/memorization mismatch; do not presume it replaces v2 before Product Owner approval.
- Golden Quran Tasmee Engine: evaluate as an Android-native comparator.
- Abdou quran-asr-small: retain as an ASR/transcription baseline only, not a complete Tajweed or recitation scorer.

No model is chosen for production by this ADR. The PoC priority in Product Vision v1.0 remains in force until the Product Owner approves a change. Do not compare WER/PER values across unrelated corpora as if they were one ranking.

## Evaluation protocol

- Use a blind speaker-disjoint holdout with a documented train/validation/test split and contamination check.
- Evaluate adult and child voices separately; no child model use until suitable child data, consent, privacy, and false-positive review are available.
- Stratify Hafs, supported qira'at, studio/phone, near/far microphone, quiet/noise, tempo, accent, pauses, breathing, and reciter skill.
- Measure WER/CER/PER, mistake-level precision/recall, false accusations on clean recitation, missed errors, uncertain rate, calibration, latency, cold start, RAM, CPU, battery, thermal, crash, and download/storage.
- Keep AI feedback advisory; do not convert UNCERTAIN to failure or automatic religious judgement.
- Maintain SELF_CONFIRMED separately from AI_VERIFIED.
- Create a model/software bill of materials for code, weights, tokenizer, reference text, datasets, runtime, SDK, dependencies, notices, and every license.
- Exclude non-commercial/restricted models from the paid app unless written commercial permission is obtained.

## Candidate notes (developer-reported)

| Candidate | Evaluation role | Reported characteristics | License and limitations |
|---|---|---|---|
| Tilawa v2 Lite | Original Product Vision v1.0 PoC baseline; screen current maintenance/availability first | Developer overview reports ~24.7–25 MB, evaluation on 191 recitation clips, and recitation tracking / basic memorization mismatch capabilities. | Code MIT; weights CC BY 4.0 with attribution. Hafs; not a Tajweed grader. Android phone performance must be re-established. |
| Tilawa v3 Lite | Alternative/successor candidate for recitation tracking/memorization mismatch | ~24.87 MB; model card reports 98.3% precision / 82.9% recall over 388 held-out learner clips, phone PER 16.06%, qdat PER 2.68% | SDK code MIT; weights CC BY 4.0. Hafs; child voices not evaluated; hadr outside scope. |
| Golden Quran Tasmee Engine | Android-native comparator | ~24.6 MB weights; repo reports 0.92% studio PER, 1.04% noisy three-ayah PER, 3.31% ordinary user recordings | Code Unlicense; weights CC BY-SA 4.0. Model license permits use in free/paid apps with attribution and training-data credits; changed/retrained weights stay CC BY-SA 4.0. Tanzil-derived token/span data has separate CC BY 3.0 terms. Hafs only; child voices harder; detailed Tajweed coverage incomplete. |
| Abdou quran-asr-small | ASR/transcription baseline only | 33M parameters, ~36 MB int8 ONNX; model card reports overall WER/CER 4.49/2.17 and phone WER/CER 10.45/2.84 | Model card lists MIT; training data has separate terms. ASR is not a Tajweed grader. |

## Validation / acceptance criteria

- Reproducible benchmark with licensed evaluation data and human-reviewed labels.
- Product Owner approves any change that would replace the initial Tilawa v2 Lite priority recorded in Product Vision v1.0.
- Independent qualified reviewers approve error taxonomy and sample labels.
- Report benchmark protocol and confidence intervals; do not publish model metrics as Quran Wall performance before reproduction.
- Verify commercial distribution rights for every component.

## References

- [Tilawa v3 model card](https://github.com/yazinsai/tilawa/blob/main/docs/model-card.md)
- [Tilawa repository and notices](https://github.com/yazinsai/tilawa)
- [Golden Quran Tasmee Engine](https://github.com/Golden-Quran/tasmee-engine)
- [Golden Quran model license](https://github.com/Golden-Quran/tasmee-engine/blob/main/MODEL_LICENSE.md)
- [Abdou quran-asr-small](https://huggingface.co/Abdou/quran-asr-small)
