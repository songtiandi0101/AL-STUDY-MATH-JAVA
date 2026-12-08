package com.math.alstudymathjava.system.entity.math;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数学题目解析实体类 (从表)
 */
@Data
public class MathQuestionAnalysis {

    /**
     * 关联的主表题目ID (主键，与 MathQuestion 的 id 对应)
     */
    private Long questionId;

    /**
     * 标准答案
     */
    private String answer;

    /**
     * 答案解析步骤
     */
    private String analysis;

    /**
     * 解题思路 (JSON数组字符串)
     * 例如: ["思路第一步...", "思路第二步..."]
     */
    private String hints;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}