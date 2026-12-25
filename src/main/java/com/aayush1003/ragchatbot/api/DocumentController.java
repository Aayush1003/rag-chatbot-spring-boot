package com.aayush1003.ragchatbot.api;

import com.aayush1003.ragchatbot.ingestion.DocumentService;
import com.aayush1003.ragchatbot.ingestion.DocumentService.IngestedDocument;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    IngestedDocument ingest(@Valid @RequestBody DocumentRequest request) {
        return documentService.ingest(request.title(), request.content());
    }

    public record DocumentRequest(
            @NotBlank String title,
            @NotBlank String content
    ) {}
}
