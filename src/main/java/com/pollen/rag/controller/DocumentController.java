package com.pollen.rag.controller;

import com.pollen.rag.common.ApiResponse;
import com.pollen.rag.document.ChunkEntity;
import com.pollen.rag.document.DocumentDtos;
import com.pollen.rag.document.DocumentEntity;
import com.pollen.rag.document.DocumentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文档管理接口：上传、列表、详情、分块预览、重建索引、删除。
 */
@RestController
@RequestMapping("/api/v1")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * 上传文档（multipart 文件），返回 docId 与初始状态；重复文件直接返回已存在记录。
     * <p>POST /api/v1/kbs/{kbId}/documents</p>
     */
    @PostMapping("/kbs/{kbId}/documents")
    public ApiResponse<DocumentDtos.UploadResult> upload(@PathVariable long kbId,
                                                         @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(documentService.upload(kbId, file));
    }

    /**
     * 知识库下的文档列表（分页，可按状态过滤）。
     * <p>GET /api/v1/kbs/{kbId}/documents</p>
     */
    @GetMapping("/kbs/{kbId}/documents")
    public ApiResponse<DocumentDtos.PageResult<DocumentEntity>> list(
            @PathVariable long kbId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(documentService.list(kbId, status, page, size));
    }

    /**
     * 单个文档详情（状态、分块数、已索引数、错误信息等）。
     * <p>GET /api/v1/documents/{id}</p>
     */
    @GetMapping("/documents/{id}")
    public ApiResponse<DocumentEntity> detail(@PathVariable long id) {
        return ApiResponse.ok(documentService.detail(id));
    }

    /**
     * 文档的分块预览（调分块参数时用来查看切分结果）。
     * <p>GET /api/v1/documents/{id}/chunks</p>
     */
    @GetMapping("/documents/{id}/chunks")
    public ApiResponse<DocumentDtos.PageResult<ChunkEntity>> chunks(
            @PathVariable long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(documentService.chunks(id, page, size));
    }

    /**
     * 重建文档索引（先删旧向量与分块，再重新解析入库）。
     * <p>POST /api/v1/documents/{id}/reindex</p>
     */
    @PostMapping("/documents/{id}/reindex")
    public ApiResponse<DocumentDtos.UploadResult> reindex(@PathVariable long id) {
        return ApiResponse.ok(documentService.reindex(id));
    }

    /**
     * 删除文档（同时删除其向量索引、分块与本地文件）。
     * <p>DELETE /api/v1/documents/{id}</p>
     */
    @DeleteMapping("/documents/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable long id) {
        documentService.delete(id);
        return ApiResponse.ok(Map.of("id", id, "deleted", true));
    }
}
