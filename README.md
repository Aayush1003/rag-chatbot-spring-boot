# RAG Chatbot — Spring Boot

A small research prototype of retrieval-augmented generation (RAG), based on Lewis et al., [“Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks”](https://arxiv.org/abs/2005.11401) (NeurIPS 2020). It follows the paper's retrieve-then-generate pattern: documents are split into passages, embedded, ranked against a question using cosine similarity, and supplied to a language model with source attribution.

## Requirements

- Java 21+
- Maven 3.9+
- An OpenAI-compatible API key for embeddings and answer generation

## Run

```bash
export OPENAI_API_KEY=your-api-key
mvn spring-boot:run
```

The key is only read from the environment and must not be committed. Optionally configure `OPENAI_BASE_URL`, `OPENAI_EMBEDDING_MODEL`, `OPENAI_CHAT_MODEL`, `RAG_CHUNK_SIZE` (default `1000`), and `RAG_CHUNK_OVERLAP` (default `150`).

## API

Add a document (text is chunked and embedded before it is indexed):

```bash
curl -X POST http://localhost:8080/api/documents \
  -H 'Content-Type: application/json' \
  -d '{"title":"RAG notes","content":"Retrieval augments generation with relevant external knowledge."}'
```

Ask a question (topK defaults to 4 and is limited to 1–10):

```bash
curl -X POST http://localhost:8080/api/chat \
  -H 'Content-Type: application/json' \
  -d '{"query":"How does retrieval help generation?","topK":4}'
```

The response includes the generated answer and ranked source excerpts with similarity scores. The model is instructed to answer only from retrieved excerpts and disclose when they are insufficient.

## Research scope and limitations

This prototype demonstrates dense passage retrieval and retrieval-conditioned generation; it is not a reproduction of the paper's benchmarks or training pipeline. Its in-memory index is lost on restart and is intended for small experiments, not production. It embeds passages independently (no batching), has no authentication, and sends document text and questions to the configured provider. Do not ingest sensitive information.

## Tests

```bash
mvn test
```
