package com.math.alstudymathjava.system.mapper;

import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;
import org.apache.ibatis.annotations.Param;

/**
 * 数学题目解析 Mapper 接口
 */
public interface MathQuestionAnalysisMapper {

    /**
     * 新增题目解析
     * @param analysis 解析实体
     * @return 影响行数
     */
    int insert(MathQuestionAnalysis analysis);

    /**
     * 更新题目解析
     * @param analysis 解析实体
     * @return 影响行数
     */
    int update(MathQuestionAnalysis analysis);

    /**
     * 根据题目ID删除解析
     * (注意：此处的 id 实际上对应数据库的 question_id 字段)
     * @param id 题目ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据题目ID查询解析
     * (注意：此处的 id 实际上对应数据库的 question_id 字段)
     * @param id 题目ID
     * @return 解析实体
     */
    MathQuestionAnalysis selectById(@Param("id") Long id);
}