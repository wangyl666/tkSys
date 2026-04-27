package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("exam_paper")
public class ExamPaper {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String description;
    
    private Long subjectId;
    
    private String questionTypeIds;
    
    private Integer totalScore;
    
    private Integer duration;
    
    private Integer passScore;
    
    private Integer status;
    
    private Long createUserId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer isDeleted;
    
    @TableField(exist = false)
    private String subjectName;
    
    @TableField(exist = false)
    private String createUserName;
    
    @TableField(exist = false)
    private Integer questionCount;
}
