package com.example.mental_health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 量表信息表 - 完整修正版
 * </p>
 *
 * @author GuoHongyue
 * @since 2026-04-11
 */
@TableName("sys_scale")
public class SysScale implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 量表ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 量表名称
     */
    private String scaleName;

    /**
     * 量表指导语/简介
     */
    private String description;

    /**
     * 题目总数
     */
    private Integer questionCount;

    /**
     * 量表状态：0-草稿，1-已发布
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 量表类别：0-专业心理量表，1-趣味测试量表
     */
    private Integer scaleCategory;

    // ==================== Getter 和 Setter 方法 (核心补全区) ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getScaleName() {
        return scaleName;
    }

    public void setScaleName(String scaleName) {
        this.scaleName = scaleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * ！！！这就是 Controller 报错找不到的那个方法 ！！！
     */
    public Integer getScaleCategory() {
        return scaleCategory;
    }

    public void setScaleCategory(Integer scaleCategory) {
        this.scaleCategory = scaleCategory;
    }

    // ==================== toString 方法 (同步更新) ====================

    @Override
    public String toString() {
        return "SysScale{" +
                "id=" + id +
                ", scaleName='" + scaleName + '\'' +
                ", description='" + description + '\'' +
                ", questionCount=" + questionCount +
                ", status=" + status +
                ", createTime=" + createTime +
                ", scaleCategory=" + scaleCategory +
                '}';
    }
}