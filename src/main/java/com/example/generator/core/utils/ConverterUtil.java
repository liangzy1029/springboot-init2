package com.example.generator.core.utils;

import java.io.File;

public class ConverterUtil {

    private ConverterUtil() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 转为类名
     *
     * @param s
     * @return
     */
    public static String toClassName(String s) {
        // 空值直接返回
        if (s == null || s.trim().isEmpty()) {
            return s;
        }
        String[] arr = s.trim().split("_");
        StringBuilder sb = new StringBuilder();
        for (String str : arr) {
            sb.append(str.replaceFirst(str.charAt(0) + "", (str.charAt(0) + "").toUpperCase()));
        }
        return sb.toString();
    }

    /**
     * 转为变量名
     *
     * @param s
     * @return
     */
    public static String toVariableName(String s) {
        // 空值直接返回
        if (s == null || s.trim().isEmpty()) {
            return s;
        }
        String[] arr = s.trim().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            String str = arr[i];
            if (i == 0) {
                sb.append(str.replaceFirst(str.charAt(0) + "", (str.charAt(0) + "").toLowerCase()));
                continue;
            }
            sb.append(str.replaceFirst(str.charAt(0) + "", (str.charAt(0) + "").toUpperCase()));
        }
        return sb.toString();
    }


    /**
     * 适配系统的文件路径转换（自动使用当前系统的文件分隔符）
     * 示例：Windows系统下 com.example → com\example，Linux系统下 com.example → com/example
     *
     * @param packageName Java包名（可为null或空字符串）
     * @return 系统自适应的文件路径
     */
    public static String packageToFilePath(String packageName) {
        return packageToFilePath(packageName, File.separator);
    }

    /**
     * 自定义分隔符的文件路径转换（灵活支持各种分隔符需求）
     *
     * @param packageName Java包名（可为null或空字符串）
     * @param separator   自定义文件分隔符（如 "/", "\\", "-" 等）
     * @return 自定义分隔符的文件路径
     * @throws IllegalArgumentException 当分隔符为null或空字符串时抛出
     */
    public static String packageToFilePath(String packageName, String separator) {
        // 校验分隔符参数
        if (separator == null || separator.isEmpty()) {
            throw new IllegalArgumentException("分隔符不能为空");
        }

        // 处理null和空字符串输入
        if (packageName == null) {
            return null;
        }
        if (packageName.isEmpty()) {
            return "";
        }

        // 核心转换逻辑：将包名中的 "." 替换为目标分隔符
        // 同时处理连续点号（如com..example → com//example）和首尾点号场景
        return packageName.replace(".", separator);
    }
}
