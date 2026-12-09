package com.math.alstudymathjava.system.controller;

import com.math.alstudymathjava.system.entity.dto.QuestionImportDTO;
import com.math.alstudymathjava.system.entity.math.MathQuestion;
import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;
import com.math.alstudymathjava.system.entity.user.PageResult;
import com.math.alstudymathjava.system.service.MathQuestionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/questions/question")
public class MathQuestionController {

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private MathQuestionService mathQuestionService;

    /**
     * 接收前端传参的内部 DTO
     * 继承 MathQuestion 以包含主表字段（如 content, options, kpIds 等）
     * 同时包含解析表字段（answer, analysis, hints）
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class QuestionDTO extends MathQuestion {
        private String answer;
        private String analysis;
        private String hints; // 前端传过来的思路 JSON 字符串
    }

    /**
     * 新增题目（包含题干、选项、解析和知识点关联）
     */
    @PostMapping("/add")
    public String add(@RequestBody QuestionDTO dto) {
        try {
            // 1. 组装主表实体
            MathQuestion mathQuestion = new MathQuestion();
            // 使用 Spring BeanUtils 或者 Hutool 的 BeanUtil 拷贝同名属性
            org.springframework.beans.BeanUtils.copyProperties(dto, mathQuestion);

            // 2. 组装解析表实体
            MathQuestionAnalysis analysis = new MathQuestionAnalysis();
            analysis.setAnswer(dto.getAnswer());
            analysis.setAnalysis(dto.getAnalysis());
            analysis.setHints(dto.getHints());

            int rows = mathQuestionService.addQuestion(mathQuestion, analysis);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 根据ID查询题目详情（包含选项、解析和知识点详细信息）
     * 注意：返回的 MathQuestion 对象中已经内置了 questionAnalysis 字段
     */
    @GetMapping("/get/{id}")
    public MathQuestion getById(@PathVariable("id") Long id) {
        return mathQuestionService.getQuestionById(id);
    }

    /**
     * 更新题目（包含题干、选项、解析的覆盖更新）
     */
    @PutMapping("/update")
    public String update(@RequestBody QuestionDTO dto) {
        try {
            if (dto.getId() == null) {
                return "题目ID不能为空";
            }

            // 1. 组装主表实体
            MathQuestion mathQuestion = new MathQuestion();
            org.springframework.beans.BeanUtils.copyProperties(dto, mathQuestion);

            // 2. 组装解析表实体
            MathQuestionAnalysis analysis = new MathQuestionAnalysis();
            analysis.setQuestionId(dto.getId());
            analysis.setAnswer(dto.getAnswer());
            analysis.setAnalysis(dto.getAnalysis());
            analysis.setHints(dto.getHints());

            // 调用 Service 更新两张表
            int rows = mathQuestionService.updateQuestion(mathQuestion, analysis);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 物理删除题目（级联删除解析和知识点关联）
     */
    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id) {
        try {
            int rows = mathQuestionService.deleteQuestion(id);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 批量物理删除题目
     */
    @DeleteMapping("/deleteBatch")
    public String deleteBatch(@RequestBody List<Long> ids) {
        try {
            int rows = mathQuestionService.deleteBatchQuestions(ids);
            return rows >= 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 分页查询题目列表（支持按年级、题型、难度、关键字模糊搜索等）
     */
    @GetMapping("/list")
    public PageResult<MathQuestion> list(MathQuestion query) {
        return mathQuestionService.getQuestionPageList(query);
    }

    /**
     * 修改题目发布状态（上架/下架）
     */
    @PutMapping("/publish/{id}")
    public String updatePublishStatus(@PathVariable("id") Long id,
                                      @RequestParam("isPublished") Integer isPublished) {
        try {
            int rows = mathQuestionService.updatePublishStatus(id, isPublished);
            return rows > 0 ? "success" : "fail";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 【AI 导入专属接口】极简版
     */
    @PostMapping("/ai-import")
    public String aiImport(@RequestBody QuestionImportDTO dto) {
        try {
            int rows = mathQuestionService.importAiQuestion(dto);
            return rows > 0 ? "success" : "fail";
        } catch (Exception e) {
            e.printStackTrace();
            return "导入失败: " + e.getMessage();
        }
    }

}