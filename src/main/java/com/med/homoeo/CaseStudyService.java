package com.med.homoeo;

import org.springframework.stereotype.Service;

@Service
public class CaseStudyService {

    private final DocumentRepository documentRepository;

    public CaseStudyService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public void saveDocument(String content, float[] embedding) {
        String pgVector = toPgVector(embedding);
        documentRepository.saveDocument(content, pgVector);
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