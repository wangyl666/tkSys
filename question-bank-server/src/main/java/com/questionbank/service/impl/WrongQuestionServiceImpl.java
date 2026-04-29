package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.Question;
import com.questionbank.entity.WrongQuestion;
import com.questionbank.mapper.QuestionMapper;
import com.questionbank.mapper.WrongQuestionMapper;
import com.questionbank.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WrongQuestionServiceImpl implements WrongQuestionService {

    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordWrongQuestion(Long userId, Long questionId, String userAnswer) {
        if (userId == null || questionId == null) {
            return;
        }
        
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, userId)
               .eq(WrongQuestion::getQuestionId, questionId);
        
        WrongQuestion existing = wrongQuestionMapper.selectOne(wrapper);
        
        if (existing != null) {
            existing.setWrongCount(existing.getWrongCount() + 1);
            existing.setLastWrongTime(LocalDateTime.now());
            existing.setIsMastered(0);
            wrongQuestionMapper.updateById(existing);
        } else {
            Question question = questionMapper.selectById(questionId);
            if (question != null) {
                WrongQuestion wrongQuestion = new WrongQuestion();
                wrongQuestion.setUserId(userId);
                wrongQuestion.setQuestionId(questionId);
                wrongQuestion.setSubjectId(question.getSubjectId());
                wrongQuestion.setQuestionTypeId(question.getQuestionTypeId());
                wrongQuestion.setWrongCount(1);
                wrongQuestion.setLastWrongTime(LocalDateTime.now());
                wrongQuestion.setIsMastered(0);
                wrongQuestionMapper.insert(wrongQuestion);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsMastered(Long userId, Long questionId) {
        if (userId == null || questionId == null) {
            return;
        }
        
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, userId)
               .eq(WrongQuestion::getQuestionId, questionId);
        
        WrongQuestion existing = wrongQuestionMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setIsMastered(1);
            wrongQuestionMapper.updateById(existing);
        }
    }

    @Override
    public Page<WrongQuestion> getWrongQuestions(Integer pageNum, Integer pageSize, Long userId, Long subjectId, Long questionTypeId, Boolean isMastered) {
        Page<WrongQuestion> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(WrongQuestion::getUserId, userId);
        }
        if (subjectId != null) {
            wrapper.eq(WrongQuestion::getSubjectId, subjectId);
        }
        if (questionTypeId != null) {
            wrapper.eq(WrongQuestion::getQuestionTypeId, questionTypeId);
        }
        if (isMastered != null) {
            wrapper.eq(WrongQuestion::getIsMastered, isMastered ? 1 : 0);
        }
        wrapper.orderByDesc(WrongQuestion::getLastWrongTime);
        
        return wrongQuestionMapper.selectWrongQuestionWithDetails(page, wrapper);
    }

    @Override
    public List<Question> getWrongQuestionsForPractice(Long userId, Long subjectId, Long questionTypeId, Integer count) {
        if (userId == null) {
            return new ArrayList<>();
        }
        
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, userId)
               .eq(WrongQuestion::getIsMastered, 0);
        
        if (subjectId != null) {
            wrapper.eq(WrongQuestion::getSubjectId, subjectId);
        }
        if (questionTypeId != null) {
            wrapper.eq(WrongQuestion::getQuestionTypeId, questionTypeId);
        }
        wrapper.orderByDesc(WrongQuestion::getWrongCount)
               .orderByDesc(WrongQuestion::getLastWrongTime);
        
        List<WrongQuestion> wrongQuestions = wrongQuestionMapper.selectWrongQuestionWithDetails(wrapper);
        
        if (wrongQuestions == null || wrongQuestions.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> questionIds = wrongQuestions.stream()
                .map(WrongQuestion::getQuestionId)
                .collect(Collectors.toList());
        
        if (count != null && count > 0 && count < questionIds.size()) {
            Collections.shuffle(questionIds);
            questionIds = questionIds.subList(0, count);
        }
        
        if (questionIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        return questionMapper.selectQuestionsWithDetailsByIds(questionIds);
    }

    @Override
    public WrongQuestion getByUserIdAndQuestionId(Long userId, Long questionId) {
        if (userId == null || questionId == null) {
            return null;
        }
        
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, userId)
               .eq(WrongQuestion::getQuestionId, questionId);
        
        return wrongQuestionMapper.selectOne(wrapper);
    }
}
