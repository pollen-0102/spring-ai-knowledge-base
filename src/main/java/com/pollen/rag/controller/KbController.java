package com.pollen.rag.controller;

import com.pollen.rag.common.ApiResponse;
import com.pollen.rag.kb.KbDtos;
import com.pollen.rag.kb.KbService;
import com.pollen.rag.kb.KbView;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 知识库管理接口。
 */
@RestController
@RequestMapping("/api/v1/kbs")
public class KbController {

    private final KbService kbService;

    public KbController(KbService kbService) {
        this.kbService = kbService;
    }

    /**
     * 创建知识库（名称、描述、向量模型、分块参数、topK、阈值）。
     * <p>POST /api/v1/kbs</p>
     */
    @PostMapping
    public ApiResponse<KbView> create(@Valid @RequestBody KbDtos.CreateKbRequest request) {
        return ApiResponse.ok(kbService.create(request));
    }

    /**
     * 知识库列表（含文档数、分块数）。
     * <p>GET /api/v1/kbs</p>
     */
    @GetMapping
    public ApiResponse<List<KbView>> list() {
        return ApiResponse.ok(kbService.list());
    }

    /**
     * 获取单个知识库详情。
     * <p>GET /api/v1/kbs/{id}</p>
     */
    @GetMapping("/{id}")
    public ApiResponse<KbView> get(@PathVariable long id) {
        return ApiResponse.ok(kbService.get(id));
    }

    /**
     * 更新知识库（改名、调分块大小、topK、阈值等）。
     * <p>PATCH /api/v1/kbs/{id}</p>
     */
    @PatchMapping("/{id}")
    public ApiResponse<KbView> update(@PathVariable long id,
                                      @Valid @RequestBody KbDtos.UpdateKbRequest request) {
        return ApiResponse.ok(kbService.update(id, request));
    }

    /**
     * 软删除知识库（同时清理其向量索引与 BM25 缓存）。
     * <p>DELETE /api/v1/kbs/{id}</p>
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable long id) {
        kbService.delete(id);
        return ApiResponse.ok(Map.of("id", id, "deleted", true));
    }
}
