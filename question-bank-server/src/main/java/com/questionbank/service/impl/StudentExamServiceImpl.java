package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.dto.AnswerDTO;
import com.questionbank.dto.StudentExamSubmitDTO;
import com.questionbank.entity.*;
import com.questionbank.mapper.*;
import com.questionbank.service.StudentExamService;
import com.questionbank.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentExamServiceImpl implements StudentExamService {

    @Autowired
    private StudentExamRecordMapper studentExamRecordMapper;

    @Autowired
    private StudentExamAnswerMapper studentExamAnswerMapper;

    @Autowired
    private ExamPublishMapper examPublishMapper;

    @Autowired
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private WrongQuestionService wrongQuestionService;

    private Map<Long, String> questionTypeCache;

    @Override
    public Page<StudentExamRecord> getMyExams(Integer pageNum, Integer pageSize, Long studentId, Integer status) {
        Page<StudentExamRecord> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<StudentExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentExamRecord::getStudentId, studentId);
        
        if (status != null) {
            wrapper.eq(StudentExamRecord::getStatus, status);
        }
        
        wrapper.orderByDesc(StudentExamRecord::getCreateTime);
        
        return studentExamRecordMapper.selectStudentExamRecordWithDetails(page, wrapper);
    }

    @Override
    public StudentExamRecord getById(Long id) {
        LambdaQueryWrapper<StudentExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentExamRecord::getId, id);
        
        List<StudentExamRecord> records = studentExamRecordMapper.selectStudentExamRecordWithDetails(wrapper);
        if (records == null || records.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        return records.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentExamRecord startExam(Long examPublishId, Long studentId) {
        ExamPublish examPublish = examPublishMapper.selectById(examPublishId);
        if (examPublish == null || examPublish.getIsDeleted() == 1) {
            throw new BusinessException("考试不存在");
        }
        
        if (examPublish.getStatus() != 1) {
            throw new BusinessException("考试未发布或已结束");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (examPublish.getStartTime() != null && now.isBefore(examPublish.getStartTime())) {
            throw new BusinessException("考试尚未开始");
        }
        if (examPublish.getEndTime() != null && now.isAfter(examPublish.getEndTime())) {
            throw new BusinessException("考试已结束");
        }
        
        LambdaQueryWrapper<StudentExamRecord> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(StudentExamRecord::getExamPublishId, examPublishId)
                       .eq(StudentExamRecord::getStudentId, studentId);
        
        StudentExamRecord existingRecord = studentExamRecordMapper.selectOne(existingWrapper);
        
        if (existingRecord != null) {
            if (existingRecord.getStatus() == 2) {
                throw new BusinessException("您已经提交过该考试");
            }
            if (existingRecord.getStatus() == 1) {
                return existingRecord;
            }
        }
        
        List<Question> questions = getExamQuestions(examPublish.getExamPaperId());
        
        StudentExamRecord record = new StudentExamRecord();
        record.setExamPublishId(examPublishId);
        record.setStudentId(studentId);
        record.setQuestionCount(questions.size());
        record.setCorrectCount(0);
        record.setScore(0);
        record.setTotalScore(getExamTotalScore(examPublish.getExamPaperId()));
        record.setStartTime(LocalDateTime.now());
        record.setStatus(1);
        
        studentExamRecordMapper.insert(record);
        
        return record;
    }

    private int getExamTotalScore(Long examPaperId) {
        LambdaQueryWrapper<ExamPaperQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamPaperQuestion::getExamPaperId, examPaperId);
        
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionMapper.selectList(wrapper);
        if (paperQuestions == null || paperQuestions.isEmpty()) {
            return 100;
        }
        
        return paperQuestions.stream()
                .filter(pq -> pq.getScore() != null)
                .mapToInt(ExamPaperQuestion::getScore)
                .sum();
    }

    private List<Question> getExamQuestions(Long examPaperId) {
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentExamRecord submitExam(StudentExamSubmitDTO dto) {
        StudentExamRecord record = studentExamRecordMapper.selectById(dto.getStudentExamRecordId());
        
        if (record == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        if (record.getStatus() == 2) {
            throw new BusinessException("考试已提交");
        }
        
        record.setSubmitTime(LocalDateTime.now());
        record.setStatus(2);
        
        ExamPublish examPublish = examPublishMapper.selectById(record.getExamPublishId());
        List<Question> questions = getExamQuestions(examPublish.getExamPaperId());
        
        Map<Long, String> answerMap = new HashMap<>();
        if (dto.getAnswers() != null) {
            for (AnswerDTO answer : dto.getAnswers()) {
                answerMap.put(answer.getQuestionId(), answer.getUserAnswer());
            }
        }
        
        int correctCount = 0;
        int totalScore = 0;
        Long studentId = record.getStudentId();
        
        for (Question question : questions) {
            String userAnswer = answerMap.get(question.getId());
            
            StudentExamAnswer answer = new StudentExamAnswer();
            answer.setStudentExamRecordId(dto.getStudentExamRecordId());
            answer.setQuestionId(question.getId());
            answer.setUserAnswer(userAnswer);
            
            boolean isCorrect = checkAnswer(question, userAnswer);
            answer.setIsCorrect(isCorrect ? 1 : 0);
            
            int questionScore = question.getScore() != null ? question.getScore() : 1;
            if (isCorrect) {
                correctCount++;
                answer.setScore(questionScore);
                totalScore += questionScore;
                wrongQuestionService.markAsMastered(studentId, question.getId());
            } else {
                answer.setScore(0);
                wrongQuestionService.recordWrongQuestion(studentId, question.getId(), userAnswer);
            }
            
            studentExamAnswerMapper.insert(answer);
        }
        
        record.setCorrectCount(correctCount);
        record.setScore(totalScore);
        studentExamRecordMapper.updateById(record);
        
        return record;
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
        return "SINGLE_CHOICE";
    }

    @Override
    public List<Question> getExamQuestionsWithAnswers(Long studentExamRecordId) {
        LambdaQueryWrapper<StudentExamAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentExamAnswer::getStudentExamRecordId, studentExamRecordId);
        
        List<StudentExamAnswer> answers = studentExamAnswerMapper.selectList(wrapper);
        
        if (answers == null || answers.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> questionIds = answers.stream()
                .map(StudentExamAnswer::getQuestionId)
                .collect(Collectors.toList());
        
        List<Question> questions = questionMapper.selectQuestionsWithDetailsByIds(questionIds);
        
        if (questions == null || questions.isEmpty()) {
            return new ArrayList<>();
        }
        
        Map<Long, StudentExamAnswer> answerMap = answers.stream()
                .collect(Collectors.toMap(StudentExamAnswer::getQuestionId, a -> a));
        
        for (Question question : questions) {
            StudentExamAnswer answer = answerMap.get(question.getId());
            if (answer != null) {
                question.setUserAnswer(answer.getUserAnswer());
                question.setIsCorrect(answer.getIsCorrect());
                question.setUserScore(answer.getScore());
            }
        }
        
        return questions;
    }

    @Override
    public List<StudentExamAnswer> getExamAnswers(Long studentExamRecordId) {
        LambdaQueryWrapper<StudentExamAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentExamAnswer::getStudentExamRecordId, studentExamRecordId);
        
        List<StudentExamAnswer> answers = studentExamAnswerMapper.selectList(wrapper);
        
        if (answers != null && !answers.isEmpty()) {
            List<Long> questionIds = answers.stream()
                    .map(StudentExamAnswer::getQuestionId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            
            if (!questionIds.isEmpty()) {
                List<Question> questions = questionMapper.selectQuestionsWithDetailsByIds(questionIds);
                Map<Long, Question> questionMap = questions.stream()
                        .filter(q -> q != null && q.getId() != null)
                        .collect(Collectors.toMap(Question::getId, q -> q, (q1, q2) -> q1));
                
                for (StudentExamAnswer answer : answers) {
                    answer.setQuestion(questionMap.get(answer.getQuestionId()));
                }
            }
        }
        
        return answers;
    }

    @Override
    public Page<StudentExamRecord> getExamRecordsByPublishId(Integer pageNum, Integer pageSize, Long examPublishId) {
        Page<StudentExamRecord> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<StudentExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentExamRecord::getExamPublishId, examPublishId)
               .orderByDesc(StudentExamRecord::getSubmitTime);
        
        return studentExamRecordMapper.selectStudentExamRecordWithDetails(page, wrapper);
    }
}
