# Scenario: Why this library exists

**One-line purpose:**  
Close the gap so **on-device AI is a first-class citizen in KMP clean architecture** — same repository shape, sealed results, and dual-platform story you already use for GraphQL/REST — not a weekend science project bolted onto each OS.

The sample WordVec / sentiment model is a **stand-in task**. The product is the **inference engine boundary**.

---

## Northline — shared KMP app, privacy-sensitive support

> **Northline is a fictional example** used to explain the product problem. It is not a real company or client.

**Company:** Northline (fictional fintech).  
**Product:** Mobile banking for consumers (Android + iOS).  
**Team:** One **Kotlin Multiplatform shared module** already powers accounts, transfers, and support chat — Apollo GraphQL, clean layers, sealed `Result`, Koin, SKIE to Swift. That module **ships in production** (in the story).

### The feature request (Product + Legal)

> When a customer types in **Help**, classify urgency **on the device** before we open a ticket or call the API.
>
> - Flag abusive / fraud-sounding messages early  
> - Soften routing for “thanks, all good”  
> - **Never send free-text to the cloud just for triage** — GDPR + bank policy  
> - Must work in airplane mode (e.g. subway)  
> - Ship on **both** platforms in one release  

**Deadline:** two sprints. Same shared module. No second “AI app.”

### What the team already knows how to do

They can ship this shape in their sleep:

```text
ViewModel → Repository → DataSource (Ktor/Apollo) → Mapper → Result<Entity> → UiState
```

What they **don’t** have is the same shape for **on-device ML**.

---

## Week 1 without a unified kit (the pain)

**Android engineer** wires TFLite in `androidMain`:

- Copy a `.tflite` into assets  
- Interpreter, threads, “don’t call from two coroutines”  
- Tokenize with a vocab file  
- Map outputs → labels  
- Crash once on wrong input shape; once on model not loaded  
- Errors as `Exception` and log strings — **not** sealed like network `Result`

**iOS engineer** (or the same person with a SKIE hat) starts over:

- Convert model to Core ML (or try MLX)  
- Different lifecycle, different errors  
- SwiftUI loading state hand-rolled again  
- “Can we share the repository interface?” — *not really*, because there is no shared inference contract  

**Shared KMP lead** tries to keep clean architecture:

- Wants `SupportTriageRepository.classify(text): Result<Triage>`  
- Ends up with `expect/actual` soup, two error enums, and  
  `// TODO: unify when we have time`

**Outcome after ~10 days:**

- Demo works on **one** platform  
- iOS is “coming next sprint”  
- ViewModels special-case AI errors  
- Legal is nervous about inconsistent behavior  
- Two people now “own AI wiring” instead of the feature  

That’s **not** a model problem. That’s an **engine boundary** problem.

---

## The same feature *with* `kmp-ondevice-ai`

Product still says: on-device triage, both platforms, privacy first.

Engineering now has a **deliberate boundary**:

```text
Support chat UI
    → TriageViewModel (StateFlow<UiState>)
        → TriageRepository  (shared, pure Kotlin)
            → OnDeviceInferenceEngine   ← kmp-ondevice-ai
                Android: TFLite (e.g. word-embedding classifier)
                iOS:    Core ML (same API; exploratory → full)
            ← InferenceResult.Success(TriageLabel)
            ← InferenceResult.Failure(InferenceError)
        → map to UiState.Content / Error / Loading
    → optional: only if user submits a ticket, THEN network API
```

### What changes

| Without the kit | With the kit |
|-----------------|--------------|
| Two stacks, two error dialects | One contract: load / run / unload + sealed errors |
| AI is a special snowflake in the app | Repository stays boring — AI is another data source |
| Privacy hard to enforce consistently | Triage never needs a network client |
| ViewModels rewritten per platform | Platform work is **backend** work only |
| Failures = crashes / log strings | Failures are product UI states |
| Model swap = rewrite | Model is replaceable; repository API stays |

**Outcome after the same two sprints:**

- Shared module owns triage end-to-end  
- Android ships TFLite for real  
- iOS uses the same API without rewriting presentation  
- QA tests sealed paths once  
- Legal gets a one-pager: *classification runs locally; free text only leaves the device if the user submits a ticket*

---

## Day-in-the-life beat (product win)

**09:00** — User underground, no signal, types: *“Unauthorized charge, lock my card.”*  
**09:00** — On-device engine → **Urgent / Negative** → UI offers “Lock card” + “Call fraud line” **without** waiting on an API.  
**09:01** — Signal returns; only then does the app sync a **structured** ticket — not a raw dump of every keystroke for cloud classification.

**Win:** latency + privacy + shared engineering — not “we ran floats through TFLite.”

---

## Why the library has to exist (the moral)

Northline didn’t need another model zoo.

They needed what production KMP already solved for **network and DB**:

| Already solved for GraphQL / REST | Missing for on-device AI (until now) |
|-----------------------------------|-------------------------------------|
| Shared repository interfaces | Shared inference interfaces |
| Sealed success / failure | Ad-hoc exceptions per platform |
| One mental model for Android + iOS | Two stacks, two error dialects |
| Hours to add an endpoint | Days/weeks to add a model path |

### Pitch (from this scenario)

> When your KMP banking app must triage support messages on-device for privacy and offline use, you shouldn’t rewrite TFLite and Core ML glue twice or invent a third error system — you need one inference engine that fits the architecture you already ship.

---

## How the sample maps to Northline

| Northline need | In this repo |
|----------------|--------------|
| First-pass message triage | Sample: `text_classification.tflite` (avg word vec → Negative/Positive) |
| Shared repository + sealed results | `InferenceResult` / `InferenceError` + engine API |
| Android ships first | `AndroidTfliteEngine` + `NLClassifier` for `InferenceInput.Text` |
| iOS same contract | `IosExploratoryEngine` → Core ML roadmap |
| Clean arch ViewModel | Sample UI maps classification scores → triage actions |

**Not the purpose of the project:** “We host a Word2Vec model.”  
**Purpose:** the **engine + architecture** Northline would require in real production engineering.

Rename Northline, swap banking for health or chat — the structure stays the same.
