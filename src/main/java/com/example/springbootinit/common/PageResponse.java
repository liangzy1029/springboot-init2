package com.example.springbootinit.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> implements Serializable {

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
     * 总记录数
     */
    private Long total;

    /**
     * 数据
     */
    private List<T> records;

    public static <T> PageResponse<T> of(Long current, Long pageSize, Long total, List<T> records) {
        return new PageResponse<>(current, pageSize, total, records);
    }

}
