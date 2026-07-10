package com.med.homoeo;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class FaissService {

    private final EmbeddingService embeddingService;
    private final JdbcTemplate jdbcTemplate;

    public FaissService(EmbeddingService embeddingService, JdbcTemplate jdbcTemplate) {
        this.embeddingService = embeddingService;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void storeEmbeddingsFromFile(String filePath) throws IOException {
        String text = extractTextFromPdf(filePath);

        List<String> chunks = splitIntoChunks(text, 1000);

        for (String chunk : chunks) {
            if (chunk == null || chunk.isBlank()) {
                continue;
            }

            float[] embedding = embeddingService.getEmbedding(chunk);

            storeEmbedding(chunk, embedding);
        }
    }

    public String search(String query) {
        float[] queryEmbedding = embeddingService.getEmbedding(query);

        String vector = toPgVector(queryEmbedding);

        String sql = """
                SELECT content
                FROM documents
                ORDER BY embedding <-> ?::vector
                LIMIT 1
                """;

        List<String> results = jdbcTemplate.query(
                sql,
                ps -> ps.setString(1, vector),
                (rs, rowNum) -> rs.getString("content")
        );

        if (results.isEmpty()) {
            return "";
        }

        return results.getFirst();
    }

    public List<String> searchTopK(String query, int limit) {
        float[] queryEmbedding = embeddingService.getEmbedding(query);

        String vector = toPgVector(queryEmbedding);

        String sql = """
                SELECT content
                FROM documents
                ORDER BY embedding <-> ?::vector
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                ps -> {
                    ps.setString(1, vector);
                    ps.setInt(2, limit);
                },
                (rs, rowNum) -> rs.getString("content")
        );
    }

    private void storeEmbedding(String content, float[] embedding) {
        String vector = toPgVector(embedding);

        String sql = """
                INSERT INTO documents(content, embedding)
                VALUES (?, ?::vector)
                """;

        jdbcTemplate.update(sql, content, vector);
    }

    private String extractTextFromPdf(String filePath) throws IOException {
        File file = new File(filePath);

        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            return pdfStripper.getText(document);
        }
    }

    private List<String> splitIntoChunks(String text, int maxChunkLength) {
        List<String> chunks = new ArrayList<>();

        String[] paragraphs = text.split("\\R\\s*\\R");

        StringBuilder currentChunk = new StringBuilder();

        for (String paragraph : paragraphs) {
            String cleanParagraph = paragraph.trim();

            if (cleanParagraph.isBlank()) {
                continue;
            }

            if (currentChunk.length() + cleanParagraph.length() > maxChunkLength) {
                chunks.add(currentChunk.toString().trim());
                currentChunk.setLength(0);
            }

            currentChunk.append(cleanParagraph).append("\n\n");
        }

        if (!currentChunk.isEmpty()) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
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
