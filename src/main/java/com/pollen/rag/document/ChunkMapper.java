package com.pollen.rag.document;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分块表（chunk）的 MyBatis Mapper。SQL 见 resources/mapper/ChunkMapper.xml。
 */
public interface ChunkMapper {

    long insert(@Param("docId") long docId,
                @Param("kbId") long kbId,
                @Param("chunkIndex") int chunkIndex,
                @Param("content") String content,
                @Param("contentHash") String contentHash,
                @Param("tokenEstimate") int tokenEstimate,
                @Param("pageNo") Integer pageNo,
                @Param("vectorId") String vectorId);

    List<ChunkEntity> pageByDoc(@Param("docId") long docId,
                                @Param("limit") int limit,
                                @Param("offset") int offset);

    long countByDoc(@Param("docId") long docId);

    List<ChunkView> findViewsByKb(@Param("kbId") long kbId);

    List<ChunkView> findAllViews();

    List<String> vectorIdsByDoc(@Param("docId") long docId);

    List<String> vectorIdsByKb(@Param("kbId") long kbId);

    void markIndexed(@Param("ids") List<Long> ids);

    void markFailed(@Param("ids") List<Long> ids);

    void deleteByDoc(@Param("docId") long docId);

    long countAll();

    long countByKb(@Param("kbId") long kbId);
}
