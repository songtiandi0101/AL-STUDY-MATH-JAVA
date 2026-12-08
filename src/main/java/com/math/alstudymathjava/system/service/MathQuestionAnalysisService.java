package com.math.alstudymathjava.system.service;

import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;

/**
 * 数学题目解析业务接口
 */
public interface MathQuestionAnalysisService {

    /**
     * 根据题目ID获取解析详情
     * @param questionId 题目ID
     * @return 解析实体
     */
    MathQuestionAnalysis getAnalysisByQuestionId(Long questionId);

    /**
     * 独立新增题目解析
     * @param analysis 解析实体
     * @return 影响行数
     */
    int addAnalysis(MathQuestionAnalysis analysis);

    /**
     * 独立更新题目解析
     * @param analysis 解析实体（必须包含 questionId）
     * @return 影响行数
     */
    int updateAnalysis(MathQuestionAnalysis analysis);

    /**
     * 保存或更新解析（存在则更新，不存在则新增）
     * @param analysis 解析实体
     * @return 影响行数
     */
    int saveOrUpdateAnalysis(MathQuestionAnalysis analysis);

    /**
     * 根据题目ID物理删除解析
     * @param questionId 题目ID
     * @return 影响行数
     */
    int deleteAnalysisByQuestionId(Long questionId);

    /**
     * 获取题目的分步解题提示（学生端做题时使用）
     * @param questionId 题目ID
     * @return 解题思路 JSON 字符串
     */
    String getQuestionHints(Long questionId);
}