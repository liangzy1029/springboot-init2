package com.example.springbootinit.model.enums;

import lombok.Getter;

/**
 * 文件上传业务类型枚举
 */
@Getter
public enum DictFileUploadBiz {

    USER_AVATAR("user_avatar", "用户头像");

    private final String value;

    private final String text;

    DictFileUploadBiz(String value, String text) {
        this.value = value;
        this.text = text;
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value
     * @return
     */
    public static DictFileUploadBiz getEnumByValue(String value) {
        if (value == null) {
            return null;
        }
        for (DictFileUploadBiz anEnum : DictFileUploadBiz.values()) {
            if (anEnum.value.equals(value)) {
                return anEnum;
            }
        }
        return null;
    }


}
