package com.example.springbootinit.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Getter
@Configuration
public class SystemConfig {

    /**
     * 管理员用户ID
     */
    @Value("${system.config.admin-user-id:0}")
    private Long adminUserId;

    /**
     * 系统文件保存路径
     */
    @Value("${system.config.file-save-root-dir}")
    private String fileSaveRootDir = "dd";


}
