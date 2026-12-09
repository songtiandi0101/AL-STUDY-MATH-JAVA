package com.math.alstudymathjava.system.entity.dto;

import com.math.alstudymathjava.system.entity.math.MathQuestionOption;
import lombok.Data;
import java.util.List;

/**
 * AI 智能导入题目 DTO
 * 用于接收前端传来的原生数组数据
 */
@Data
public class QuestionImportDTO {

    // ================= 主表字段 =================

    private Integer questionType;
    private String grade;
    private Integer difficulty;
    private String content;
    private String source;
    private Integer isPublished;

    /**
     * 选项列表 (接收前端传来的 JSON 数组)
     */
    private List<MathQuestionOption> options;


    // ================= 解析表字段 =================

    /**
     * 标准答案
     */
    private String answer;

    /**
     * 答案解析步骤
     */
    private String analysis;

    /**
     * 分步解题思路列表 (接收前端传来的 JSON 数组)
     */
    private List<String> hints;
}