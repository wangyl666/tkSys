package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.dto.PracticeStartDTO;
import com.questionbank.dto.PracticeSubmitDTO;
import com.questionbank.dto.AnswerDTO;
import com.questionbank.entity.*;
import com.questionbank.mapper.*;
import com.questionbank.service.PracticeService;
import com.questionbank.service.WrongQuestionService;
import com.questionbank.util.WordParserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PracticeServiceImpl implements PracticeService {

    @Autowired
    private PracticeRecordMapper practiceRecordMapper;

    @Autowired
    private PracticeDetailMapper practiceDetailMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamPaperMapper examPaperMapper;

    @Autowired
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Autowired
    private WordParserUtil wordParserUtil;
    
    @Autowired
    private QuestionTypeMapper questionTypeMapper;
    
    @Autowired
    private WrongQuestionService wrongQuestionService;
    
    private Map<Long, String> questionTypeCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Question> startPractice(PracticeStartDTO dto, Long userId) {
        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setPracticeType(dto.getPracticeType());
        record.setStartTime(LocalDateTime.now());
        
        List<Question> questions;
        
        if ("EXAM_PAPER".equals(dto.getPracticeType())) {
            record.setExamPaperId(dto.getExamPaperId());
            questions = getQuestionsFromExamPaper(dto.getExamPaperId());
        } else if ("WRONG_QUESTIONS".equals(dto.getPracticeType())) {
            record.setSubjectId(dto.getSubjectId());
            record.setQuestionTypeId(dto.getQuestionTypeId());
            questions = wrongQuestionService.getWrongQuestionsForPractice(userId, dto.getSubjectId(), dto.getQuestionTypeId(), dto.getQuestionCount());
        } else {
            record.setSubjectId(dto.getSubjectId());
            record.setQuestionTypeId(dto.getQuestionTypeId());
            questions = getRandomQuestions(dto.getSubjectId(), dto.getQuestionTypeId(), dto.getQuestionCount());
        }
        
        record.setQuestionCount(questions.size());
        practiceRecordMapper.insert(record);
        
        for (Question question : questions) {
            question.setPracticeRecordId(record.getId());
        }
        
        return questions;
    }

    private List<Question> getQuestionsFromExamPaper(Long examPaperId) {
        LambdaQueryWrapper<ExamPaperQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaperQuestion::getExamPaperId, examPaperId)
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
        
        List<Question> orderedQuestions = new ArrayList<>();
        for (Long questionId : questionIds) {
            Question question = questionMap.get(questionId);
            if (question != null) {
                orderedQuestions.add(question);
            }
        }
        
        return orderedQuestions;
    }

    private List<Question> getRandomQuestions(Long subjectId, Long questionTypeId, Integer count) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        if (subjectId != null) {
            wrapper.eq(Question::getSubjectId, subjectId);
        }
        if (questionTypeId != null) {
            wrapper.eq(Question::getQuestionTypeId, questionTypeId);
        }
        
        List<Question> allQuestions = questionMapper.selectQuestionWithDetails(wrapper);
        
        if (allQuestions == null || allQuestions.isEmpty()) {
            return new ArrayList<>();
        }
        
        if (count == null || count <= 0 || count >= allQuestions.size()) {
            return allQuestions;
        }
        
        Collections.shuffle(allQuestions);
        return allQuestions.subList(0, count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PracticeRecord submitPractice(PracticeSubmitDTO dto) {
        PracticeRecord record = practiceRecordMapper.selectById(dto.getPracticeRecordId());
        
        if (record == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        record.setEndTime(LocalDateTime.now());
        
        int correctCount = 0;
        int totalScore = 0;
        
        Map<Long, String> answerMap = new HashMap<>();
        List<Long> questionIdsFromAnswers = new ArrayList<>();
        if (dto.getAnswers() != null) {
            for (AnswerDTO answer : dto.getAnswers()) {
                answerMap.put(answer.getQuestionId(), answer.getUserAnswer());
                questionIdsFromAnswers.add(answer.getQuestionId());
            }
        }
        
        List<Question> questions;
        if ("EXAM_PAPER".equals(record.getPracticeType())) {
            questions = getQuestionsFromExamPaper(record.getExamPaperId());
        } else if (!questionIdsFromAnswers.isEmpty()) {
            questions = questionMapper.selectQuestionsWithDetailsByIds(questionIdsFromAnswers);
        } else {
            questions = new ArrayList<>();
        }
        
        if (questions == null) {
            questions = new ArrayList<>();
        }
        
        Long userId = record.getUserId();
        
        for (Question question : questions) {
            String userAnswer = answerMap.get(question.getId());
            
            PracticeDetail detail = new PracticeDetail();
            detail.setPracticeRecordId(dto.getPracticeRecordId());
            detail.setQuestionId(question.getId());
            detail.setUserAnswer(userAnswer);
            
            boolean isCorrect = checkAnswer(question, userAnswer);
            detail.setIsCorrect(isCorrect ? 1 : 0);
            
            if (isCorrect) {
                correctCount++;
                detail.setScore(1);
                totalScore++;
                wrongQuestionService.markAsMastered(userId, question.getId());
            } else {
                detail.setScore(0);
                wrongQuestionService.recordWrongQuestion(userId, question.getId(), userAnswer);
            }
            
            practiceDetailMapper.insert(detail);
        }
        
        record.setCorrectCount(correctCount);
        record.setScore(totalScore);
        practiceRecordMapper.updateById(record);
        
        return record;
    }

    private List<Question> getAllQuestionsFromDetails(Long practiceRecordId) {
        LambdaQueryWrapper<PracticeDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PracticeDetail::getPracticeRecordId, practiceRecordId);
        
        List<PracticeDetail> details = practiceDetailMapper.selectList(wrapper);
        
        if (details == null || details.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> questionIds = details.stream()
                .map(PracticeDetail::getQuestionId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Question> questionWrapper = new LambdaQueryWrapper<>();
        questionWrapper.in(Question::getId, questionIds);
        
        return questionMapper.selectQuestionWithDetails(questionWrapper);
    }

    private boolean checkAnswer(Question question, String userAnswer) {
        if (!StringUtils.hasText(userAnswer)) {
            return false;
        }
        
        String correctAnswer = question.getCorrectAnswer();
        if (!StringUtils.hasText(correctAnswer)) {
            return false;
        }
        
        String typeCode = question.getQuestionTypeCode();
        if (typeCode == null) {
            typeCode = getQuestionTypeCode(question.getQuestionTypeId());
        }
        
        if ("SINGLE_CHOICE".equals(typeCode)) {
            return userAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
        }
        
        if ("MULTIPLE_CHOICE".equals(typeCode)) {
            Set<String> userSet = Arrays.stream(userAnswer.split("[,，\\s]+"))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(String::toUpperCase)
                    .collect(Collectors.toSet());
            
            Set<String> correctSet = Arrays.stream(correctAnswer.split("[,，\\s]+"))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(String::toUpperCase)
                    .collect(Collectors.toSet());
            
            return userSet.equals(correctSet);
        }
        
        if ("TRUE_FALSE".equals(typeCode)) {
            String user = userAnswer.trim();
            String correct = correctAnswer.trim();
            
            if ("对".equals(user) || "正确".equals(user) || "√".equals(user)) {
                user = "对";
            } else if ("错".equals(user) || "错误".equals(user) || "×".equals(user)) {
                user = "错";
            }
            
            if ("对".equals(correct) || "正确".equals(correct) || "√".equals(correct)) {
                correct = "对";
            } else if ("错".equals(correct) || "错误".equals(correct) || "×".equals(correct)) {
                correct = "错";
            }
            
            return user.equalsIgnoreCase(correct);
        }
        
        return userAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
    }

    private String getQuestionTypeCode(Long questionTypeId) {
        if (questionTypeId == null) {
            return "SINGLE_CHOICE";
        }
        
        if (questionTypeCache == null) {
            questionTypeCache = new HashMap<>();
            List<QuestionType> types = questionTypeMapper.selectList(null);
            for (QuestionType type : types) {
                questionTypeCache.put(type.getId(), type.getCode());
            }
        }
        
        String code = questionTypeCache.get(questionTypeId);
        return code != null ? code : "SINGLE_CHOICE";
    }

    @Override
    public Page<PracticeRecord> getPracticeRecords(Integer pageNum, Integer pageSize, Long userId) {
        Page<PracticeRecord> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<PracticeRecord> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(PracticeRecord::getUserId, userId);
        }
        wrapper.orderByDesc(PracticeRecord::getCreateTime);
        
        return practiceRecordMapper.selectPracticeRecordWithDetails(page, wrapper);
    }

    @Override
    public List<PracticeDetail> getPracticeDetails(Long practiceRecordId) {
        LambdaQueryWrapper<PracticeDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PracticeDetail::getPracticeRecordId, practiceRecordId);
        
        List<PracticeDetail> details = practiceDetailMapper.selectList(wrapper);
        
        if (details != null && !details.isEmpty()) {
            List<Long> questionIds = details.stream()
                    .map(PracticeDetail::getQuestionId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            
            if (!questionIds.isEmpty()) {
                List<Question> questions = questionMapper.selectQuestionsWithDetailsByIds(questionIds);
                Map<Long, Question> questionMap = questions.stream()
                        .filter(q -> q != null && q.getId() != null)
                        .collect(Collectors.toMap(Question::getId, q -> q, (q1, q2) -> q1));
                
                for (PracticeDetail detail : details) {
                    detail.setQuestion(questionMap.get(detail.getQuestionId()));
                }
            }
        }
        
        return details;
    }

    @Override
    public PracticeRecord getPracticeRecord(Long practiceRecordId) {
        LambdaQueryWrapper<PracticeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PracticeRecord::getId, practiceRecordId);
        
        List<PracticeRecord> records = practiceRecordMapper.selectPracticeRecordWithDetails(wrapper);
        
        if (records == null || records.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        return records.get(0);
    }
}
