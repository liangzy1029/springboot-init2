package com.example.generator;

import cn.hutool.core.lang.Dict;
import cn.hutool.setting.yaml.YamlUtil;
import com.example.generator.core.CodeGenerator;
import com.example.generator.core.config.ExcludeColumnConfig;
import com.example.generator.core.config.GlobalConfig;
import com.example.generator.core.config.PackageConfig;

import java.nio.file.Paths;
import java.util.Map;

/**
 * MyBatis 代码生成器
 */
public class MyBatisCodeGenerator {

    // 要生成的表名
    private static final String[] TABLE_NAMES = {"demo"};

    public static void main(String[] args) {
        // 获取数据元信息
        Dict dict = YamlUtil.loadByPath("application.yml");
        Map<String, Object> dataSourceConfig = dict.getByPath("spring.datasource");
        String url = String.valueOf(dataSourceConfig.get("url"));
        String username = String.valueOf(dataSourceConfig.get("username"));
        String password = String.valueOf(dataSourceConfig.get("password"));

        CodeGenerator.create(url, username, password)
                .globalConfig(
                        GlobalConfig.builder()
                                .includeTables(TABLE_NAMES)
                                .outputDir(Paths.get(System.getProperty("user.dir")).toString())
                                .logicDeleteColumn("isDelete")
                                .build()
                )
                .packageConfig(
                        PackageConfig.builder()
                                .parent("com.example.springbootinit")
                                .build()
                )
                .excludeColumnConfig(
                        ExcludeColumnConfig.builder()
                                .dtoVoVOCommon(new String[]{"updateTime", "isDelete"})
                                .addDTO(new String[]{"id", "createTime"})
                                .updateDTO(new String[]{"createTime"})
                                .build()
                )
                .execute();


    }

}

