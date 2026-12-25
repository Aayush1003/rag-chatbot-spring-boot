package com.aayush1003.ragchatbot.retrieval;

import com.aayush1003.ragchatbot.embedding.EmbeddingClient;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class InMemoryVectorStore {
    private final EmbeddingClient embeddingClient;
    private final CopyOnWriteArrayList<Chunk> chunks = new CopyOnWriteArrayList<>();

    public InMemoryVectorStore(EmbeddingClient embeddingClient) {
        this.embeddingClient = embeddingClient;
    }

    public void addAll(List<Chunk> newChunks) {
        chunks.addAll(newChunks);
    }

    public List<SearchResult> search(String query, int topK) {
        if (topK < 1 || topK > 10) {
            throw new IllegalArgumentException("topK must be between 1 and 10");
        }
        if (chunks.isEmpty()) {
            return List.of();
        }
        List<Double> queryEmbedding = embeddingClient.embed(query);
        return chunks.stream()
                .map(chunk -> new SearchResult(chunk, cosineSimilarity(queryEmbedding, chunk.embedding())))
                .sorted(Comparator.comparingDouble(SearchResult::score).reversed())
                .limit(topK)
                .toList();
    }

    private double cosineSimilarity(List<Double> left, List<Double> right) {
        if (left.size() != right.size()) {
            throw new IllegalStateException("Embedding dimensions do not match");
        }
        double dotProduct = 0;
        double leftNorm = 0;
        double rightNorm = 0;
        for (int index = 0; index < left.size(); index++) {
            double leftValue = left.get(index);
            double rightValue = right.get(index);
            dotProduct += leftValue * rightValue;
            leftNorm += leftValue * leftValue;
            rightNorm += rightValue * rightValue;
        }
        if (leftNorm == 0 || rightNorm == 0) {
            return 0;
        }
        return dotProduct / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    public record Chunk(UUID documentId, String title, int chunkIndex, String content, List<Double> embedding) {
        public Chunk {
            embedding = List.copyOf(embedding);
        }
    }

    public record SearchResult(Chunk chunk, double score) {}
}
