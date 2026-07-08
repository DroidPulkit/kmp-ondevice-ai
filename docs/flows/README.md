# Flows — how end developers use the library

Each flow is a **complete usage pattern**: who does what, which APIs, what files to place, what comes back.

| Flow | Who | Goal |
|------|-----|------|
| [Engineer quickstart](engineer-quickstart.md) | Any mobile engineer | Drop `.tflite`, load, classify text |
| [Clean architecture](clean-architecture.md) | KMP teams with layers | Repository + ViewModel + sealed UI |
| [Support message triage](support-triage.md) | Product feature | Northline-style privacy/offline routing |
| [Raw tensor / vision](vision-tensor.md) | ML-aware apps | Float tensors or RGB → tensor |
| [Unit testing](testing-with-fakes.md) | All | Test without device/native ML |
| [Download & update models](model-updates.md) | Production ops | File path after download (pattern) |

Pick the flow that matches your job; they all share the same engine API.
