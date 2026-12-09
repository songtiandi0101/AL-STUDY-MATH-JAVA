package com.math.alstudymathjava.system.entity.math;

import lombok.Data;

/**
 * 题目选项实体（仅用于数据传输和 JSON 解析）
 */
@Data
public class MathQuestionOption {
    /**
     * 选项标签，如 A, B, C, D
     */
    private String optionLabel;

    /**
     * 选项内容（支持 LaTeX）
     */
    private String optionContent;

    /**
     * 是否正确答案：1是，0否
     */
    private Integer isCorrect;

    /**
     * 排序
     */
    private Integer sortOrder;
}