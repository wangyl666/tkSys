package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.entity.Question;
import com.questionbank.mapper.QuestionMapper;
import com.questionbank.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public Page<Question> page(Integer pageNum, Integer pageSize, Long subjectId, Long questionTypeId, String keyword) {
        Page<Question> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        if (subjectId != null) {
            wrapper.eq(Question::getSubjectId, subjectId);
        }
        if (questionTypeId != null) {
            wrapper.eq(Question::getQuestionTypeId, questionTypeId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Question::getContent, keyword);
        }
        wrapper.orderByDesc(Question::getCreateTime);
        
        List<Question> records = questionMapper.selectQuestionWithDetails(wrapper);
        page.setRecords(records);
        
        LambdaQueryWrapper<Question> countWrapper = new LambdaQueryWrapper<>();
        if (subjectId != null) {
            countWrapper.eq(Question::getSubjectId, subjectId);
        }
        if (questionTypeId != null) {
            countWrapper.eq(Question::getQuestionTypeId, questionTypeId);
        }
        if (StringUtils.hasText(keyword)) {
            countWrapper.like(Question::getContent, keyword);
        }
        Long total = questionMapper.selectCount(countWrapper);
        page.setTotal(total != null ? total : 0L);
        
        return page;
    }

    @Override
    public Question getById(Long id) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getId, id);
        List<Question> questions = questionMapper.selectQuestionWithDetails(wrapper);
        if (questions == null || questions.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return questions.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Question question) {
        questionMapper.insert(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Question question) {
        questionMapper.updateById(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        questionMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        questionMapper.deleteBatchIds(ids);
    }

    @Override
    public long countBySubjectId(Long subjectId) {
        Long count = questionMapper.selectCount(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getSubjectId, subjectId)
        );
        return count != null ? count : 0L;
    }

    @Override
    public long countByQuestionTypeId(Long questionTypeId) {
        Long count = questionMapper.selectCount(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getQuestionTypeId, questionTypeId)
        );
        return count != null ? count : 0L;
    }
}
