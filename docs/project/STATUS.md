# Project status

## Done (v0.1 MVP)

| Area | Status |
|------|--------|
| Common inference API + sealed results | ✅ |
| Android TFLite tensors + text (`NLClassifier`) | ✅ |
| Official text classification demo model | ✅ |
| Sample Compose app (Northline-style triage) | ✅ |
| `MessageTriage` domain helper | ✅ |
| `FakeOnDeviceEngine` + unit tests | ✅ |
| `ImagePreprocess` + UI state mappers | ✅ |
| iOS exploratory engine (compiles) | ✅ |
| Scenario / architecture / integration docs | ✅ |
| Structured public docs (`docs/` hub, API, flows) | ✅ |
| Edge-case unit tests (triage, fake engine, results, UI, preprocess) | ✅ |
| ktlint + detekt + Kover + `./gradlew qualityCheck` | ✅ |
| Bitrise config sketch (`bitrise.yml`) | ✅ |
| CI workflow (tests + static analysis + assemble) | ✅ |
| `publishToMavenLocal` | ✅ |
| Full `./gradlew` library + sample build | ✅ |

## Left for later (not blocking MVP)

| Item | Why later |
|------|-----------|
| **Real Core ML iOS backend** | Shell + docs ready; implementation next |
| **iOS sample Xcode app** | Depends on a real iOS backend (or stub UI only) |
| **Maven Central** | Needs signing, Sonatype account, release process |
| **Model download / progress API** | Product polish after API stabilizes |
| **MLX / on-device LLM module** | Optional track; keep core engine focused |
| **First release tag** | After public remote is stable |
| **Demo video / GIF** | Optional for README and talks |
| **Sample UI multi-language** | Product PR later; demo model is English-centric |
| **SwiftLint** | Only when real Swift is added |
| **UI instrumented tests** | Optional one smoke; not blocking |
| **MOKO resources** | Not used; optional in *app* later |

## Suggested next actions

1. Push to public GitHub and confirm CI is green  
2. Enable branch protection on `main`  
3. Optional: import `bitrise.yml` for remote Android builds  
4. Later PRs: i18n UI strings; iOS TFLite/Core ML backend  
