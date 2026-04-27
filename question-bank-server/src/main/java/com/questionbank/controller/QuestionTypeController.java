package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.entity.QuestionType;
import com.questionbank.service.QuestionTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/question-type")
public class QuestionTypeController {

    @Autowired
    private QuestionTypeService questionTypeService;

    @GetMapping("/list")
    public Result<List<QuestionType>> list() {
        List<QuestionType> list = questionTypeService.listAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<QuestionType>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        Page<QuestionType> page = questionTypeService.page(pageNum, pageSize, name);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<QuestionType> getById(@PathVariable Long id) {
        QuestionType questionType = questionTypeService.getById(id);
        return Result.success(questionType);
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody QuestionType questionType) {
        questionTypeService.save(questionType);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody QuestionType questionType) {
        questionTypeService.update(questionType);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        questionTypeService.deleteById(id);
        return Result.success();
    }
}
