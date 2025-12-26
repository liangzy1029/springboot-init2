package com.example.springbootinit.manager;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.ReadListener;
import com.example.excel.handler.ImageCellWriteHandler;
import com.example.springbootinit.constant.FileConstant;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.function.Function;

@Slf4j
@Component
public class ExcelManager {

    public <T> void importData(MultipartFile multipartFile, Class<?> head, ReadListener<T> listener) {
        importData(multipartFile, head, excelFilePath -> listener);
    }

    @SneakyThrows
    public <T> void importData(MultipartFile multipartFile, Class<?> head, Function<String, ReadListener<T>> listenerFunction) {
        // 创建保存excel的根目录
        File mkdir = FileUtil.mkdir(FileConstant.EXCEL_FILE_TEMP_SAVE_DIR);
        if (!mkdir.exists()) {
            log.error("excel 导入，保存excel根目录创建失败，目录：{}", FileConstant.EXCEL_FILE_TEMP_SAVE_DIR);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "数据导入失败");
        }
        String excelFileName = UUID.fastUUID().toString(true);
        String excelFileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        Path excelFilePath = Paths.get(FileConstant.EXCEL_FILE_TEMP_SAVE_DIR, excelFileName + "." + excelFileSuffix);
        try {
            multipartFile.transferTo(excelFilePath);
            try (InputStream inputStream = new FileInputStream(excelFilePath.toFile())) {
                EasyExcel.read(inputStream, head, listenerFunction.apply(excelFilePath.toString())).sheet().doRead();
            }
        } finally {
            // 删除临时 Excel 文件
            FileUtil.del(excelFilePath);
        }
    }

    public <T> void exportData(String fileName, Class<T> model, Collection<T> data, HttpServletResponse response) {
        try {
            // 1. 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            // 文件名编码,防止中文乱码
            String encodeFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=" + encodeFileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), model).sheet("数据").registerWriteHandler(new ImageCellWriteHandler()).doWrite(data);
        } catch (Exception e) {
            log.error("excel 导出失败,文件名 {}", fileName, e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "导出数据失败");
        }
    }

}
