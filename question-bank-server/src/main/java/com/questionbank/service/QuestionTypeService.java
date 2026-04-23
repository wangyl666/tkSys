package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.QuestionType;

import java.util.List;

public interface QuestionTypeService {

    List<QuestionType> listAll();

    Page<QuestionType> page(Integer pageNum, Integer pageSize, String name);

    QuestionType getById(Long id);

    QuestionType getByCode(String code);

    void save(QuestionType questionType);

    void update(QuestionType questionType);

    void deleteById(Long id);

    boolean hasQuestions(Long questionTypeId);
}
