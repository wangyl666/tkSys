package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questionbank.dto.QuestionTypeStatsDTO;
import com.questionbank.dto.SubjectStatsDTO;
import com.questionbank.dto.UserStatsDTO;
import com.questionbank.entity.PracticeDetail;
import com.questionbank.entity.PracticeRecord;
import com.questionbank.entity.StudentExamRecord;
import com.questionbank.mapper.PracticeDetailMapper;
import com.questionbank.mapper.PracticeRecordMapper;
import com.questionbank.mapper.StudentExamAnswerMapper;
import com.questionbank.mapper.StudentExamRecordMapper;
import com.questionbank.service.UserStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserStatsServiceImpl implements UserStatsService {

    @Autowired
    private PracticeRecordMapper practiceRecordMapper;

    @Autowired
    private PracticeDetailMapper practiceDetailMapper;

    @Autowired
    private StudentExamRecordMapper studentExamRecordMapper;

    @Autowired
    private StudentExamAnswerMapper studentExamAnswerMapper;

    @Override
    public UserStatsDTO getUserStats(Long userId) {
        UserStatsDTO stats = new UserStatsDTO();
        
        LambdaQueryWrapper<PracticeRecord> practiceWrapper = new LambdaQueryWrapper<>();
        practiceWrapper.eq(PracticeRecord::getUserId, userId);
        
        List<PracticeRecord> practiceRecords = practiceRecordMapper.selectList(practiceWrapper);
        
        long totalQuestions = 0;
        long correctCount = 0;
        long wrongCount = 0;
        
        if (practiceRecords != null && !practiceRecords.isEmpty()) {
            for (PracticeRecord record : practiceRecords) {
                if (record.getQuestionCount() != null) {
                    totalQuestions += record.getQuestionCount();
                }
                if (record.getCorrectCount() != null) {
                    correctCount += record.getCorrectCount();
                }
            }
            
            if (totalQuestions > 0) {
                wrongCount = totalQuestions - correctCount;
                double accuracy = (double) correctCount / totalQuestions * 100;
                stats.setAccuracyRate(Math.round(accuracy * 100.0) / 100.0);
            } else {
                stats.setAccuracyRate(0.0);
            }
        } else {
            stats.setAccuracyRate(0.0);
        }
        
        stats.setTotalQuestions(totalQuestions);
        stats.setCorrectCount(correctCount);
        stats.setWrongCount(wrongCount);
        stats.setTotalPractices(practiceRecords != null ? practiceRecords.size() : 0L);
        
        LambdaQueryWrapper<StudentExamRecord> examWrapper = new LambdaQueryWrapper<>();
        examWrapper.eq(StudentExamRecord::getStudentId, userId)
                   .eq(StudentExamRecord::getStatus, 2);
        
        List<StudentExamRecord> examRecords = studentExamRecordMapper.selectList(examWrapper);
        
        stats.setExamCount(examRecords != null ? examRecords.size() : 0L);
        
        if (examRecords != null && !examRecords.isEmpty()) {
            int totalScore = 0;
            int count = 0;
            for (StudentExamRecord record : examRecords) {
                if (record.getScore() != null) {
                    totalScore += record.getScore();
                    count++;
                }
            }
            if (count > 0) {
                double avgScore = (double) totalScore / count;
                stats.setAvgScore(Math.round(avgScore * 100.0) / 100.0);
            } else {
                stats.setAvgScore(0.0);
            }
        } else {
            stats.setAvgScore(0.0);
        }
        
        List<QuestionTypeStatsDTO> practiceTypeStats = practiceDetailMapper.selectPracticeStatsByQuestionType(userId);
        List<QuestionTypeStatsDTO> examTypeStats = studentExamAnswerMapper.selectExamStatsByQuestionType(userId);
        
        Map<Long, QuestionTypeStatsDTO> mergedTypeStats = new HashMap<>();
        
        if (practiceTypeStats != null && !practiceTypeStats.isEmpty()) {
            for (QuestionTypeStatsDTO stat : practiceTypeStats) {
                mergedTypeStats.put(stat.getQuestionTypeId(), stat);
            }
        }
        
        if (examTypeStats != null && !examTypeStats.isEmpty()) {
            for (QuestionTypeStatsDTO examStat : examTypeStats) {
                QuestionTypeStatsDTO existing = mergedTypeStats.get(examStat.getQuestionTypeId());
                if (existing != null) {
                    existing.setTotalCount(existing.getTotalCount() + examStat.getTotalCount());
                    existing.setCorrectCount(existing.getCorrectCount() + examStat.getCorrectCount());
                    existing.setWrongCount(existing.getWrongCount() + examStat.getWrongCount());
                } else {
                    mergedTypeStats.put(examStat.getQuestionTypeId(), examStat);
                }
            }
        }
        
        List<QuestionTypeStatsDTO> questionTypeStats = new ArrayList<>();
        for (QuestionTypeStatsDTO stat : mergedTypeStats.values()) {
            if (stat.getTotalCount() > 0) {
                double accuracy = (double) stat.getCorrectCount() / stat.getTotalCount() * 100;
                stat.setAccuracyRate(Math.round(accuracy * 100.0) / 100.0);
            } else {
                stat.setAccuracyRate(0.0);
            }
            questionTypeStats.add(stat);
        }
        
        questionTypeStats.sort((a, b) -> {
            if (a.getQuestionTypeId() == null || b.getQuestionTypeId() == null) {
                return 0;
            }
            return a.getQuestionTypeId().compareTo(b.getQuestionTypeId());
        });
        
        stats.setQuestionTypeStats(questionTypeStats);
        
        List<SubjectStatsDTO> practiceSubjectStats = practiceDetailMapper.selectPracticeStatsBySubject(userId);
        List<SubjectStatsDTO> examSubjectStats = studentExamAnswerMapper.selectExamStatsBySubject(userId);
        
        Map<Long, SubjectStatsDTO> mergedSubjectStats = new HashMap<>();
        
        if (practiceSubjectStats != null && !practiceSubjectStats.isEmpty()) {
            for (SubjectStatsDTO stat : practiceSubjectStats) {
                mergedSubjectStats.put(stat.getSubjectId(), stat);
            }
        }
        
        if (examSubjectStats != null && !examSubjectStats.isEmpty()) {
            for (SubjectStatsDTO examStat : examSubjectStats) {
                SubjectStatsDTO existing = mergedSubjectStats.get(examStat.getSubjectId());
                if (existing != null) {
                    existing.setTotalCount(existing.getTotalCount() + examStat.getTotalCount());
                    existing.setCorrectCount(existing.getCorrectCount() + examStat.getCorrectCount());
                    existing.setWrongCount(existing.getWrongCount() + examStat.getWrongCount());
                } else {
                    mergedSubjectStats.put(examStat.getSubjectId(), examStat);
                }
            }
        }
        
        List<SubjectStatsDTO> subjectStats = new ArrayList<>();
        for (SubjectStatsDTO stat : mergedSubjectStats.values()) {
            if (stat.getTotalCount() > 0) {
                double accuracy = (double) stat.getCorrectCount() / stat.getTotalCount() * 100;
                stat.setAccuracyRate(Math.round(accuracy * 100.0) / 100.0);
            } else {
                stat.setAccuracyRate(0.0);
            }
            subjectStats.add(stat);
        }
        
        subjectStats.sort((a, b) -> {
            if (a.getSubjectId() == null || b.getSubjectId() == null) {
                return 0;
            }
            return a.getSubjectId().compareTo(b.getSubjectId());
        });
        
        stats.setSubjectStats(subjectStats);
        
        return stats;
    }
}
