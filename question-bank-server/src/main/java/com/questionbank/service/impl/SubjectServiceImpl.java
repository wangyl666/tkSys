package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.entity.Question;
import com.questionbank.entity.Subject;
import com.questionbank.mapper.QuestionMapper;
import com.questionbank.mapper.SubjectMapper;
import com.questionbank.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SubjectServiceImpl implements SubjectService {

    @Autowired
    private SubjectMapper subjectMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public List<Subject> listAll() {
        return subjectMapper.selectList(
                new LambdaQueryWrapper<Subject>()
                        .orderByDesc(Subject::getCreateTime)
        );
    }

    @Override
    public Page<Subject> page(Integer pageNum, Integer pageSize, String name) {
        Page<Subject> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Subject> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Subject::getName, name);
        }
        wrapper.orderByDesc(Subject::getCreateTime);
        
        return subjectMapper.selectPage(page, wrapper);
    }

    @Override
    public Subject getById(Long id) {
        Subject subject = subjectMapper.selectById(id);
        if (subject == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return subject;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Subject subject) {
        Subject exist = subjectMapper.selectOne(
                new LambdaQueryWrapper<Subject>()
                        .eq(Subject::getName, subject.getName())
        );
        if (exist != null) {
            throw new BusinessException(ResultCode.DATA_EXIST.getCode(), "科目名称已存在");
        }
        subjectMapper.insert(subject);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Subject subject) {
        Subject exist = subjectMapper.selectOne(
                new LambdaQueryWrapper<Subject>()
                        .eq(Subject::getName, subject.getName())
                        .ne(Subject::getId, subject.getId())
        );
        if (exist != null) {
            throw new BusinessException(ResultCode.DATA_EXIST.getCode(), "科目名称已存在");
        }
        subjectMapper.updateById(subject);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        if (hasQuestions(id)) {
            throw new BusinessException(ResultCode.DATA_RELATED.getCode(), "该科目下存在题目，无法删除");
        }
        subjectMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            if (hasQuestions(id)) {
                Subject subject = subjectMapper.selectById(id);
                throw new BusinessException(ResultCode.DATA_RELATED.getCode(), 
                        "科目[" + (subject != null ? subject.getName() : id) + "]下存在题目，无法删除");
            }
        }
        subjectMapper.deleteBatchIds(ids);
    }

    @Override
    public boolean hasQuestions(Long subjectId) {
        Long count = questionMapper.selectCount(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getSubjectId, subjectId)
        );
        return count != null && count > 0;
    }
}
