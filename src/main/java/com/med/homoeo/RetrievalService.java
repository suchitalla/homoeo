package com.med.homoeo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private final DocumentRepository documentRepository;
    private final EmbeddingService embeddingService;

    private final Logger log = LoggerFactory.getLogger(RetrievalService.class);

    public RetrievalService(DocumentRepository documentRepository, EmbeddingService embeddingService) {
        this.documentRepository = documentRepository;
        this.embeddingService = embeddingService;
    }

    public String retrieveRelevantContext(String query) {
        float[] queryEmbedding = embeddingService.getEmbedding(query);

        log.trace("Query embedding dimension: {}", queryEmbedding.length);

        String pgVector = toPgVector(queryEmbedding);

        List<String> similarDocs = documentRepository.findNearestDocumentContents(pgVector, 5);

        return String.join("\n---\n", similarDocs);
    }

    public String searchByKeyword(String keyword) {
        List<String> similarDocs = documentRepository.searchContentByKeyword(keyword);

        return similarDocs.stream()
                .collect(Collectors.joining("\n---\n"));
    }

    private String toPgVector(float[] embedding) {
        StringBuilder builder = new StringBuilder();
        builder.append("[");

        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                builder.append(",");
            }

            builder.append(embedding[i]);
        }

        builder.append("]");
        return builder.toString();
    }
}