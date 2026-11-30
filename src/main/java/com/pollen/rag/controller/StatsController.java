package com.pollen.rag.controller;

import com.pollen.rag.common.ApiResponse;
import com.pollen.rag.stats.StatsMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计接口（可观测性）：调用量、token、延迟、拒答率、零命中问题。
 */
@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final StatsMapper statsMapper;

    public StatsController(StatsMapper statsMapper) {
        this.statsMapper = statsMapper;
    }

    /**
     * 调用统计概览：调用量、token、平均延迟、P95 延迟、拒答率。
     * 可按 kbId、时间区间过滤。
     * <p>GET /api/v1/stats/overview</p>
     */
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview(
            @RequestParam(required = false) Long kbId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        Map<String, Object> row = statsMapper.overview(kbId, from, to);
        long calls = number(row.get("calls")).longValue();
        long tokens = number(row.get("tokens")).longValue();
        long refused = number(row.get("refused")).longValue();
        double avgLatency = number(row.get("avg_latency")).doubleValue();
        double p95Latency = number(row.get("p95_latency")).doubleValue();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("calls", calls);
        result.put("tokens", tokens);
        result.put("avgLatencyMs", Math.round(avgLatency * 10.0) / 10.0);
        result.put("p95LatencyMs", Math.round(p95Latency * 10.0) / 10.0);
        result.put("refused", refused);
        result.put("refusalRate", calls == 0 ? 0 : Math.round(refused * 10000.0 / calls) / 10000.0);
        return ApiResponse.ok(result);
    }

    /**
     * 高频零命中 / 被拒答问题 Top10（用来补文档、优化检索）。
     * <p>GET /api/v1/stats/top-missed</p>
     */
    @GetMapping("/top-missed")
    public ApiResponse<List<Map<String, Object>>> topMissed(@RequestParam(required = false) Long kbId) {
        return ApiResponse.ok(statsMapper.topMissed(kbId));
    }

    private Number number(Object value) {
        return value instanceof Number n ? n : 0;
    }
}
