package com.example.generator.core.utils;

import java.io.File;

/**
 * Java包路径与文件路径转换工具类
 * 核心功能：将包名（如com.example）转为文件路径（如com/example或com\example）
 */
public class PackagePathConverter {

    // 私有构造方法，防止实例化工具类
    private PackagePathConverter() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 核心方法：将包路径转为文件路径（默认使用 '/' 分隔符，符合Unix/Linux/Windows通用路径规范）
     * 示例：com.example → com/example
     *
     * @param packageName Java包名（可为null或空字符串）
     * @return 转换后的文件路径，null输入返回null，空字符串返回空字符串
     */
    public static String packageToFilePath(String packageName) {
        return packageToCustomFilePath(packageName, "/");
    }

    /**
     * 适配系统的文件路径转换（自动使用当前系统的文件分隔符）
     * 示例：Windows系统下 com.example → com\example，Linux系统下 com.example → com/example
     *
     * @param packageName Java包名（可为null或空字符串）
     * @return 系统自适应的文件路径
     */
    public static String packageToSystemFilePath(String packageName) {
        return packageToCustomFilePath(packageName, File.separator);
    }

    /**
     * 自定义分隔符的文件路径转换（灵活支持各种分隔符需求）
     *
     * @param packageName Java包名（可为null或空字符串）
     * @param separator   自定义文件分隔符（如 "/", "\\", "-" 等）
     * @return 自定义分隔符的文件路径
     * @throws IllegalArgumentException 当分隔符为null或空字符串时抛出
     */
    public static String packageToCustomFilePath(String packageName, String separator) {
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