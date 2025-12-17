package com.example.generator.core.config;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;

import java.nio.file.Paths;

/**
 * 代码生成器全局配置类
 */
@Getter
@Builder(toBuilder = true)
public class GlobalConfig {

    /**
     * 生成文件输出根目录（必填）
     */
    @NonNull
    @Builder.Default
    private final String outputDir = Paths.get(System.getProperty("user.dir"), "src", "main", "java").toString();

    /**
     * 要生成的表
     */
    private String[] includeTables;

    /**
     * 要排除的表
     */
    private String[] excludeTables;

    /**
     * 逻辑删除字段
     */
    private String logicDeleteColumn;

}
