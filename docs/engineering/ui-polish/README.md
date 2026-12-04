# Professional profile and assistant copy refinement

Owner request: remove Declared and other technical provenance labels; make contact browsing resemble a professional networking profile, with simpler assistant conversation actions. Baseline `645e922d07bf4bbe1fa7e6158d8becacaa66f8dd`; implementation `18dd123f2dd9b558c43deba55ba35710a3ccbcc7`.

## Changes

- EN/ES plain-language assistant actions, prompts and result explanations. New conversation replaces the combined new-conversation/clear-history label.
- Professional section cards replace repeated matrix category/value/provenance groups. Saved values appear once per field; empty professional categories are omitted. An entirely empty profile has one readable empty state.
- No Declared, Verified or self-reported badges/suffixes in profile, comparison or match-detail browsing. No redundant sources disclosure.
- About, Skills, Location and availability, and Interests and collaboration replace technical section titles. Approved EIDO identity remains intact.
- Conversation actions wrap at narrow widths and large font sizes.
- Domain/provenance data, verified-only matching, consent, ranking and stored contact information are unchanged. See ADR 0016.

## Validation and scope

EN/ES resource keys match and are unique. Kotlin formatting and debt-adjusted Detekt pass with the existing baseline unchanged; raw findings are retained separately. The first resource build exposed a duplicate resource key introduced during editing; it was corrected before final validation. An annotation moved the legacy screen signature outside its tracked baseline; the wrapping row was extracted into a small component, retaining the original screen declaration without baseline regeneration.

Final build, lint, domain and synthetic Android results are recorded below after execution. No new model downloads, native inference tests or phone network-setting changes are required for these presentation changes. Screenshots contain only synthetic emulator fixtures. New conversation retains its existing clear-current-conversation behavior.

The first 11-case UI run passed 10 cases; its visual fixture still asserted the removed matrix heading. The fixture now checks the actual Skills section heading. Large-profile captures contain no provenance disclosure. A 320 dp screenshot exposed an awkward Spanish tab wrap; the label was shortened to Aptitudes. These are presentation/fixture corrections, not changes to matching or stored facts.

## Final verification

Final source: `730494008702b6cb76d78ce6cfbc9c993ceb4a71`. Debug/test APK, unsigned release APK/AAB and lint pass; the final incremental build completed in 13 seconds after full builds. Lint reports zero errors and 36 warnings. Domain gate passes with unchanged source and up-to-date cached test results (81 passing, one opt-in benchmark skip). Raw Detekt reports 280 findings; debt-adjusted checks pass without changing the baseline.

The 11-case synthetic API 37 UI regression passes in 56.98 seconds, including EN/ES profile browsing, optional editor data, search/navigation state, criteria editing, comparisons and long-profile scrolling. The physical S110 APK hash matches the final build; installation preserved app data. No model was downloaded and no phone network setting was changed. Additional width/font captures and gallery are listed below.

## Visual review

Three additional actual component runs passed: Spanish 393 dp / 100%, Spanish 320 dp / 150%, and English 320 dp / 150%. The section cards, values and requirement explanations remain legible; scrolling remains available. These are synthetic Compose fixtures, not a physical-model conversation test. The complete profile and Spanish narrow-screen tab were also visually inspected. Emulator geometry/density/font scale were reset after capture.

| Profile | Professional details |
| --- | --- |
| ![Spanish profile](visual/phase4-es-dossier.png) | ![Section cards](visual/es-393-font100/matrix.png) |

![Large text](visual/es-320-font150/matrix.png)

The approved logo is unchanged. No production data was copied into these screenshots. GitHub Actions results are separate from these local validation results; this report does not imply remote CI success.
