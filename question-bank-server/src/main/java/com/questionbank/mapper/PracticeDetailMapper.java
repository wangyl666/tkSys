package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionbank.dto.QuestionTypeStatsDTO;
import com.questionbank.dto.SubjectStatsDTO;
import com.questionbank.entity.PracticeDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PracticeDetailMapper extends BaseMapper<PracticeDetail> {

    @Select("SELECT " +
            "qt.id as question_type_id, " +
            "qt.name as question_type_name, " +
            "qt.code as question_type_code, " +
            "COUNT(pd.id) as total_count, " +
            "SUM(CASE WHEN pd.is_correct = 1 THEN 1 ELSE 0 END) as correct_count, " +
            "SUM(CASE WHEN pd.is_correct = 0 THEN 1 ELSE 0 END) as wrong_count " +
            "FROM practice_detail pd " +
            "INNER JOIN practice_record pr ON pd.practice_record_id = pr.id " +
            "INNER JOIN question q ON pd.question_id = q.id AND q.is_deleted = 0 " +
            "INNER JOIN question_type qt ON q.question_type_id = qt.id AND qt.is_deleted = 0 " +
            "WHERE pr.user_id = #{userId} " +
            "GROUP BY qt.id, qt.name, qt.code " +
            "ORDER BY qt.id")
    List<QuestionTypeStatsDTO> selectPracticeStatsByQuestionType(@Param("userId") Long userId);

    @Select("SELECT " +
            "s.id as subject_id, " +
            "s.name as subject_name, " +
            "COUNT(pd.id) as total_count, " +
            "SUM(CASE WHEN pd.is_correct = 1 THEN 1 ELSE 0 END) as correct_count, " +
            "SUM(CASE WHEN pd.is_correct = 0 THEN 1 ELSE 0 END) as wrong_count " +
            "FROM practice_detail pd " +
            "INNER JOIN practice_record pr ON pd.practice_record_id = pr.id " +
            "INNER JOIN question q ON pd.question_id = q.id AND q.is_deleted = 0 " +
            "INNER JOIN subject s ON q.subject_id = s.id AND s.is_deleted = 0 " +
            "WHERE pr.user_id = #{userId} " +
            "GROUP BY s.id, s.name " +
            "ORDER BY s.id")
    List<SubjectStatsDTO> selectPracticeStatsBySubject(@Param("userId") Long userId);
}
