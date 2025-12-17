package com.example.generator.core.utils;

import lombok.Getter;

/**
 * MySQL数据类型与Java包装类型映射枚举（Java类型以字符串表示）
 * 包含常见MySQL类型对应的Java包装类简单名和完整类路径（均为字符串格式）
 */
@Getter
public enum XmlTypeMapping {
    // 数字类型
    TINYINT("TINYINT", "TINYINT"),
    TINYINT_1("TINYINT(1)", "TINYINT"),
    SMALLINT("SMALLINT", "SMALLINT"),
    MEDIUMINT("MEDIUMINT", "MEDIUMINT"),
    INT("INT", "INTEGER"),
    INTEGER("INTEGER", "INTEGER"),
    BIGINT("BIGINT", "BIGINT"),
    FLOAT("FLOAT", "FLOAT"),
    DOUBLE("DOUBLE", "DOUBLE"),
    DECIMAL("DECIMAL", "DECIMAL"),
    NUMERIC("NUMERIC", "NUMERIC"),
    BIT("BIT", "BIT"),

    // 字符串类型
    CHAR("CHAR", "CHAR"),
    VARCHAR("VARCHAR", "VARCHAR"),
    TEXT("TEXT", "LONGNVARCHAR"),
    TINYTEXT("TINYTEXT", "TINYTEXT"),
    MEDIUMTEXT("MEDIUMTEXT", "MEDIUMTEXT"),
    LONGTEXT("LONGTEXT", "LONGTEXT"),
    ENUM("ENUM", "ENUM"),
    SET("SET", "SET"),

    // 日期时间类型
    DATE("DATE", "DATE"),
    TIME("TIME", "TIME"),
    DATETIME("DATETIME", "TIMESTAMP"),
    TIMESTAMP("TIMESTAMP", "TIMESTAMP"),

    // 二进制类型
    BINARY("BINARY", "BINARY"),
    VARBINARY("VARBINARY", "VARBINARY"),
    BLOB("BLOB", "BLOB"),
    TINYBLOB("TINYBLOB", "TINYBLOB"),
    MEDIUMBLOB("MEDIUMBLOB", "MEDIUMBLOB"),
    LONGBLOB("LONGBLOB", "LONGBLOB");


    private final String mysqlType;

    private final String xmlDbType;


    /**
     * 构造方法（直接存储字符串格式的Java类型信息）
     *
     * @param mysqlType MySQL数据类型
     * @param xmlDbType Java包装类简单名（字符串）
     */
    XmlTypeMapping(String mysqlType, String xmlDbType) {
        this.mysqlType = mysqlType.toUpperCase();
        this.xmlDbType = xmlDbType;
    }

    /**
     * 精确匹配：根据MySQL类型获取枚举（严格匹配完整类型名）
     *
     * @param mysqlType MySQL数据类型（忽略大小写，如：int、varchar(255)、tinyint(1)）
     * @return 匹配的枚举，无匹配返回null
     */
    public static XmlTypeMapping getByMysqlType(String mysqlType) {
        if (mysqlType == null || mysqlType.trim().isEmpty()) {
            return null;
        }
        String upperType = mysqlType.trim().toUpperCase();
        for (XmlTypeMapping mapping : values()) {
            if (mapping.mysqlType.equals(upperType)) {
                return mapping;
            }
        }
        return null;
    }

}