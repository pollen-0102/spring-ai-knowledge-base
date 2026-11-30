package com.pollen.rag.controller;

import com.pollen.rag.chat.ChatDtos;
import com.pollen.rag.chat.ChatService;
import com.pollen.rag.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 问答与会话接口。
 */
@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 流式问答（SSE）：检索 → 组装上下文 → 大模型流式生成 → 返回引用与置信度。
     * 事件序列：meta → delta → citation → done。
     * <p>POST /api/v1/kbs/{kbId}/chat（Accept: text/event-stream）</p>
     */
    @PostMapping(value = "/kbs/{kbId}/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@PathVariable long kbId,
                           @Valid @RequestBody ChatDtos.ChatRequest request,
                           @RequestHeader(value = "X-User-Id", defaultValue = "demo") String userId) {
        return chatService.chat(kbId, request, userId);
    }

    /**
     * 会话历史消息列表（按时间正序）。
     * <p>GET /api/v1/sessions/{id}/messages</p>
     */
    @GetMapping("/sessions/{id}/messages")
    public ApiResponse<List<ChatDtos.MessageView>> messages(@PathVariable long id) {
        return ApiResponse.ok(chatService.messages(id));
    }
}
