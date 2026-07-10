package com.med.homoeo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final RetrievalService retrievalService;

    private final GenerationService generationService;

    private final FaissService faissService;
    private final DocumentRepository documentRepository;
    private Logger log = LoggerFactory.getLogger(RagController.class);
    public RagController(RetrievalService retrievalService, GenerationService generationService, FaissService faissService, DocumentRepository documentRepository) {
        this.retrievalService = retrievalService;
        this.generationService = generationService;
        this.faissService = faissService;
        this.documentRepository=documentRepository;
        log.debug("RagController initialized");
    }
    @GetMapping("/query")
    public String handleQuery(@RequestParam String query) {
        log.debug("Received query: {}", query);
        String context = retrievalService.retrieveRelevantContext(query);
        log.debug("Retrieved context: {}", context);
        return generationService.generateResponse(query, context);

    }


    @PostMapping("/store")
    public ResponseEntity<String> storeEmbeddings(@RequestParam String filePath)  {
        try {
            String filePaths ="src/main/resources/Case_studies_on_the_homeopathic_treatment_of_binge.pdf";
            faissService.storeEmbeddingsFromFile(filePaths);

        } catch (Exception e) {
            log.error("Error storing embeddings", e);
            return ResponseEntity.status(500).body("Error storing embeddings");
        }

        return ResponseEntity.status(200).body("Stored embeddings");
    }

    @PostMapping("/storefile")
    public ResponseEntity<String> storeEmbeddings(@RequestParam("file") MultipartFile file) {
        Path tempFile = null;

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body("Please upload a file");
            }

            String originalFileName = file.getOriginalFilename();
            String suffix = getFileExtension(originalFileName);

            tempFile = Files.createTempFile("rag-upload-", suffix);

            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            faissService.storeEmbeddingsFromFile(tempFile.toString());

            return ResponseEntity.ok("Stored embeddings for file: " + originalFileName);

        } catch (Exception e) {
            log.error("Error storing embeddings", e);
            return ResponseEntity.status(500).body("Error storing embeddings");
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception e) {
                    log.warn("Could not delete temporary uploaded file: {}", tempFile, e);
                }
            }
        }
    }



    @GetMapping("/search")
    public ResponseEntity<String> search(@RequestParam String query)  {
        try {

            return ResponseEntity.status(200).body(faissService.search(query));

        } catch (Exception e) {
            log.error("Error searching", e);
            return ResponseEntity.status(500).body("Error storing embeddings");
        }

    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return ".tmp";
        }

        return fileName.substring(fileName.lastIndexOf("."));
    }


}