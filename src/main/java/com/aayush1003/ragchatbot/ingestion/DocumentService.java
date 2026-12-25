package com.aayush1003.ragchatbot.ingestion;

import com.aayush1003.ragchatbot.embedding.EmbeddingClient;
import com.aayush1003.ragchatbot.retrieval.InMemoryVectorStore;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {
    private final EmbeddingClient embeddingClient;
    private final InMemoryVectorStore vectorStore;
    private final TextChunker textChunker;

    public DocumentService(
            EmbeddingClient embeddingClient,
            InMemoryVectorStore vectorStore,
            TextChunker textChunker
    ) {
        this.embeddingClient = embeddingClient;
        this.vectorStore = vectorStore;
        this.textChunker = textChunker;
    }

    public IngestedDocument ingest(String title, String content) {
        String normalizedTitle = title.trim();
        List<String> chunks = textChunker.chunk(content);
        UUID documentId = UUID.randomUUID();
        List<InMemoryVectorStore.Chunk> indexedChunks = java.util.stream.IntStream.range(0, chunks.size())
                .mapToObj(index -> new InMemoryVectorStore.Chunk(
                        documentId, normalizedTitle, index, chunks.get(index),
                        embeddingClient.embed(chunks.get(index))))
                .toList();
        vectorStore.addAll(indexedChunks);
        return new IngestedDocument(documentId, normalizedTitle, indexedChunks.size());
    }

    public record IngestedDocument(UUID id, String title, int chunks) {}
}
