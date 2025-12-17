package com.example.springbootinit.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用查询请求封装类
 */
@Data
public class BaseQueryRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页号
     */
    private Long current;

    /**
     * 页面大小
     */
    private Long size;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序顺序（默认降序）
     */
    private String sortOrder = "descend";
}
