package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("student_exam_record")
public class StudentExamRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long examPublishId;
    
    private Long studentId;
    
    private Integer questionCount;
    
    private Integer correctCount;
    
    private Integer score;
    
    private Integer totalScore;
    
    private LocalDateTime startTime;
    
    private LocalDateTime submitTime;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private ExamPublish examPublish;
    
    @TableField(exist = false)
    private String studentName;
    
    @TableField(exist = false)
    private String examTitle;
}
