package com.math.alstudymathjava.system.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.math.alstudymathjava.system.entity.dto.QuestionImportDTO;
import com.math.alstudymathjava.system.entity.math.MathKnowledgePoint;
import com.math.alstudymathjava.system.entity.math.MathQuestion;
import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;
import com.math.alstudymathjava.system.entity.user.PageResult;
import com.math.alstudymathjava.system.mapper.MathKnowledgePointMapper;
import com.math.alstudymathjava.system.mapper.MathQuestionAnalysisMapper;
import com.math.alstudymathjava.system.mapper.MathQuestionMapper;
import com.math.alstudymathjava.system.service.MathQuestionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 数学题目业务实现
 */
@Service
public class MathQuestionServiceImpl implements MathQuestionService {

    @Resource
    private MathQuestionMapper questionMapper;

    @Resource
    private MathQuestionAnalysisMapper analysisMapper; // 注入解析表 Mapper

    @Resource
    private MathKnowledgePointMapper knowledgePointMapper;

    /**
     * 新增题目（包含题干、选项 JSON、解析、思路）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addQuestion(MathQuestion mathQuestion, MathQuestionAnalysis analysis) {
        if (mathQuestion == null) {
            throw new IllegalArgumentException("题目信息不能为空");
        }

        LocalDateTime now = LocalDateTime.now();
        mathQuestion.setCreateTime(now);
        mathQuestion.setUpdateTime(now);
        if (mathQuestion.getIsPublished() == null) {
            mathQuestion.setIsPublished(0);
        }

        // 1. 插入题目主表
        int rows = questionMapper.insert(mathQuestion);

        // 2. 插入解析表（如果传了解析数据）
        if (analysis != null) {
            // 获取刚插入的主表自增 ID
            Long generatedId = mathQuestion.getId();
            analysis.setQuestionId(generatedId);
            analysis.setCreateTime(now);
            analysis.setUpdateTime(now);
            analysisMapper.insert(analysis);
        }

        // TODO: 如果有知识点关联表 (kpIds)，在这里一并插入

        return rows;
    }

    /**
     * 根据ID查询题目详情（包含选项、解析和知识点详细信息）
     */
    @Override
    public MathQuestion getQuestionById(Long id) {
        if (id == null) {
            return null;
        }

        // 1. 查主表
        MathQuestion question = questionMapper.selectById(id);
        if (question == null) {
            return null;
        }

        // 2. 查解析表，并组装到主实体中
        MathQuestionAnalysis analysis = analysisMapper.selectById(id);
        question.setQuestionAnalysis(analysis);

        // 3. 查知识点详情
        List<MathKnowledgePoint> kps = knowledgePointMapper.selectKpsByQuestionId(id);
        question.setKnowledgePoints(kps == null ? Collections.emptyList() : kps);

        return question;
    }

    /**
     * 更新题目（包含题干、选项、解析的覆盖更新）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateQuestion(MathQuestion mathQuestion, MathQuestionAnalysis analysis) {
        if (mathQuestion == null || mathQuestion.getId() == null) {
            throw new IllegalArgumentException("题目ID不能为空");
        }

        LocalDateTime now = LocalDateTime.now();
        mathQuestion.setUpdateTime(now);

        // 1. 更新主表
        int rows = questionMapper.update(mathQuestion);
        Long questionId = mathQuestion.getId();

        // 2. 更新或插入解析表 (存在则更新，不存在则插入)
        if (analysis != null) {
            analysis.setQuestionId(questionId);
            analysis.setUpdateTime(now);

            MathQuestionAnalysis exist = analysisMapper.selectById(questionId);
            if (exist != null) {
                analysisMapper.update(analysis);
            } else {
                analysis.setCreateTime(now);
                analysisMapper.insert(analysis);
            }
        }

        // TODO: 更新知识点关联（通常先删后插）

        return rows;
    }

    /**
     * 物理删除题目（级联删除解析和知识点关联）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteQuestion(Long id) {
        if (id == null) {
            return 0;
        }

        // 1. 删除解析表数据
        analysisMapper.deleteById(id);

        // TODO: 2. 删除知识点关联表数据

        // 3. 删除题目主表
        return questionMapper.deleteById(id);
    }

    /**
     * 批量物理删除题目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteBatchQuestions(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }

        // 1. 循环删除解析表数据
        for (Long id : ids) {
            analysisMapper.deleteById(id);
        }

        // TODO: 2. 批量删除知识点关联数据

        // 3. 批量删除题目主表
        return questionMapper.deleteBatchByIds(ids);
    }

    /**
     * 分页查询题目列表
     */
    @Override
    public PageResult<MathQuestion> getQuestionPageList(MathQuestion query) {
        Integer pageNum = query.getPageNum();
        Integer pageSize = query.getPageSize();
        int start = (pageNum - 1) * pageSize;
        query.setStart(start);

        PageResult<MathQuestion> pageResult = new PageResult<>();
        List<MathQuestion> records = questionMapper.selectPage(query);
        long total = questionMapper.countPage(query);

        pageResult.setRecords(records);
        pageResult.setTotal(total);
        return pageResult;
    }

    /**
     * 修改题目发布状态
     */
    @Override
    public int updatePublishStatus(Long id, Integer isPublished) {
        if (id == null) {
            return 0;
        }

        // 先查再改，避免全量更新把其它字段置空
        MathQuestion existing = questionMapper.selectById(id);
        if (existing == null) {
            throw new RuntimeException("题目不存在，ID=" + id);
        }

        existing.setIsPublished(isPublished);
        existing.setUpdateTime(LocalDateTime.now());
        return questionMapper.update(existing);
    }

    // 注入 ObjectMapper 用于转换 JSON
    @Resource
    private ObjectMapper objectMapper;

    /**
     * 【新增】AI 智能导入实现
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importAiQuestion(QuestionImportDTO dto) {
        if (dto == null || dto.getContent() == null) {
            throw new IllegalArgumentException("导入的题目信息不能为空");
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. 组装主表实体 (MathQuestion)
        MathQuestion mathQuestion = new MathQuestion();
        mathQuestion.setQuestionType(dto.getQuestionType());
        mathQuestion.setGrade(dto.getGrade());
        mathQuestion.setDifficulty(dto.getDifficulty());
        mathQuestion.setContent(dto.getContent());
        mathQuestion.setSource(dto.getSource());
        mathQuestion.setIsPublished(dto.getIsPublished() != null ? dto.getIsPublished() : 0);
        mathQuestion.setHasImage(0);
        mathQuestion.setImagePath("");
        mathQuestion.setCreateTime(now);
        mathQuestion.setUpdateTime(now);

        // 将 List 序列化为 JSON 字符串
        mathQuestion.setOptions(toJsonString(dto.getOptions()));

        // 2. 插入主表
        int rows = questionMapper.insert(mathQuestion);

        // 3. 组装并插入解析表 (MathQuestionAnalysis)
        MathQuestionAnalysis analysis = new MathQuestionAnalysis();
        analysis.setQuestionId(mathQuestion.getId()); // 获取自增主键
        analysis.setAnswer(dto.getAnswer());
        analysis.setAnalysis(dto.getAnalysis());
        analysis.setHints(toJsonString(dto.getHints()));
        analysis.setCreateTime(now);
        analysis.setUpdateTime(now);

        analysisMapper.insert(analysis);

        return rows;
    }

    /**
     * 辅助方法：安全地将对象转为 JSON 字符串
     */
    private String toJsonString(Object obj) {
        if (obj == null) return "[]";
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            e.printStackTrace();
            return "[]";
        }
    }
}