package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("student_exam_answer")
public class StudentExamAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentExamRecordId;
    
    private Long questionId;
    
    private String userAnswer;
    
    private Integer isCorrect;
    
    private Integer score;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private Question question;
}
