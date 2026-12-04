> Historical snapshot before Phase VI. Not current product or release evidence.

# Model compatibility assessment

Sources checked 2026-12-02. Artifact availability does not imply EIDO quality validation.

| Candidate | Finding | Integration decision |
|---|---|---|
| Qwen3 0.6B INT8 | 613,722,264 bytes; LiteRT-LM; Apache-2.0; CPU/GPU listed | Initial Lite evaluation candidate; constrained JSON, not assumed native tool accuracy |
| Gemma 4 E2B | 2,588,147,712 bytes; CPU/GPU artifact; Apache-2.0 | Advanced option; 6 GiB free memory estimate plus 1 GiB reserve, not a measured minimum |
| Gemma 3 1B IT | 584,417,280-byte INT4 file; gated and hidden SHA-256 | Not added until authorized file/hash and terms are available |
| FunctionGemma 270M | Mobile-actions and verified LiteRT variants exist | Task-specific; not assumed to be a general Spanish assistant |
| Llama 3.2 1B | LiteRT community repository exists | Access, license and intent quality require evaluation |
| EmbeddingGemma 2 Text 270M | 164,626,432 bytes, INT4 QAT; independent runtime embedding engine | Semantic option: CPU, 256 dimensions, 512-token input configuration |

Automatic native tool calling is disabled; the application validates structured extraction. GPU requires successful initialization and generation. No NPU support is claimed from a chip name. No alternative runtime is included without observed incompatibility.

Sources: [Android API](https://developers.google.com/edge/litert-lm/android), [Google Maven](https://dl.google.com/dl/android/maven2/com/google/ai/edge/litertlm/litertlm-android/maven-metadata.xml), [Qwen artifact](https://huggingface.co/litert-community/Qwen3-0.6B), [Gemma 4](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm), [Gemma 3](https://huggingface.co/litert-community/Gemma3-1B-IT), [Embedding artifact](https://huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm), [official Android skill](https://github.com/android/skills/blob/main/device-ai/litert/litert-lm/SKILL.md).
