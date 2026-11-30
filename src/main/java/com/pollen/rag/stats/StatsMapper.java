package com.pollen.rag.stats;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 检索日志统计的 MyBatis Mapper。SQL 见 resources/mapper/StatsMapper.xml。
 */
public interface StatsMapper {

    Map<String, Object> overview(@Param("kbId") Long kbId,
                                 @Param("from") String from,
                                 @Param("to") String to);

    List<Map<String, Object>> topMissed(@Param("kbId") Long kbId);
}
