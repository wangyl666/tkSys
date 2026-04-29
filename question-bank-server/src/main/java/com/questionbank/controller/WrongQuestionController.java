package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.entity.Question;
import com.questionbank.entity.WrongQuestion;
import com.questionbank.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wrong-question")
public class WrongQuestionController {

    @Autowired
    private WrongQuestionService wrongQuestionService;

    @GetMapping("/list")
    public Result<Page<WrongQuestion>> getWrongQuestions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long questionTypeId,
            @RequestParam(required = false) Boolean isMastered) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        
        Page<WrongQuestion> page = wrongQuestionService.getWrongQuestions(pageNum, pageSize, userId, subjectId, questionTypeId, isMastered);
        return Result.success(page);
    }

    @PostMapping("/mark-mastered/{questionId}")
    public Result<Void> markAsMastered(@PathVariable Long questionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        
        wrongQuestionService.markAsMastered(userId, questionId);
        return Result.success();
    }

    @GetMapping("/for-practice")
    public Result<List<Question>> getWrongQuestionsForPractice(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long questionTypeId,
            @RequestParam(required = false) Integer count) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        
        List<Question> questions = wrongQuestionService.getWrongQuestionsForPractice(userId, subjectId, questionTypeId, count);
        return Result.success(questions);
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
