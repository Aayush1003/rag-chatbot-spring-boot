package com.aayush1003.ragchatbot.chat;

import java.util.List;

public interface ChatGenerationClient {
    String generate(String query, List<SourceContext> sources);

    record SourceContext(String title, int chunkIndex, String content) {}
}
