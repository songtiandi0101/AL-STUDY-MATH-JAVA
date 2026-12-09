package com.math.alstudymathjava.system.service;

import com.math.alstudymathjava.system.entity.dto.QuestionImportDTO;
import com.math.alstudymathjava.system.entity.math.MathQuestion;
import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;
import com.math.alstudymathjava.system.entity.user.PageResult;
import java.util.List;

/**
 * 数学题目业务接口
 */
public interface MathQuestionService {

    /**
     * 新增题目（包含题干、选项 JSON、解析、思路和知识点关联）
     * @param mathQuestion 题目实体（内含 options 的 JSON 字符串 和 kpIds）
     * @param analysis 解析实体（内含 answer, analysis, hints 的 JSON 字符串）
     * @return 影响行数
     */
    int addQuestion(MathQuestion mathQuestion, MathQuestionAnalysis analysis);

    /**
     * 根据ID查询题目详情（包含选项、解析和知识点详细信息，用于前端回显/预览）
     * @param id 题目ID
     * @return 题目完整信息（包含解析数据）
     */
    MathQuestion getQuestionById(Long id);

    /**
     * 更新题目（包含题干、选项、解析和知识点关联的覆盖更新）
     * @param mathQuestion 题目实体
     * @param analysis 解析实体
     * @return 影响行数
     */
    int updateQuestion(MathQuestion mathQuestion, MathQuestionAnalysis analysis);

    /**
     * 物理删除题目
     * 注意：需级联删除解析表（math_question_analysis）和知识点关联表数据
     * @param id 题目ID
     * @return 影响行数
     */
    int deleteQuestion(Long id);

    /**
     * 批量物理删除题目
     * 注意：需级联删除解析表（math_question_analysis）和知识点关联表数据
     * @param ids 题目ID列表
     * @return 影响行数
     */
    int deleteBatchQuestions(List<Long> ids);

    // ==================== ⭐ 核心：分页与列表查询 ====================

    /**
     * 分页查询题目列表（支持按年级、题型、难度、关键字模糊搜索等）
     * 注意：列表查询通常不需要查全部解析，但如果前端列表需要展示答案，则 MyBatis 需做 LEFT JOIN
     * @param query 查询参数封装体
     * @return 分页结果
     */
    PageResult<MathQuestion> getQuestionPageList(MathQuestion query);

    /**
     * 修改题目发布状态（上架/下架）
     * @param id 题目ID
     * @param isPublished 发布状态：0草稿, 1已发布
     * @return 影响行数
     */
    int updatePublishStatus(Long id, Integer isPublished);

    /**
     * 【新增】AI 智能导入题目
     * @param dto 前端传来的结构化数据
     * @return 影响行数
     */
    int importAiQuestion(QuestionImportDTO dto);
}