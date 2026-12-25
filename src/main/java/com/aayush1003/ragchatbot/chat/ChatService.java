package com.aayush1003.ragchatbot.chat;

import com.aayush1003.ragchatbot.chat.ChatGenerationClient.SourceContext;
import com.aayush1003.ragchatbot.retrieval.InMemoryVectorStore;
import com.aayush1003.ragchatbot.retrieval.InMemoryVectorStore.SearchResult;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final InMemoryVectorStore vectorStore;
    private final ChatGenerationClient generationClient;

    public ChatService(InMemoryVectorStore vectorStore, ChatGenerationClient generationClient) {
        this.vectorStore = vectorStore;
        this.generationClient = generationClient;
    }

    public ChatResponse answer(String query, int topK) {
        List<SearchResult> results = vectorStore.search(query, topK);
        if (results.isEmpty()) {
            return new ChatResponse(
                    "I couldn't find any indexed source material to answer this question.",
                    List.of());
        }
        List<SourceContext> context = results.stream()
                .map(result -> new SourceContext(
                        result.chunk().title(), result.chunk().chunkIndex(), result.chunk().content()))
                .toList();
        String answer = generationClient.generate(query, context);
        List<Citation> citations = results.stream()
                .map(result -> new Citation(
                        result.chunk().title(),
                        result.chunk().chunkIndex(),
                        result.score(),
                        result.chunk().content()))
                .toList();
        return new ChatResponse(answer, citations);
    }

    public record ChatResponse(String answer, List<Citation> citations) {}
    public record Citation(String title, int chunkIndex, double score, String excerpt) {}
}
