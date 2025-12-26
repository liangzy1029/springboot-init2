package com.example.springbootinit.utils;

import cn.hutool.core.util.StrUtil;

/**
 * SQL 工具
 */
public class SqlUtils {

    private SqlUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 校验排序字段是否合法（防止 SQL 注入）
     *
     * @param sortField
     * @return
     */
    public static boolean validSortField(String sortField) {
        if (StrUtil.isBlank(sortField)) {
            return false;
        }
        String cleanField = StrUtil.trim(sortField).toLowerCase();
        return !StrUtil.containsAny(cleanField, "'", "\"", ";", "--", "/*", "*/", "(", ")", "=", " ");
    }
}
