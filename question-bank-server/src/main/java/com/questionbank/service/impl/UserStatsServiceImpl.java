package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questionbank.dto.UserStatsDTO;
import com.questionbank.entity.PracticeDetail;
import com.questionbank.entity.PracticeRecord;
import com.questionbank.entity.StudentExamRecord;
import com.questionbank.mapper.PracticeDetailMapper;
import com.questionbank.mapper.PracticeRecordMapper;
import com.questionbank.mapper.StudentExamRecordMapper;
import com.questionbank.service.UserStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserStatsServiceImpl implements UserStatsService {

    @Autowired
    private PracticeRecordMapper practiceRecordMapper;

    @Autowired
    private PracticeDetailMapper practiceDetailMapper;

    @Autowired
    private StudentExamRecordMapper studentExamRecordMapper;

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
        
        return stats;
    }
}
