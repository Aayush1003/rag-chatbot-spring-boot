package com.aayush1003.ragchatbot.embedding;

import com.aayush1003.ragchatbot.chat.ChatGenerationClient;
import com.aayush1003.ragchatbot.chat.ChatGenerationClient.SourceContext;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OpenAiCompatibleClient implements EmbeddingClient, ChatGenerationClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String embeddingModel;
    private final String chatModel;

    public OpenAiCompatibleClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.openai.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${app.openai.api-key:}") String apiKey,
            @Value("${app.openai.embedding-model:text-embedding-3-small}") String embeddingModel,
            @Value("${app.openai.chat-model:gpt-4o-mini}") String chatModel
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.embeddingModel = embeddingModel;
        this.chatModel = chatModel;
    }

    @Override
    public List<Double> embed(String text) {
        requireApiKey();
        EmbeddingsResponse response = restClient.post()
                .uri("/embeddings")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new EmbeddingsRequest(embeddingModel, text))
                .retrieve()
                .body(EmbeddingsResponse.class);
        if (response == null || response.data() == null || response.data().isEmpty()) {
            throw new IllegalStateException("The AI provider returned no embedding");
        }
        return response.data().getFirst().embedding();
    }

    @Override
    public String generate(String query, List<SourceContext> sources) {
        requireApiKey();
        String context = sources.stream()
                .map(source -> "[%s, chunk %d]\n%s".formatted(
                        source.title(), source.chunkIndex(), source.content()))
                .reduce((first, next) -> first + "\n\n" + next)
                .orElse("");
        ChatRequest request = new ChatRequest(chatModel, List.of(
                new Message("system", """
                        Answer using only the supplied source excerpts. If the excerpts do not contain
                        enough information to answer, say so. Do not make up facts or citations.
                        Cite supporting excerpts using their source title in square brackets.
                        """),
                new Message("user", "Question: %s\n\nSource excerpts:\n%s".formatted(query, context))
        ));
        ChatResponse response = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ChatResponse.class);
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("The AI provider returned no answer");
        }
        return response.choices().getFirst().message().content();
    }

    private void requireApiKey() {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Configure the OPENAI_API_KEY environment variable");
        }
    }

    private record EmbeddingsRequest(String model, String input) {}
    private record EmbeddingsResponse(List<EmbeddingData> data) {}
    private record EmbeddingData(List<Double> embedding) {}
    private record ChatRequest(String model, List<Message> messages) {}
    private record Message(String role, String content) {}
    private record ChatResponse(List<Choice> choices) {}
    private record Choice(Message message) {}
}
