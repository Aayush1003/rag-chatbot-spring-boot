package com.aayush1003.ragchatbot.embedding;

import java.util.List;

public interface EmbeddingClient {
    List<Double> embed(String text);
}
