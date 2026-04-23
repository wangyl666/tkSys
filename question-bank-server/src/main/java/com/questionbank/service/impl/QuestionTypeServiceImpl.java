package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.entity.Question;
import com.questionbank.entity.QuestionType;
import com.questionbank.mapper.QuestionMapper;
import com.questionbank.mapper.QuestionTypeMapper;
import com.questionbank.service.QuestionTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class QuestionTypeServiceImpl implements QuestionTypeService {

    @Autowired
    private QuestionTypeMapper questionTypeMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public List<QuestionType> listAll() {
        return questionTypeMapper.selectList(
                new LambdaQueryWrapper<QuestionType>()
                        .orderByAsc(QuestionType::getId)
        );
    }

    @Override
    public Page<QuestionType> page(Integer pageNum, Integer pageSize, String name) {
        Page<QuestionType> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<QuestionType> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            wrapper.like(QuestionType::getName, name);
        }
        wrapper.orderByAsc(QuestionType::getId);
        
        return questionTypeMapper.selectPage(page, wrapper);
    }

    @Override
    public QuestionType getById(Long id) {
        QuestionType questionType = questionTypeMapper.selectById(id);
        if (questionType == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return questionType;
    }

    @Override
    public QuestionType getByCode(String code) {
        return questionTypeMapper.selectOne(
                new LambdaQueryWrapper<QuestionType>()
                        .eq(QuestionType::getCode, code)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(QuestionType questionType) {
        QuestionType existName = questionTypeMapper.selectOne(
                new LambdaQueryWrapper<QuestionType>()
                        .eq(QuestionType::getName, questionType.getName())
        );
        if (existName != null) {
            throw new BusinessException(ResultCode.DATA_EXIST.getCode(), "题型名称已存在");
        }
        
        QuestionType existCode = questionTypeMapper.selectOne(
                new LambdaQueryWrapper<QuestionType>()
                        .eq(QuestionType::getCode, questionType.getCode())
        );
        if (existCode != null) {
            throw new BusinessException(ResultCode.DATA_EXIST.getCode(), "题型编码已存在");
        }
        
        questionTypeMapper.insert(questionType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(QuestionType questionType) {
        QuestionType existName = questionTypeMapper.selectOne(
                new LambdaQueryWrapper<QuestionType>()
                        .eq(QuestionType::getName, questionType.getName())
                        .ne(QuestionType::getId, questionType.getId())
        );
        if (existName != null) {
            throw new BusinessException(ResultCode.DATA_EXIST.getCode(), "题型名称已存在");
        }
        
        QuestionType existCode = questionTypeMapper.selectOne(
                new LambdaQueryWrapper<QuestionType>()
                        .eq(QuestionType::getCode, questionType.getCode())
                        .ne(QuestionType::getId, questionType.getId())
        );
        if (existCode != null) {
            throw new BusinessException(ResultCode.DATA_EXIST.getCode(), "题型编码已存在");
        }
        
        questionTypeMapper.updateById(questionType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        if (hasQuestions(id)) {
            throw new BusinessException(ResultCode.DATA_RELATED.getCode(), "该题型下存在题目，无法删除");
        }
        questionTypeMapper.deleteById(id);
    }

    @Override
    public boolean hasQuestions(Long questionTypeId) {
        Long count = questionMapper.selectCount(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getQuestionTypeId, questionTypeId)
        );
        return count != null && count > 0;
    }
}
