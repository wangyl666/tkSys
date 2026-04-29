package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.builder.annotation.ProviderMethodResolver;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    @Select("SELECT q.*, s.name as subject_name, qt.name as question_type_name, qt.code as question_type_code " +
            "FROM question q " +
            "LEFT JOIN subject s ON q.subject_id = s.id AND s.is_deleted = 0 " +
            "LEFT JOIN question_type qt ON q.question_type_id = qt.id AND qt.is_deleted = 0 " +
            "WHERE q.is_deleted = 0 ${ew.customSqlSegment}")
    List<Question> selectQuestionWithDetails(@Param(Constants.WRAPPER) Wrapper<Question> queryWrapper);

    @Select("SELECT q.*, s.name as subject_name, qt.name as question_type_name, qt.code as question_type_code " +
            "FROM question q " +
            "LEFT JOIN subject s ON q.subject_id = s.id AND s.is_deleted = 0 " +
            "LEFT JOIN question_type qt ON q.question_type_id = qt.id AND qt.is_deleted = 0 " +
            "WHERE q.is_deleted = 0 ${ew.customSqlSegment}")
    Page<Question> selectQuestionWithDetails(Page<Question> page, @Param(Constants.WRAPPER) Wrapper<Question> queryWrapper);

    @SelectProvider(type = QuestionSqlProvider.class, method = "selectQuestionsWithDetailsByIds")
    List<Question> selectQuestionsWithDetailsByIds(@Param("questionIds") List<Long> questionIds);

    class QuestionSqlProvider implements ProviderMethodResolver {
        public String selectQuestionsWithDetailsByIds(@Param("questionIds") List<Long> questionIds) {
            SQL sql = new SQL()
                    .SELECT("q.*, s.name as subject_name, qt.name as question_type_name, qt.code as question_type_code")
                    .FROM("question q")
                    .LEFT_OUTER_JOIN("subject s ON q.subject_id = s.id AND s.is_deleted = 0")
                    .LEFT_OUTER_JOIN("question_type qt ON q.question_type_id = qt.id AND qt.is_deleted = 0");
            
            if (questionIds != null && !questionIds.isEmpty()) {
                StringBuilder idList = new StringBuilder();
                for (int i = 0; i < questionIds.size(); i++) {
                    if (i > 0) idList.append(",");
                    idList.append(questionIds.get(i));
                }
                sql.WHERE("q.is_deleted = 0 AND q.id IN (" + idList + ")");
            } else {
                sql.WHERE("1=0");
            }
            
            return sql.toString();
        }
    }
}
