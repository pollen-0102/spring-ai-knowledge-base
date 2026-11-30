package com.pollen.rag.kb;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 知识库表（kb）的 MyBatis Mapper。SQL 见 resources/mapper/KbMapper.xml。
 */
public interface KbMapper {

    long insert(@Param("name") String name,
                @Param("description") String description,
                @Param("embeddingModel") String embeddingModel,
                @Param("embeddingDim") int embeddingDim,
                @Param("chunkSize") int chunkSize,
                @Param("chunkOverlap") int chunkOverlap,
                @Param("topK") int topK,
                @Param("scoreThreshold") double scoreThreshold);

    Optional<Kb> findById(@Param("id") long id);

    List<KbView> list();

    void update(@Param("id") long id,
                @Param("name") String name,
                @Param("description") String description,
                @Param("chunkSize") int chunkSize,
                @Param("chunkOverlap") int chunkOverlap,
                @Param("topK") int topK,
                @Param("scoreThreshold") double scoreThreshold);

    void softDelete(@Param("id") long id);

    long count();
}
