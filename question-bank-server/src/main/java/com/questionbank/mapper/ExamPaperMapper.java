package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.ExamPaper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExamPaperMapper extends BaseMapper<ExamPaper> {

    @Select("SELECT ep.*, s.name as subject_name, u.nickname as create_user_name, " +
            "(SELECT COUNT(*) FROM exam_paper_question epq WHERE epq.exam_paper_id = ep.id) as question_count " +
            "FROM exam_paper ep " +
            "LEFT JOIN subject s ON ep.subject_id = s.id AND s.is_deleted = 0 " +
            "LEFT JOIN user u ON ep.create_user_id = u.id AND u.is_deleted = 0 " +
            "WHERE ep.is_deleted = 0 ${ew.customSqlSegment}")
    List<ExamPaper> selectExamPaperWithDetails(@Param(Constants.WRAPPER) Wrapper<ExamPaper> queryWrapper);

    @Select("SELECT ep.*, s.name as subject_name, u.nickname as create_user_name, " +
            "(SELECT COUNT(*) FROM exam_paper_question epq WHERE epq.exam_paper_id = ep.id) as question_count " +
            "FROM exam_paper ep " +
            "LEFT JOIN subject s ON ep.subject_id = s.id AND s.is_deleted = 0 " +
            "LEFT JOIN user u ON ep.create_user_id = u.id AND u.is_deleted = 0 " +
            "WHERE ep.is_deleted = 0 ${ew.customSqlSegment}")
    Page<ExamPaper> selectExamPaperWithDetails(Page<ExamPaper> page, @Param(Constants.WRAPPER) Wrapper<ExamPaper> queryWrapper);
}
