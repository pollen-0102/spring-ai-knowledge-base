package com.pollen.rag.prompt;

import com.pollen.rag.chat.PromptTemplate;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Prompt 模板表（prompt_template）的 MyBatis Mapper。SQL 见 resources/mapper/PromptMapper.xml。
 */
public interface PromptMapper {

    List<PromptTemplate> get(@Param("code") String code, @Param("kbId") long kbId);

    PromptTemplate findById(@Param("id") long id);

    List<PromptTemplate> list(@Param("kbId") long kbId);

    void disable(@Param("code") String code, @Param("kbId") long kbId);

    long insertTemplate(@Param("code") String code,
                        @Param("kbId") long kbId,
                        @Param("name") String name,
                        @Param("systemPrompt") String systemPrompt,
                        @Param("userPrompt") String userPrompt,
                        @Param("version") int version);

    int nextVersion(@Param("code") String code, @Param("kbId") long kbId);
}
