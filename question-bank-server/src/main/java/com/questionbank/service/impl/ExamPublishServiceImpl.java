package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.dto.ExamPublishDTO;
import com.questionbank.entity.*;
import com.questionbank.mapper.*;
import com.questionbank.service.ExamPublishService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamPublishServiceImpl implements ExamPublishService {

    @Autowired
    private ExamPublishMapper examPublishMapper;

    @Autowired
    private ExamPaperMapper examPaperMapper;

    @Autowired
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private StudentExamRecordMapper studentExamRecordMapper;

    @Override
    public Page<ExamPublish> page(Integer pageNum, Integer pageSize, Long examPaperId, String keyword, Integer status) {
        Page<ExamPublish> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<ExamPublish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPublish::getIsDeleted, 0);
        
        if (examPaperId != null) {
            wrapper.eq(ExamPublish::getExamPaperId, examPaperId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ExamPublish::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(ExamPublish::getStatus, status);
        }
        
        wrapper.orderByDesc(ExamPublish::getCreateTime);
        
        return examPublishMapper.selectExamPublishWithDetails(page, wrapper);
    }

    @Override
    public Page<ExamPublish> getPublishedExams(Integer pageNum, Integer pageSize, Long studentId) {
        Page<ExamPublish> page = new Page<>(pageNum, pageSize);
        
        LocalDateTime now = LocalDateTime.now();
        
        LambdaQueryWrapper<ExamPublish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPublish::getIsDeleted, 0)
               .eq(ExamPublish::getStatus, 1)
               .ge(ExamPublish::getEndTime, now)
               .orderByDesc(ExamPublish::getCreateTime);
        
        return examPublishMapper.selectExamPublishWithDetails(page, wrapper);
    }

    @Override
    public ExamPublish getById(Long id) {
        LambdaQueryWrapper<ExamPublish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPublish::getId, id)
               .eq(ExamPublish::getIsDeleted, 0);
        
        List<ExamPublish> publishes = examPublishMapper.selectExamPublishWithDetails(wrapper);
        if (publishes == null || publishes.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        ExamPublish publish = publishes.get(0);
        if (publish.getExamPaperId() != null) {
            ExamPaper paper = examPaperMapper.selectById(publish.getExamPaperId());
            publish.setExamPaper(paper);
        }
        
        return publish;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(ExamPublishDTO dto, Long userId) {
        ExamPaper examPaper = examPaperMapper.selectById(dto.getExamPaperId());
        if (examPaper == null || examPaper.getIsDeleted() == 1) {
            throw new BusinessException("试卷不存在");
        }
        
        ExamPublish examPublish = new ExamPublish();
        BeanUtils.copyProperties(dto, examPublish);
        examPublish.setPublishUserId(userId);
        examPublish.setStatus(0);
        
        examPublishMapper.insert(examPublish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ExamPublishDTO dto) {
        ExamPublish existing = examPublishMapper.selectById(dto.getId());
        if (existing == null || existing.getIsDeleted() == 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        if (existing.getStatus() == 1) {
            throw new BusinessException("已发布的考试不能修改");
        }
        
        ExamPublish examPublish = new ExamPublish();
        BeanUtils.copyProperties(dto, examPublish);
        
        examPublishMapper.updateById(examPublish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        ExamPublish examPublish = examPublishMapper.selectById(id);
        if (examPublish == null || examPublish.getIsDeleted() == 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        if (examPublish.getStatus() == 1) {
            throw new BusinessException("已发布的考试不能删除");
        }
        
        examPublishMapper.deleteById(id);
        
        LambdaQueryWrapper<StudentExamRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(StudentExamRecord::getExamPublishId, id);
        studentExamRecordMapper.delete(recordWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        ExamPublish examPublish = examPublishMapper.selectById(id);
        if (examPublish == null || examPublish.getIsDeleted() == 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        if (examPublish.getStatus() != 0) {
            throw new BusinessException("只能发布未发布的考试");
        }
        
        examPublish.setStatus(1);
        if (examPublish.getStartTime() == null) {
            examPublish.setStartTime(LocalDateTime.now());
        }
        examPublishMapper.updateById(examPublish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endExam(Long id) {
        ExamPublish examPublish = examPublishMapper.selectById(id);
        if (examPublish == null || examPublish.getIsDeleted() == 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        examPublish.setStatus(2);
        examPublish.setEndTime(LocalDateTime.now());
        examPublishMapper.updateById(examPublish);
    }

    @Override
    public List<Question> getExamQuestions(Long examPublishId) {
        ExamPublish examPublish = examPublishMapper.selectById(examPublishId);
        if (examPublish == null || examPublish.getIsDeleted() == 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        LambdaQueryWrapper<ExamPaperQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaperQuestion::getExamPaperId, examPublish.getExamPaperId())
               .orderByAsc(ExamPaperQuestion::getSort);
        
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionMapper.selectList(wrapper);
        
        if (paperQuestions == null || paperQuestions.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> questionIds = paperQuestions.stream()
                .map(ExamPaperQuestion::getQuestionId)
                .collect(Collectors.toList());
        
        List<Question> questions = questionMapper.selectQuestionsWithDetailsByIds(questionIds);
        
        if (questions == null || questions.isEmpty()) {
            return new ArrayList<>();
        }
        
        Map<Long, Question> questionMap = questions.stream()
                .filter(q -> q != null && q.getId() != null)
                .collect(Collectors.toMap(Question::getId, q -> q, (q1, q2) -> q1));
        
        Map<Long, ExamPaperQuestion> paperQuestionMap = paperQuestions.stream()
                .collect(Collectors.toMap(ExamPaperQuestion::getQuestionId, q -> q));
        
        List<Question> orderedQuestions = new ArrayList<>();
        for (Long questionId : questionIds) {
            Question question = questionMap.get(questionId);
            if (question != null) {
                ExamPaperQuestion pq = paperQuestionMap.get(questionId);
                if (pq != null && pq.getScore() != null) {
                    question.setScore(pq.getScore());
                }
                orderedQuestions.add(question);
            }
        }
        
        return orderedQuestions;
    }
}
