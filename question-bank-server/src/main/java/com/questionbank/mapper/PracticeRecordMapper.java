package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.PracticeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {

    @Select("SELECT pr.*, u.nickname as user_name, s.name as subject_name, ep.title as exam_paper_title " +
            "FROM practice_record pr " +
            "LEFT JOIN user u ON pr.user_id = u.id " +
            "LEFT JOIN subject s ON pr.subject_id = s.id " +
            "LEFT JOIN exam_paper ep ON pr.exam_paper_id = ep.id " +
            "${ew.customSqlSegment}")
    List<PracticeRecord> selectPracticeRecordWithDetails(@Param(Constants.WRAPPER) Wrapper<PracticeRecord> queryWrapper);

    @Select("SELECT pr.*, u.nickname as user_name, s.name as subject_name, ep.title as exam_paper_title " +
            "FROM practice_record pr " +
            "LEFT JOIN user u ON pr.user_id = u.id " +
            "LEFT JOIN subject s ON pr.subject_id = s.id " +
            "LEFT JOIN exam_paper ep ON pr.exam_paper_id = ep.id " +
            "${ew.customSqlSegment}")
    Page<PracticeRecord> selectPracticeRecordWithDetails(Page<PracticeRecord> page, @Param(Constants.WRAPPER) Wrapper<PracticeRecord> queryWrapper);

    @Select("SELECT pr.*, u.nickname as user_name, s.name as subject_name, ep.title as exam_paper_title " +
            "FROM practice_record pr " +
            "LEFT JOIN user u ON pr.user_id = u.id " +
            "LEFT JOIN subject s ON pr.subject_id = s.id " +
            "LEFT JOIN exam_paper ep ON pr.exam_paper_id = ep.id " +
            "WHERE pr.id = #{id}")
    PracticeRecord selectPracticeRecordWithDetailsById(@Param("id") Long id);
}
