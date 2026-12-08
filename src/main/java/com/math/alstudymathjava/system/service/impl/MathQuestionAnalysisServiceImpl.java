package com.math.alstudymathjava.system.service.impl;

import com.math.alstudymathjava.system.entity.math.MathQuestionAnalysis;
import com.math.alstudymathjava.system.mapper.MathQuestionAnalysisMapper;
import com.math.alstudymathjava.system.service.MathQuestionAnalysisService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 数学题目解析业务实现
 */
@Service
public class MathQuestionAnalysisServiceImpl implements MathQuestionAnalysisService {

    @Resource
    private MathQuestionAnalysisMapper analysisMapper;

    /**
     * 根据题目ID获取解析详情
     */
    @Override
    public MathQuestionAnalysis getAnalysisByQuestionId(Long questionId) {
        if (questionId == null) {
            return null;
        }
        return analysisMapper.selectById(questionId);
    }

    /**
     * 独立新增题目解析
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addAnalysis(MathQuestionAnalysis analysis) {
        if (analysis == null || analysis.getQuestionId() == null) {
            throw new IllegalArgumentException("解析实体或题目ID不能为空");
        }

        // 校验是否已经存在，防止主键冲突
        MathQuestionAnalysis exist = analysisMapper.selectById(analysis.getQuestionId());
        if (exist != null) {
            throw new RuntimeException("该题目已存在解析记录，请使用更新接口");
        }

        LocalDateTime now = LocalDateTime.now();
        analysis.setCreateTime(now);
        analysis.setUpdateTime(now);

        return analysisMapper.insert(analysis);
    }

    /**
     * 独立更新题目解析
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAnalysis(MathQuestionAnalysis analysis) {
        if (analysis == null || analysis.getQuestionId() == null) {
            throw new IllegalArgumentException("更新解析时，题目ID不能为空");
        }

        // 如果存在才更新
        MathQuestionAnalysis exist = analysisMapper.selectById(analysis.getQuestionId());
        if (exist == null) {
            throw new RuntimeException("该题目的解析记录不存在，无法更新");
        }

        analysis.setUpdateTime(LocalDateTime.now());
        return analysisMapper.update(analysis);
    }

    /**
     * 保存或更新解析（存在则更新，不存在则新增）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveOrUpdateAnalysis(MathQuestionAnalysis analysis) {
        if (analysis == null || analysis.getQuestionId() == null) {
            return 0;
        }

        MathQuestionAnalysis exist = analysisMapper.selectById(analysis.getQuestionId());
        LocalDateTime now = LocalDateTime.now();

        if (exist != null) {
            // 存在则更新
            analysis.setUpdateTime(now);
            return analysisMapper.update(analysis);
        } else {
            // 不存在则新增
            analysis.setCreateTime(now);
            analysis.setUpdateTime(now);
            return analysisMapper.insert(analysis);
        }
    }

    /**
     * 根据题目ID物理删除解析
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteAnalysisByQuestionId(Long questionId) {
        if (questionId == null) {
            return 0;
        }
        return analysisMapper.deleteById(questionId);
    }

    /**
     * 获取题目的分步解题提示（学生端做题时使用）
     */
    @Override
    public String getQuestionHints(Long questionId) {
        if (questionId == null) {
            return null;
        }
        MathQuestionAnalysis analysis = analysisMapper.selectById(questionId);
        if (analysis != null) {
            return analysis.getHints();
        }
        return null;
    }
}