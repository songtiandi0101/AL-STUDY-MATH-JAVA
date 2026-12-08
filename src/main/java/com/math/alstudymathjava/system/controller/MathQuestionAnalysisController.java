package com.math.alstudymathjava.system.controller;

import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;
import com.math.alstudymathjava.system.service.MathQuestionAnalysisService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数学题目解析 Controller
 */
@RestController
@RequestMapping("/questions/analysis")
public class MathQuestionAnalysisController {

    @Resource
    private MathQuestionAnalysisService analysisService;

    /**
     * 根据题目ID获取完整的解析详情（包含答案、解析、思路）
     * 对应场景：后台管理回显、或者独立查询某题的解析
     */
    @GetMapping("/get/{questionId}")
    public MathQuestionAnalysis getAnalysisByQuestionId(@PathVariable("questionId") Long questionId) {
        return analysisService.getAnalysisByQuestionId(questionId);
    }

    /**
     * 根据题目ID获取分步解题提示（仅返回 hints 数组，供前端做题时逐级展开）
     * 对应场景：学生端做题时点击“查看提示”
     */
    @GetMapping("/hints/{questionId}")
    public String getQuestionHints(@PathVariable("questionId") Long questionId) {
        return analysisService.getQuestionHints(questionId);
    }

    /**
     * 独立新增题目解析
     * 对应场景：原本题目没有解析，后来需要补录
     */
    @PostMapping("/add")
    public String addAnalysis(@RequestBody MathQuestionAnalysis analysis) {
        try {
            if (analysis.getQuestionId() == null) {
                return "题目ID不能为空";
            }
            int rows = analysisService.addAnalysis(analysis);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 独立更新题目解析
     * 对应场景：后台单独修改答案或解析（不修改题干）
     */
    @PutMapping("/update")
    public String updateAnalysis(@RequestBody MathQuestionAnalysis analysis) {
        try {
            if (analysis.getQuestionId() == null) {
                return "题目ID不能为空";
            }
            int rows = analysisService.updateAnalysis(analysis);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 保存或更新题目解析（存在则更新，不存在则新增）
     * 对应场景：保存 AI 自动生成的解析结果
     */
    @PostMapping("/saveOrUpdate")
    public String saveOrUpdateAnalysis(@RequestBody MathQuestionAnalysis analysis) {
        try {
            if (analysis.getQuestionId() == null) {
                return "题目ID不能为空";
            }
            int rows = analysisService.saveOrUpdateAnalysis(analysis);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 根据题目ID物理删除解析
     * 对应场景：后台清理脏数据或误操作撤销
     */
    @DeleteMapping("/delete/{questionId}")
    public String deleteAnalysis(@PathVariable("questionId") Long questionId) {
        try {
            int rows = analysisService.deleteAnalysisByQuestionId(questionId);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }
}