package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.Question;
import com.questionbank.entity.WrongQuestion;

import java.util.List;

public interface WrongQuestionService {

    void recordWrongQuestion(Long userId, Long questionId, String userAnswer);

    void markAsMastered(Long userId, Long questionId);

    Page<WrongQuestion> getWrongQuestions(Integer pageNum, Integer pageSize, Long userId, Long subjectId, Long questionTypeId, Boolean isMastered);

    List<Question> getWrongQuestionsForPractice(Long userId, Long subjectId, Long questionTypeId, Integer count);

    WrongQuestion getByUserIdAndQuestionId(Long userId, Long questionId);
}
