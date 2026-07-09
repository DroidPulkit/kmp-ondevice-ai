#!/usr/bin/env bash
# Re-download the official TF Lite word-vec text classifier into the sample assets.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/samples/android-app/src/main/assets/models/text_classification.tflite"
URL="https://storage.googleapis.com/download.tensorflow.org/models/tflite/task_library/text_classification/android/text_classification_v2.tflite"
mkdir -p "$(dirname "$DEST")"
curl -L -o "$DEST" "$URL"
ls -lh "$DEST"
echo "Wrote $DEST"
