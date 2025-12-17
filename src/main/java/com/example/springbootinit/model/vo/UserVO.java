package com.example.springbootinit.model.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.example.springbootinit.annotation.ExcelDictStrEnum;
import com.example.springbootinit.excel.core.converter.DictStrEnumConverter;
import com.example.springbootinit.excel.core.converter.LocalImageStringConverter;
import com.example.springbootinit.model.enums.DictUserRole;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户视图（脱敏）
 */
@Data
@ContentRowHeight(64)
@ColumnWidth(32)
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelIgnore
    private Long id;

    /**
     * 用户账号
     */
    @ExcelProperty(value = "用户账号")
    private String userAccount;

    /**
     * 用户昵称
     */
    @ExcelProperty(value = "用户昵称")
    private String userName;

    /**
     * 用户头像
     */
    @ExcelProperty(value = "用户头像", converter = LocalImageStringConverter.class)
    private String userAvatar;

    /**
     * 用户简介
     */
    @ExcelProperty(value = "用户简介")
    private String userProfile;

    /**
     * 用户角色：user/admin
     */
    @ExcelProperty(value = "用户角色", converter = DictStrEnumConverter.class)
    @ExcelDictStrEnum(DictUserRole.class)
    private String userRole;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}
