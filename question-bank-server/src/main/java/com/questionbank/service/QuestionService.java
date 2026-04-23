package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.Question;

import java.util.List;

public interface QuestionService {

    Page<Question> page(Integer pageNum, Integer pageSize, Long subjectId, Long questionTypeId, String keyword);

    Question getById(Long id);

    void save(Question question);

    void update(Question question);

    void deleteById(Long id);

    void deleteBatch(List<Long> ids);

    long countBySubjectId(Long subjectId);

    long countByQuestionTypeId(Long questionTypeId);
}
