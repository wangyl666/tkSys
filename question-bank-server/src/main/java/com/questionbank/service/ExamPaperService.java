package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.dto.ExamPaperDTO;
import com.questionbank.entity.ExamPaper;
import com.questionbank.entity.Question;

import java.util.List;

public interface ExamPaperService {

    Page<ExamPaper> page(Integer pageNum, Integer pageSize, Long subjectId, String keyword);

    ExamPaper getById(Long id);

    List<Question> getQuestionsByExamPaperId(Long examPaperId);

    void save(ExamPaperDTO examPaperDTO, Long userId);

    void update(ExamPaperDTO examPaperDTO);

    void deleteById(Long id);

    void updateStatus(Long id, Integer status);
}
