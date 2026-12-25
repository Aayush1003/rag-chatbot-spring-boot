package com.aayush1003.ragchatbot.retrieval;

import static org.assertj.core.api.Assertions.assertThat;

import com.aayush1003.ragchatbot.embedding.EmbeddingClient;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryVectorStoreTest {
    @Test
    void returnsMostSimilarChunksFirst() {
        EmbeddingClient embeddings = text -> text.contains("cats")
                ? List.of(1.0, 0.0)
                : List.of(0.0, 1.0);
        InMemoryVectorStore store = new InMemoryVectorStore(embeddings);
        store.addAll(List.of(
                new InMemoryVectorStore.Chunk(UUID.randomUUID(), "cats", 0, "About cats", embeddings.embed("cats")),
                new InMemoryVectorStore.Chunk(UUID.randomUUID(), "dogs", 0, "About dogs", embeddings.embed("dogs"))
        ));

        List<InMemoryVectorStore.SearchResult> results = store.search("cats", 2);

        assertThat(results).extracting(result -> result.chunk().title()).containsExactly("cats", "dogs");
        assertThat(results.getFirst().score()).isEqualTo(1.0);
    }
}
