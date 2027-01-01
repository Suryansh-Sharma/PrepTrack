# Phase 3 — Spring AI Study Resources & Plan

Quick mobile-friendly reference for **PrepTrack Phase 3 (AI Layer)** on **Java 21 + Spring Boot 3.5.6 + PostgreSQL**.

> **Version note:** `backend/preptrack/pom.xml` currently lists `<spring-ai.version>2.0.0</spring-ai.version>`. Because PrepTrack uses **Spring Boot 3.5.6**, target **Spring AI `1.0.x`** (Boot 3.x compatible) when adding the BOM — not `2.0.0` (Boot 4.x).

---

## 1. Structured Output & `ChatClient` (for Phase 3B — AI Code Evaluation)

Watch these first:

- **Native Structured Output in Spring AI** (*Dan Vega*) — type-safe Java `record` responses using `.entity()` instead of parsing free text:  
  https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFNsvHHmpbzdPvQAVnm9WfPwIyW5aWFiKA4Q8FTE3zUmmOB7ZGyWv5TdpYDL-tyuZMLm3opISC_ErriNC_bH5MgnUs0kYG5PNIVvmXExfHzAY3Yd1qoErIdWOnNojm7WEVw

- **Self-Correcting Structured Output in Spring AI 2.0** (*Dan Vega*) — schema validation & retry concepts:  
  https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHR5KcTcX36E9KFGsEDnY3gmrg_FJzgjivzWrYpVfLttws95V4n5jg4r3d1ti-gIjRqk9y0rdmXBOPxSuuzckPOehQXWRAim7MtwgeJ_Is41vKgFFiMkPNWVdbLm29V78lw

- **Using Spring AI's Output Parsers** (*Dan Vega*) — mapping LLM responses into typed DTOs:  
  https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFKu-2OuZK8WVMnV0UWzW_eU7rQbTZdLtU9aiRSM7hOJTMAwQ10bPONnTELLSqwPGHnCwLesIOu6IBYM8wIf_dcCxbqreC2uXSSpUY1J07sVsRuzJlS3CFLccDO7oiDENMc

---

## 2. RAG & `pgvector` (for Phase 3D — Semantic Search)

Watch after 3A–3C are working:

- **Spring AI RAG Tutorial: Build RAG in Spring Boot + pgvector** (*t-nosal*) — Java 21, Spring Boot 3.x, Spring AI 1.0.0 GA, `pgvector`, cosine similarity, hybrid search, JUnit 5 tests:  
  https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFd3oExqZSYvwk8Rq7wrGhzkCFF0sAfksXwjg4tDnxf9EzhiNxssl_B__aiHXDuKiieDv8s-sJTyUlmhpPjlJupezIKynjNsU_vSFrxQ_Dj6Xm4QZVQ7VNI07BsP3r-95c=

- **How to Build RAG in Java Spring Boot with PGVector and OpenAI** (*AashishAcademy*) — chunking, embeddings, storing in `pgvector`, top-N similarity threshold:  
  https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHPpe2g0SUEEYUziAYV0AOCfjArEcCvrtTz6QotZs3QweyPSeE2W8PZE5WcEvh4N6I6f_LZ48gvF52mC2KeNsC8PY3TxsQU4X6Ij6YLJDt0GGbqFDqcmyj-vHvNYzH3m4Y=

- **Spring Boot AI RAG Tutorial** (*Programming Techie*) — local LLMs with **Ollama** (zero API cost during dev):  
  https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEjZvz26cPyFlBb2TA9irjEgqQE_LJ-QgNdx-iTO_36gFkQotwtoRgOk0zw0m0CJERdCBIpcpZFm8yiCK5xOAG3NFXeRLv5kqesDJentqYaLVIbZ-aTQ0y3010qa433cQk=

---

## 3. PrepTrack Phase 3 Slices (`feature/phase-3-ai`)

1. **3A — Schema & BYOK Encryption:** `V5__add_ai_tables.sql` (`user_ai_config`, `ai_evaluation`), `AesGcmCryptoService` + unit tests, `GET/PUT/DELETE /api/v1/me/ai-config`.
2. **3B — AI Code & Approach Evaluation (Additive):** Spring AI `ChatClient`, prompt template in `src/main/resources/prompts/evaluate-attempt.st`, structured Java `record` output, stub fallback on missing key/error, Resilience4j timeout/retry/circuit breaker.
3. **3C — Frontend UI:** `/settings/ai` page + **"Evaluate with AI"** (`.btn-cyber`) button in `/problems/:id/attempts`.
4. **3D — pgvector Semantic Search:** Embed past approach notes and search similar problems/approaches.
