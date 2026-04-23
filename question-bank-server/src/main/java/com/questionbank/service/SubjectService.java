package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.Subject;

import java.util.List;

public interface SubjectService {

    List<Subject> listAll();

    Page<Subject> page(Integer pageNum, Integer pageSize, String name);

    Subject getById(Long id);

    void save(Subject subject);

    void update(Subject subject);

    void deleteById(Long id);

    void deleteBatch(List<Long> ids);

    boolean hasQuestions(Long subjectId);
}
