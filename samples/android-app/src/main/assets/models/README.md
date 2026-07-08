# Sample models

## `text_classification.tflite`

- **Source:** [TensorFlow Lite Task Library — text classification (word vec / v2)](https://storage.googleapis.com/download.tensorflow.org/models/tflite/task_library/text_classification/android/text_classification_v2.tflite)
- **Task:** Average word embeddings → **Negative / Positive** sentiment
- **Size:** ~752 KB
- **Metadata:** `labels.txt`, `vocab.txt` (embedded)
- **Used as:** Northline-style **on-device support message triage** demo (see `docs/design/scenario.md`, `docs/flows/support-triage.md`)

Re-download:

```bash
curl -L -o text_classification.tflite \
  "https://storage.googleapis.com/download.tensorflow.org/models/tflite/task_library/text_classification/android/text_classification_v2.tflite"
```
