package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.entity.Question;
import com.questionbank.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping("/page")
    public Result<Page<Question>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long questionTypeId,
            @RequestParam(required = false) String keyword) {
        Page<Question> page = questionService.page(pageNum, pageSize, subjectId, questionTypeId, keyword);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Question> getById(@PathVariable Long id) {
        Question question = questionService.getById(id);
        return Result.success(question);
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody Question question) {
        questionService.save(question);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody Question question) {
        questionService.update(question);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        questionService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestParam String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        questionService.deleteBatch(idList);
        return Result.success();
    }
}
