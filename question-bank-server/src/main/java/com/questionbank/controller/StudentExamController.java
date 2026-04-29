package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.dto.StudentExamSubmitDTO;
import com.questionbank.entity.Question;
import com.questionbank.entity.StudentExamAnswer;
import com.questionbank.entity.StudentExamRecord;
import com.questionbank.service.StudentExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/student-exam")
public class StudentExamController {

    @Autowired
    private StudentExamService studentExamService;

    @GetMapping("/my-exams")
    public Result<Page<StudentExamRecord>> getMyExams(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long studentId = getCurrentUserId(authentication);
        Page<StudentExamRecord> page = studentExamService.getMyExams(pageNum, pageSize, studentId, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<StudentExamRecord> getById(@PathVariable Long id) {
        StudentExamRecord record = studentExamService.getById(id);
        return Result.success(record);
    }

    @PostMapping("/start/{examPublishId}")
    public Result<StudentExamRecord> startExam(@PathVariable Long examPublishId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long studentId = getCurrentUserId(authentication);
        StudentExamRecord record = studentExamService.startExam(examPublishId, studentId);
        return Result.success(record);
    }

    @PostMapping("/submit")
    public Result<StudentExamRecord> submitExam(@Valid @RequestBody StudentExamSubmitDTO dto) {
        StudentExamRecord record = studentExamService.submitExam(dto);
        return Result.success(record);
    }

    @GetMapping("/questions-with-answers/{studentExamRecordId}")
    public Result<List<Question>> getExamQuestionsWithAnswers(@PathVariable Long studentExamRecordId) {
        List<Question> questions = studentExamService.getExamQuestionsWithAnswers(studentExamRecordId);
        return Result.success(questions);
    }

    @GetMapping("/answers/{studentExamRecordId}")
    public Result<List<StudentExamAnswer>> getExamAnswers(@PathVariable Long studentExamRecordId) {
        List<StudentExamAnswer> answers = studentExamService.getExamAnswers(studentExamRecordId);
        return Result.success(answers);
    }

    @GetMapping("/records-by-publish/{examPublishId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<StudentExamRecord>> getExamRecordsByPublishId(
            @PathVariable Long examPublishId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<StudentExamRecord> page = studentExamService.getExamRecordsByPublishId(pageNum, pageSize, examPublishId);
        return Result.success(page);
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.questionbank.entity.User) {
            return ((com.questionbank.entity.User) principal).getId();
        }
        return null;
    }
}
