package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("exam_publish")
public class ExamPublish {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long examPaperId;
    
    private String title;
    
    private String description;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Integer duration;
    
    private Integer status;
    
    private Long publishUserId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer isDeleted;
    
    @TableField(exist = false)
    private String examPaperTitle;
    
    @TableField(exist = false)
    private String publishUserName;
    
    @TableField(exist = false)
    private ExamPaper examPaper;
}
