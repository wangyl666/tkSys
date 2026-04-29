package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.ExamPublish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExamPublishMapper extends BaseMapper<ExamPublish> {

    @Select("SELECT ep.*, ep2.title as exam_paper_title, u.nickname as publish_user_name " +
            "FROM (SELECT * FROM exam_publish ${ew.customSqlSegment}) ep " +
            "LEFT JOIN exam_paper ep2 ON ep.exam_paper_id = ep2.id AND ep2.is_deleted = 0 " +
            "LEFT JOIN user u ON ep.publish_user_id = u.id AND u.is_deleted = 0")
    List<ExamPublish> selectExamPublishWithDetails(@Param(Constants.WRAPPER) Wrapper<ExamPublish> queryWrapper);

    @Select("SELECT ep.*, ep2.title as exam_paper_title, u.nickname as publish_user_name " +
            "FROM (SELECT * FROM exam_publish ${ew.customSqlSegment}) ep " +
            "LEFT JOIN exam_paper ep2 ON ep.exam_paper_id = ep2.id AND ep2.is_deleted = 0 " +
            "LEFT JOIN user u ON ep.publish_user_id = u.id AND u.is_deleted = 0")
    Page<ExamPublish> selectExamPublishWithDetails(Page<ExamPublish> page, @Param(Constants.WRAPPER) Wrapper<ExamPublish> queryWrapper);
}
