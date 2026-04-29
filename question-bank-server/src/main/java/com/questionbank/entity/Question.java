package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long subjectId;
    
    private Long questionTypeId;
    
    private String content;
    
    private String options;
    
    private String correctAnswer;
    
    private String analysis;
    
    private Integer score;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer isDeleted;
    
    @TableField(exist = false)
    private String subjectName;
    
    @TableField(exist = false)
    private String questionTypeName;
    
    @TableField(exist = false)
    private String questionTypeCode;
    
    @TableField(exist = false)
    private Long practiceRecordId;
    
    @TableField(exist = false)
    private String userAnswer;
    
    @TableField(exist = false)
    private Integer isCorrect;
    
    @TableField(exist = false)
    private Integer userScore;
}
