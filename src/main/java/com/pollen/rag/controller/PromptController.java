package com.pollen.rag.controller;

import com.pollen.rag.chat.PromptService;
import com.pollen.rag.chat.PromptTemplate;
import com.pollen.rag.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Prompt 模板管理接口。
 */
@RestController
@RequestMapping("/api/v1")
public class PromptController {

    private final PromptService promptService;

    public PromptController(PromptService promptService) {
        this.promptService = promptService;
    }

    /**
     * 知识库下的 Prompt 模板列表（含全局默认模板）。
     * <p>GET /api/v1/kbs/{kbId}/prompts</p>
     */
    @GetMapping("/kbs/{kbId}/prompts")
    public ApiResponse<List<PromptTemplate>> list(@PathVariable long kbId) {
        return ApiResponse.ok(promptService.list(kbId));
    }

    /**
     * 更新 Prompt 模板（版本 +1，旧版置为禁用，支持回滚）。
     * <p>PUT /api/v1/prompts/{id}</p>
     */
    @PutMapping("/prompts/{id}")
    public ApiResponse<PromptTemplate> update(@PathVariable long id,
                                              @Valid @RequestBody UpdatePromptRequest request) {
        return ApiResponse.ok(promptService.update(id, request.name(),
                request.systemPrompt(), request.userPrompt()));
    }

    /**
     * 用样例上下文渲染预览 Prompt（不改库，只返回渲染后的 system/user 文本）。
     * <p>POST /api/v1/prompts/{id}/preview</p>
     */
    @PostMapping("/prompts/{id}/preview")
    public ApiResponse<Map<String, String>> preview(@PathVariable long id,
                                                    @RequestBody PreviewRequest request) {
        return ApiResponse.ok(promptService.preview(id, request.context(), request.question(),
                request.history(), request.kbName()));
    }

    public record UpdatePromptRequest(
            @Size(max = 128) String name,
            @NotBlank String systemPrompt,
            @NotBlank String userPrompt) {
    }

    public record PreviewRequest(String context, String question, String history, String kbName) {
    }
}
