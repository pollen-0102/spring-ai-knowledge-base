package com.pollen.rag.chat;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 会话/消息/引用/日志相关的 MyBatis Mapper。SQL 见 resources/mapper/ChatMapper.xml。
 */
public interface ChatMapper {

    long createSession(@Param("kbId") long kbId,
                       @Param("userId") String userId,
                       @Param("title") String title);

    Optional<ChatDtos.SessionView> findSession(@Param("id") long id);

    long insertMessage(@Param("sessionId") long sessionId,
                       @Param("role") String role,
                       @Param("content") String content,
                       @Param("structuredJson") String structuredJson,
                       @Param("refused") boolean refused);

    List<ChatDtos.MessageView> recentMessages(@Param("sessionId") long sessionId, @Param("limit") int limit);

    List<ChatDtos.MessageView> messages(@Param("sessionId") long sessionId);

    void insertCitation(@Param("messageId") long messageId, @Param("citation") Citation citation);

    void insertLog(RetrievalLog log);

    /**
     * 检索日志参数对象（与 XML 中的 insertLog 对应）。
     */
    record RetrievalLog(String requestId,
                        Long sessionId,
                        long kbId,
                        String question,
                        String rewrittenQuery,
                        int denseHits,
                        int sparseHits,
                        int fusedHits,
                        Double topScore,
                        String usedChunksJson,
                        Integer promptTokens,
                        Integer completionTokens,
                        Integer totalTokens,
                        String model,
                        int retrievalMs,
                        int llmMs,
                        int latencyMs,
                        boolean refused) {
    }
}
