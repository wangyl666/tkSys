package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.dto.StudentExamSubmitDTO;
import com.questionbank.entity.Question;
import com.questionbank.entity.StudentExamAnswer;
import com.questionbank.entity.StudentExamRecord;

import java.util.List;

public interface StudentExamService {

    Page<StudentExamRecord> getMyExams(Integer pageNum, Integer pageSize, Long studentId, Integer status);

    StudentExamRecord getById(Long id);

    StudentExamRecord startExam(Long examPublishId, Long studentId);

    StudentExamRecord submitExam(StudentExamSubmitDTO dto);

    List<Question> getExamQuestionsWithAnswers(Long studentExamRecordId);

    List<StudentExamAnswer> getExamAnswers(Long studentExamRecordId);

    Page<StudentExamRecord> getExamRecordsByPublishId(Integer pageNum, Integer pageSize, Long examPublishId);
}
