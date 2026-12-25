package com.aayush1003.ragchatbot.ingestion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextChunkerTest {
    @Test
    void chunksLongTextWithOverlapAndPreservesAllContent() {
        TextChunker chunker = new TextChunker(12, 3);
        String content = "alpha bravo charlie delta echo";

        List<String> chunks = chunker.chunk(content);

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(chunk -> assertThat(chunk.length()).isLessThanOrEqualTo(12));
        assertThat(String.join(" ", chunks)).contains("alpha", "bravo", "charlie", "delta", "echo");
        assertThat(chunks.get(0)).endsWith(chunks.get(1).substring(0, 3));
    }

    @Test
    void rejectsBlankContent() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new TextChunker(100, 10).chunk("  "));
    }
}
