package com.med.homoeo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO documents(content, embedding)
            VALUES (:content, CAST(:embedding AS vector))
            """, nativeQuery = true)
    void saveDocument(
            @Param("content") String content,
            @Param("embedding") String embedding
    );

    @Query(value = """
            SELECT content
            FROM documents
            ORDER BY embedding <-> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<String> findNearestDocumentContents(
            @Param("embedding") String embedding,
            @Param("limit") int limit
    );

    @Query(value = """
            SELECT content
            FROM documents
            WHERE LOWER(content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            LIMIT 10
            """, nativeQuery = true)
    List<String> searchContentByKeyword(@Param("keyword") String keyword);
}