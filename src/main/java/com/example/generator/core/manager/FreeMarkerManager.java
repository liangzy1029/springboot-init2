package com.example.generator.core.manager;

import freemarker.template.Configuration;
import freemarker.template.Template;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FreeMarkerManager {

    public void doGenerate(String inputPath, String outputPath, Object dataModel) throws Exception {
        if (inputPath == null || outputPath == null) {
            return;
        }
        // new 出 Configuration 对象，参数为 FreeMarker 版本号
        Configuration configuration = new Configuration(Configuration.VERSION_2_3_31);

        // 指定模板文件所在的路径
        File templateDir = new File(inputPath).getParentFile();
        configuration.setDirectoryForTemplateLoading(templateDir);

        // 设置模板文件使用的字符集
        configuration.setDefaultEncoding("utf-8");

        // 创建模板对象，加载指定模板
        String templateName = new File(inputPath).getName();
        Template template = configuration.getTemplate(templateName);

        // 文件不存在则创建文件和父目录
        Path filePath = Paths.get(outputPath);
        if (Files.notExists(filePath)) {
            // 创建父目录（如果不存在）
            Files.createDirectories(filePath.getParent());
            // 创建文件
            Files.createFile(filePath);
        }

        // 生成
        Writer out = new FileWriter(outputPath);
        template.process(dataModel, out);

        // 关闭流
        out.close();
    }

}
