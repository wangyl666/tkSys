package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.dto.ExamPublishDTO;
import com.questionbank.entity.ExamPublish;
import com.questionbank.entity.Question;

import java.util.List;

public interface ExamPublishService {

    Page<ExamPublish> page(Integer pageNum, Integer pageSize, Long examPaperId, String keyword, Integer status);

    Page<ExamPublish> getPublishedExams(Integer pageNum, Integer pageSize, Long studentId);

    ExamPublish getById(Long id);

    void save(ExamPublishDTO dto, Long userId);

    void update(ExamPublishDTO dto);

    void deleteById(Long id);

    void publish(Long id);

    void endExam(Long id);

    List<Question> getExamQuestions(Long examPublishId);
}
