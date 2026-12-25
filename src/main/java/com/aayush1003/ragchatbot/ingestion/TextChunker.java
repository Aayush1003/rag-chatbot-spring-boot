package com.aayush1003.ragchatbot.ingestion;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TextChunker {
    private final int chunkSize;
    private final int overlap;

    public TextChunker(
            @Value("${app.rag.chunk-size:1000}") int chunkSize,
            @Value("${app.rag.chunk-overlap:150}") int overlap
    ) {
        if (chunkSize < 1 || overlap < 0 || overlap >= chunkSize) {
            throw new IllegalArgumentException("Chunk size must be positive and overlap smaller than chunk size");
        }
        this.chunkSize = chunkSize;
        this.overlap = overlap;
    }

    public List<String> chunk(String content) {
        String text = content.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Document content must not be blank");
        }
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            if (end < text.length()) {
                int boundary = text.lastIndexOf(' ', end);
                if (boundary > start + chunkSize / 2) {
                    end = boundary;
                }
            }
            chunks.add(text.substring(start, end).trim());
            if (end == text.length()) {
                break;
            }
            start = Math.max(end - overlap, start + 1);
            while (start < text.length() && Character.isWhitespace(text.charAt(start))) {
                start++;
            }
        }
        return List.copyOf(chunks);
    }
}
