package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.StudentExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudentExamRecordMapper extends BaseMapper<StudentExamRecord> {

    @Select("SELECT ser.*, u.nickname as student_name, ep.title as exam_title " +
            "FROM (SELECT * FROM student_exam_record ${ew.customSqlSegment}) ser " +
            "LEFT JOIN user u ON ser.student_id = u.id AND u.is_deleted = 0 " +
            "LEFT JOIN exam_publish epu ON ser.exam_publish_id = epu.id AND epu.is_deleted = 0 " +
            "LEFT JOIN exam_paper ep ON epu.exam_paper_id = ep.id AND ep.is_deleted = 0")
    List<StudentExamRecord> selectStudentExamRecordWithDetails(@Param(Constants.WRAPPER) Wrapper<StudentExamRecord> queryWrapper);

    @Select("SELECT ser.*, u.nickname as student_name, ep.title as exam_title " +
            "FROM (SELECT * FROM student_exam_record ${ew.customSqlSegment}) ser " +
            "LEFT JOIN user u ON ser.student_id = u.id AND u.is_deleted = 0 " +
            "LEFT JOIN exam_publish epu ON ser.exam_publish_id = epu.id AND epu.is_deleted = 0 " +
            "LEFT JOIN exam_paper ep ON epu.exam_paper_id = ep.id AND ep.is_deleted = 0")
    Page<StudentExamRecord> selectStudentExamRecordWithDetails(Page<StudentExamRecord> page, @Param(Constants.WRAPPER) Wrapper<StudentExamRecord> queryWrapper);
}
