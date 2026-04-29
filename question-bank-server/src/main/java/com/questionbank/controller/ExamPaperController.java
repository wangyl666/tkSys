package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.dto.ExamPaperDTO;
import com.questionbank.entity.ExamPaper;
import com.questionbank.entity.Question;
import com.questionbank.service.ExamPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/exam-paper")
public class ExamPaperController {

    @Autowired
    private ExamPaperService examPaperService;

    @GetMapping("/page")
    public Result<Page<ExamPaper>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String keyword) {
        Page<ExamPaper> page = examPaperService.page(pageNum, pageSize, subjectId, keyword);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<ExamPaper> getById(@PathVariable Long id) {
        ExamPaper examPaper = examPaperService.getById(id);
        return Result.success(examPaper);
    }

    @GetMapping("/questions/{id}")
    public Result<List<Question>> getQuestions(@PathVariable Long id) {
        List<Question> questions = examPaperService.getQuestionsByExamPaperId(id);
        return Result.success(questions);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> save(@Valid @RequestBody ExamPaperDTO examPaperDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        examPaperService.save(examPaperDTO, userId);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> update(@Valid @RequestBody ExamPaperDTO examPaperDTO) {
        examPaperService.update(examPaperDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> deleteById(@PathVariable Long id) {
        examPaperService.deleteById(id);
        return Result.success();
    }

    @PostMapping("/status/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        examPaperService.updateStatus(id, status);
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
