package com.example.springbootinit.model.enums;

/**
 * 字典枚举通用接口
 */
public interface DictIntEnum {

    /**
     * 获取枚举的文本描述
     */
    String getText();

    /**
     * 获取枚举的业务值
     */
    Integer getValue();

    /**
     * 根据 value 获取指定枚举类型的实例
     *
     * @param enumClass 枚举类
     * @param value     枚举值
     * @return 枚举实例（null 表示未匹配）
     */
    static <T extends DictIntEnum> T getEnumByValue(Class<T> enumClass, Integer value) {
        if (value == null || enumClass == null || !enumClass.isEnum()) {
            return null;
        }
        // 遍历枚举常量匹配value
        for (T enumConstant : enumClass.getEnumConstants()) {
            if (enumConstant.getValue().equals(value)) {
                return enumConstant;
            }
        }
        return null;
    }

    /**
     * 根据 text 获取指定枚举类型的实例
     *
     * @param enumClass 枚举类
     * @param text      文本描述
     * @return 枚举实例（null 表示未匹配）
     */
    static <T extends DictIntEnum> T getEnumByText(Class<T> enumClass, String text) {
        if (text == null || enumClass == null || !enumClass.isEnum()) {
            return null;
        }
        for (T enumConstant : enumClass.getEnumConstants()) {
            if (enumConstant.getText().equals(text)) {
                return enumConstant;
            }
        }
        return null;
    }

}