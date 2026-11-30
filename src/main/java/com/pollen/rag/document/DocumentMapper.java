package com.pollen.rag.document;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 文档表（document）的 MyBatis Mapper。SQL 见 resources/mapper/DocumentMapper.xml。
 */
public interface DocumentMapper {

    long insert(@Param("kbId") long kbId,
                @Param("fileName") String fileName,
                @Param("fileType") String fileType,
                @Param("storagePath") String storagePath,
                @Param("fileSize") long fileSize,
                @Param("fileHash") String fileHash,
                @Param("aclScope") String aclScope);

    Optional<DocumentEntity> findById(@Param("id") long id);

    Optional<DocumentEntity> findByHash(@Param("kbId") long kbId, @Param("fileHash") String fileHash);

    List<DocumentEntity> list(@Param("kbId") long kbId,
                              @Param("status") String status,
                              @Param("limit") int limit,
                              @Param("offset") int offset);

    long countByKb(@Param("kbId") long kbId);

    void updateStatus(@Param("id") long id, @Param("status") String status);

    void updateParsed(@Param("id") long id, @Param("status") String status, @Param("charCount") int charCount);

    void updateChunks(@Param("id") long id, @Param("status") String status, @Param("chunkCount") int chunkCount);

    void updateReady(@Param("id") long id,
                     @Param("chunkCount") int chunkCount,
                     @Param("indexedCount") int indexedCount,
                     @Param("charCount") int charCount);

    void updateFailed(@Param("id") long id, @Param("errorMsg") String errorMsg, @Param("retryCount") int retryCount);

    void updateRetryCount(@Param("id") long id, @Param("retryCount") int retryCount);

    void deleteById(@Param("id") long id);
}
