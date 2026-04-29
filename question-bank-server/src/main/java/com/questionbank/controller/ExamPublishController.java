package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.dto.ExamPublishDTO;
import com.questionbank.entity.ExamPublish;
import com.questionbank.entity.Question;
import com.questionbank.service.ExamPublishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/exam-publish")
public class ExamPublishController {

    @Autowired
    private ExamPublishService examPublishService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<ExamPublish>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long examPaperId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<ExamPublish> page = examPublishService.page(pageNum, pageSize, examPaperId, keyword, status);
        return Result.success(page);
    }

    @GetMapping("/published")
    public Result<Page<ExamPublish>> getPublishedExams(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long studentId = getCurrentUserId(authentication);
        Page<ExamPublish> page = examPublishService.getPublishedExams(pageNum, pageSize, studentId);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<ExamPublish> getById(@PathVariable Long id) {
        ExamPublish examPublish = examPublishService.getById(id);
        return Result.success(examPublish);
    }

    @GetMapping("/questions/{id}")
    public Result<List<Question>> getQuestions(@PathVariable Long id) {
        List<Question> questions = examPublishService.getExamQuestions(id);
        return Result.success(questions);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> save(@Valid @RequestBody ExamPublishDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        examPublishService.save(dto, userId);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> update(@Valid @RequestBody ExamPublishDTO dto) {
        examPublishService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> deleteById(@PathVariable Long id) {
        examPublishService.deleteById(id);
        return Result.success();
    }

    @PostMapping("/publish/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> publish(@PathVariable Long id) {
        examPublishService.publish(id);
        return Result.success();
    }

    @PostMapping("/end/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> endExam(@PathVariable Long id) {
        examPublishService.endExam(id);
        return Result.success();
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
