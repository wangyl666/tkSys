package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.WrongQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WrongQuestionMapper extends BaseMapper<WrongQuestion> {

    @Select("SELECT wq.*, q.content, q.options, q.correct_answer, q.analysis, " +
            "s.name as subject_name, qt.name as question_type_name, qt.code as question_type_code " +
            "FROM wrong_question wq " +
            "LEFT JOIN question q ON wq.question_id = q.id " +
            "LEFT JOIN subject s ON wq.subject_id = s.id " +
            "LEFT JOIN question_type qt ON wq.question_type_id = qt.id " +
            "${ew.customSqlSegment}")
    Page<WrongQuestion> selectWrongQuestionWithDetails(Page<WrongQuestion> page, @Param(Constants.WRAPPER) Wrapper<WrongQuestion> queryWrapper);

    @Select("SELECT wq.*, q.content, q.options, q.correct_answer, q.analysis, " +
            "s.name as subject_name, qt.name as question_type_name, qt.code as question_type_code " +
            "FROM wrong_question wq " +
            "LEFT JOIN question q ON wq.question_id = q.id " +
            "LEFT JOIN subject s ON wq.subject_id = s.id " +
            "LEFT JOIN question_type qt ON wq.question_type_id = qt.id " +
            "${ew.customSqlSegment}")
    List<WrongQuestion> selectWrongQuestionWithDetails(@Param(Constants.WRAPPER) Wrapper<WrongQuestion> queryWrapper);
}
