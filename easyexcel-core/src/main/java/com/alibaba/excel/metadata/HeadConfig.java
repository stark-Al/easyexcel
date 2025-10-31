package com.alibaba.excel.metadata;

import java.io.Serializable;

/**
 * 自定义表头配置类
 *
 * @author Jiaju Zhuang
 */
public class HeadConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 表头显示名称
     */
    private String headerName;
    /**
     * 对应实体类的字段名
     */
    private String fieldName;
    /**
     * 表头批注
     */
    private String headNote;

    // 构造函数
    public HeadConfig() {
    }

    public HeadConfig(String headerName, String fieldName) {
        this.headerName = headerName;
        this.fieldName = fieldName;
    }

    public HeadConfig(String headerName, String fieldName, String headNote) {
        this.headerName = headerName;
        this.fieldName = fieldName;
        this.headNote = headNote;
    }

    // getter和setter方法
    public String getHeaderName() {
        return headerName;
    }

    public void setHeaderName(String headerName) {
        this.headerName = headerName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getHeadNote() {
        return headNote;
    }

    public void setHeadNote(String headNote) {
        this.headNote = headNote;
    }

    @Override
    public String toString() {
        return "HeadConfig{" +
                "headerName='" + headerName + '\'' +
                ", fieldName='" + fieldName + '\'' +
                ", headNote='" + headNote + '\'' +
                '}';
    }
}