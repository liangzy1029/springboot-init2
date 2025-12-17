package com.example.generator.core.utils;

import lombok.Getter;

/**
 * MySQL数据类型与Java包装类型映射枚举（Java类型以字符串表示）
 * 包含常见MySQL类型对应的Java包装类简单名和完整类路径（均为字符串格式）
 */
@Getter
public enum TypeMapping {
    // 数字类型
    TINYINT("TINYINT", "Integer", "java.lang.Integer"),
    TINYINT_1("TINYINT(1)", "Boolean", "java.lang.Boolean"),
    SMALLINT("SMALLINT", "Integer", "java.lang.Integer"),
    MEDIUMINT("MEDIUMINT", "Integer", "java.lang.Integer"),
    INT("INT", "Integer", "java.lang.Integer"),
    INTEGER("INTEGER", "Integer", "java.lang.Integer"),
    BIGINT("BIGINT", "Long", "java.lang.Long"),
    FLOAT("FLOAT", "Float", "java.lang.Float"),
    DOUBLE("DOUBLE", "Double", "java.lang.Double"),
    DECIMAL("DECIMAL", "BigDecimal", "java.math.BigDecimal"),
    NUMERIC("NUMERIC", "BigDecimal", "java.math.BigDecimal"),
    BIT("BIT", "Integer", "java.lang.Integer"),

    // 字符串类型
    CHAR("CHAR", "String", "java.lang.String"),
    VARCHAR("VARCHAR", "String", "java.lang.String"),
    TEXT("TEXT", "String", "java.lang.String"),
    TINYTEXT("TINYTEXT", "String", "java.lang.String"),
    MEDIUMTEXT("MEDIUMTEXT", "String", "java.lang.String"),
    LONGTEXT("LONGTEXT", "String", "java.lang.String"),
    ENUM("ENUM", "String", "java.lang.String"),
    SET("SET", "String", "java.lang.String"),

    // 日期时间类型
    DATE("DATE", "LocalDateTime", "java.time.LocalDateTime"),
    TIME("TIME", "LocalDateTime", "java.time.LocalDateTime"),
    DATETIME("DATETIME", "LocalDateTime", "java.time.LocalDateTime"),
    TIMESTAMP("TIMESTAMP", "LocalDateTime", "java.time.LocalDateTime"), // 带时区
    YEAR("YEAR", "Integer", "java.lang.Integer"),

    // 二进制类型
    BINARY("BINARY", "Byte[]", "java.lang.Byte"),
    VARBINARY("VARBINARY", "Byte[]", "java.lang.Byte"),
    BLOB("BLOB", "Byte[]", "java.lang.Byte[]"),
    TINYBLOB("TINYBLOB", "Byte[]", "java.lang.Byte"),
    MEDIUMBLOB("MEDIUMBLOB", "Byte[]", "java.lang.Byte"),
    LONGBLOB("LONGBLOB", "Byte[]", "java.lang.Byte");

    /**
     * MySQL数据类型（大写，如：INT、VARCHAR、DATETIME）
     * -- GETTER --
     * 获取MySQL数据类型（字符串）
     */
    private final String mysqlType;
    /**
     * Java包装类简单名（字符串格式，如：Integer、String、BigDecimal）
     * -- GETTER --
     * 获取Java包装类简单名（字符串格式，如：Integer、String、LocalDateTime）
     */
    private final String javaType;
    /**
     * Java包装类完整类路径（字符串格式，如：java.lang.Integer、java.math.BigDecimal）
     * -- GETTER --
     * 获取Java包装类完整类路径（字符串格式，如：java.lang.Integer、java.time.LocalDateTime）
     */
    private final String javaTypeFull;

    /**
     * 构造方法（直接存储字符串格式的Java类型信息）
     *
     * @param mysqlType    MySQL数据类型
     * @param javaType     Java包装类简单名（字符串）
     * @param javaTypeFull Java包装类完整类路径（字符串）
     */
    TypeMapping(String mysqlType, String javaType, String javaTypeFull) {
        this.mysqlType = mysqlType.toUpperCase();
        this.javaType = javaType;
        this.javaTypeFull = javaTypeFull;
    }

    /**
     * 精确匹配：根据MySQL类型获取枚举（严格匹配完整类型名）
     *
     * @param mysqlType MySQL数据类型（忽略大小写，如：int、varchar(255)、tinyint(1)）
     * @return 匹配的枚举，无匹配返回null
     */
    public static TypeMapping getByMysqlType(String mysqlType) {
        if (mysqlType == null || mysqlType.trim().isEmpty()) {
            return null;
        }
        String upperType = mysqlType.trim().toUpperCase();
        for (TypeMapping mapping : values()) {
            if (mapping.mysqlType.equals(upperType)) {
                return mapping;
            }
        }
        return null;
    }

}