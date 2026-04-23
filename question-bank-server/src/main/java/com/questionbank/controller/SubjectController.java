package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.entity.Subject;
import com.questionbank.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subject")
public class SubjectController {

    @Autowired
    private SubjectService subjectService;

    @GetMapping("/list")
    public Result<List<Subject>> list() {
        List<Subject> list = subjectService.listAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Subject>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        Page<Subject> page = subjectService.page(pageNum, pageSize, name);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Subject> getById(@PathVariable Long id) {
        Subject subject = subjectService.getById(id);
        return Result.success(subject);
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody Subject subject) {
        subjectService.save(subject);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody Subject subject) {
        subjectService.update(subject);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        subjectService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestParam String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        subjectService.deleteBatch(idList);
        return Result.success();
    }
}
