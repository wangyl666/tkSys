package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wrong_question")
public class WrongQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long questionId;
    
    private Long subjectId;
    
    private Long questionTypeId;
    
    private Integer wrongCount;
    
    private LocalDateTime lastWrongTime;
    
    private Integer isMastered;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private String subjectName;
    
    @TableField(exist = false)
    private String questionTypeName;
    
    @TableField(exist = false)
    private String content;
    
    @TableField(exist = false)
    private String options;
    
    @TableField(exist = false)
    private String correctAnswer;
    
    @TableField(exist = false)
    private String analysis;
}
