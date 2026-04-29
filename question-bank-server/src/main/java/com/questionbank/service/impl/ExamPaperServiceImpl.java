package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.dto.ExamPaperDTO;
import com.questionbank.entity.ExamPaper;
import com.questionbank.entity.ExamPaperQuestion;
import com.questionbank.entity.Question;
import com.questionbank.mapper.ExamPaperMapper;
import com.questionbank.mapper.ExamPaperQuestionMapper;
import com.questionbank.mapper.QuestionMapper;
import com.questionbank.service.ExamPaperService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamPaperServiceImpl implements ExamPaperService {

    @Autowired
    private ExamPaperMapper examPaperMapper;

    @Autowired
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public Page<ExamPaper> page(Integer pageNum, Integer pageSize, Long subjectId, String keyword) {
        Page<ExamPaper> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaper::getIsDeleted, 0)
               .eq(ExamPaper::getStatus, 1);
        if (subjectId != null) {
            wrapper.eq(ExamPaper::getSubjectId, subjectId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ExamPaper::getTitle, keyword);
        }
        wrapper.orderByDesc(ExamPaper::getCreateTime);
        
        return examPaperMapper.selectExamPaperWithDetails(page, wrapper);
    }

    @Override
    public ExamPaper getById(Long id) {
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaper::getId, id)
               .eq(ExamPaper::getIsDeleted, 0);
        List<ExamPaper> papers = examPaperMapper.selectExamPaperWithDetails(wrapper);
        if (papers == null || papers.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return papers.get(0);
    }

    @Override
    public List<Question> getQuestionsByExamPaperId(Long examPaperId) {
        LambdaQueryWrapper<ExamPaperQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaperQuestion::getExamPaperId, examPaperId)
               .orderByAsc(ExamPaperQuestion::getSort);
        
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionMapper.selectList(wrapper);
        
        if (paperQuestions == null || paperQuestions.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> questionIds = paperQuestions.stream()
                .map(ExamPaperQuestion::getQuestionId)
                .collect(Collectors.toList());
        
        List<Question> questions = questionMapper.selectBatchIds(questionIds);
        
        if (questions == null || questions.isEmpty()) {
            return new ArrayList<>();
        }
        
        Map<Long, Question> questionMap = questions.stream()
                .filter(q -> q != null && q.getId() != null)
                .collect(Collectors.toMap(Question::getId, q -> q, (q1, q2) -> q1));
        
        List<Question> orderedQuestions = new ArrayList<>();
        for (Long questionId : questionIds) {
            Question question = questionMap.get(questionId);
            if (question != null) {
                orderedQuestions.add(question);
            }
        }
        
        return orderedQuestions;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(ExamPaperDTO examPaperDTO, Long userId) {
        validateExamPaperScores(examPaperDTO);
        
        ExamPaper examPaper = new ExamPaper();
        BeanUtils.copyProperties(examPaperDTO, examPaper);
        
        if (examPaperDTO.getQuestionTypeIds() != null && !examPaperDTO.getQuestionTypeIds().isEmpty()) {
            examPaper.setQuestionTypeIds(
                examPaperDTO.getQuestionTypeIds().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","))
            );
        }
        
        examPaper.setCreateUserId(userId);
        examPaper.setStatus(1);
        examPaperMapper.insert(examPaper);
        
        saveExamPaperQuestions(examPaper.getId(), examPaperDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ExamPaperDTO examPaperDTO) {
        ExamPaper existingPaper = examPaperMapper.selectById(examPaperDTO.getId());
        if (existingPaper == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        validateExamPaperScores(examPaperDTO);
        
        ExamPaper examPaper = new ExamPaper();
        BeanUtils.copyProperties(examPaperDTO, examPaper);
        
        if (examPaperDTO.getQuestionTypeIds() != null && !examPaperDTO.getQuestionTypeIds().isEmpty()) {
            examPaper.setQuestionTypeIds(
                examPaperDTO.getQuestionTypeIds().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","))
            );
        }
        
        examPaperMapper.updateById(examPaper);
        
        LambdaQueryWrapper<ExamPaperQuestion> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ExamPaperQuestion::getExamPaperId, examPaperDTO.getId());
        examPaperQuestionMapper.delete(deleteWrapper);
        
        saveExamPaperQuestions(examPaperDTO.getId(), examPaperDTO);
    }

    private void validateExamPaperScores(ExamPaperDTO examPaperDTO) {
        if (examPaperDTO.getQuestionIds() == null || examPaperDTO.getQuestionIds().isEmpty()) {
            return;
        }
        
        List<Question> questions = questionMapper.selectBatchIds(examPaperDTO.getQuestionIds());
        if (questions == null || questions.isEmpty()) {
            return;
        }
        
        int questionsTotalScore = questions.stream()
                .filter(q -> q != null && q.getScore() != null)
                .mapToInt(Question::getScore)
                .sum();
        
        if (examPaperDTO.getTotalScore() == null) {
            throw new BusinessException("试卷总分不能为空");
        }
        
        if (!examPaperDTO.getTotalScore().equals(questionsTotalScore)) {
            throw new BusinessException("试卷总分必须与选择题目的总分一致（当前题目总分：" + questionsTotalScore + "分）");
        }
    }

    private void saveExamPaperQuestions(Long examPaperId, ExamPaperDTO examPaperDTO) {
        if (examPaperDTO.getQuestionIds() == null || examPaperDTO.getQuestionIds().isEmpty()) {
            return;
        }
        
        for (int i = 0; i < examPaperDTO.getQuestionIds().size(); i++) {
            ExamPaperQuestion paperQuestion = new ExamPaperQuestion();
            paperQuestion.setExamPaperId(examPaperId);
            paperQuestion.setQuestionId(examPaperDTO.getQuestionIds().get(i));
            paperQuestion.setSort(i);
            
            if (examPaperDTO.getQuestionScores() != null && i < examPaperDTO.getQuestionScores().size()) {
                paperQuestion.setScore(examPaperDTO.getQuestionScores().get(i));
            } else {
                paperQuestion.setScore(0);
            }
            
            examPaperQuestionMapper.insert(paperQuestion);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        examPaperMapper.deleteById(id);
        
        LambdaQueryWrapper<ExamPaperQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaperQuestion::getExamPaperId, id);
        examPaperQuestionMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        ExamPaper examPaper = examPaperMapper.selectById(id);
        if (examPaper == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        examPaper.setStatus(status);
        examPaperMapper.updateById(examPaper);
    }
}
