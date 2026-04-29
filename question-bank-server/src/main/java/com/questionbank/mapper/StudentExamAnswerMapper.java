package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionbank.dto.QuestionTypeStatsDTO;
import com.questionbank.dto.SubjectStatsDTO;
import com.questionbank.entity.StudentExamAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudentExamAnswerMapper extends BaseMapper<StudentExamAnswer> {

    @Select("SELECT " +
            "qt.id as question_type_id, " +
            "qt.name as question_type_name, " +
            "qt.code as question_type_code, " +
            "COUNT(sea.id) as total_count, " +
            "SUM(CASE WHEN sea.is_correct = 1 THEN 1 ELSE 0 END) as correct_count, " +
            "SUM(CASE WHEN sea.is_correct = 0 THEN 1 ELSE 0 END) as wrong_count " +
            "FROM student_exam_answer sea " +
            "INNER JOIN student_exam_record ser ON sea.student_exam_record_id = ser.id " +
            "INNER JOIN question q ON sea.question_id = q.id AND q.is_deleted = 0 " +
            "INNER JOIN question_type qt ON q.question_type_id = qt.id AND qt.is_deleted = 0 " +
            "WHERE ser.student_id = #{userId} AND ser.status = 2 " +
            "GROUP BY qt.id, qt.name, qt.code " +
            "ORDER BY qt.id")
    List<QuestionTypeStatsDTO> selectExamStatsByQuestionType(@Param("userId") Long userId);

    @Select("SELECT " +
            "s.id as subject_id, " +
            "s.name as subject_name, " +
            "COUNT(sea.id) as total_count, " +
            "SUM(CASE WHEN sea.is_correct = 1 THEN 1 ELSE 0 END) as correct_count, " +
            "SUM(CASE WHEN sea.is_correct = 0 THEN 1 ELSE 0 END) as wrong_count " +
            "FROM student_exam_answer sea " +
            "INNER JOIN student_exam_record ser ON sea.student_exam_record_id = ser.id " +
            "INNER JOIN question q ON sea.question_id = q.id AND q.is_deleted = 0 " +
            "INNER JOIN subject s ON q.subject_id = s.id AND s.is_deleted = 0 " +
            "WHERE ser.student_id = #{userId} AND ser.status = 2 " +
            "GROUP BY s.id, s.name " +
            "ORDER BY s.id")
    List<SubjectStatsDTO> selectExamStatsBySubject(@Param("userId") Long userId);
}
