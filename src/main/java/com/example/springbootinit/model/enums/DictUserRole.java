package com.example.springbootinit.model.enums;

import lombok.Getter;

/**
 * 用户角色枚举
 */
@Getter
public enum DictUserRole implements DictStrEnum {

    USER("user", "普通用户"),
    ADMIN("admin", "管理员");

    private final String value;

    private final String text;

    DictUserRole(String value, String text) {
        this.value = value;
        this.text = text;
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value 枚举值的 value
     * @return 枚举值
     */
    public static DictUserRole getEnumByValue(String value) {
        return DictStrEnum.getEnumByValue(DictUserRole.class, value);
    }

    /**
     * 根据 text 获取枚举
     *
     * @param text 枚举值的 text
     * @return 枚举值
     */
    public static DictUserRole getEnumByText(String text) {
        return DictStrEnum.getEnumByText(DictUserRole.class, text);
    }


}