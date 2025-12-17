package com.example.springbootinit.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.ReadListener;
import com.example.springbootinit.excel.core.handler.ImageCellWriteHandler;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.model.vo.UserVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;

@Slf4j
@Component
public class ExcelManager {


    public <T> void importData(String excelFilePath, ReadListener<T> listener) throws IOException {
        try (InputStream inputStream = new FileInputStream(excelFilePath)) {
            EasyExcel.read(inputStream, UserVO.class, listener).sheet().doRead();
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
            // response.reset();
            // response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            // response.setStatus(HttpServletResponse.SC_OK);
            // response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            // response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            // response.setHeader("Cache-Control", "no-cache, no-store");
            log.error("excel 导出失败,文件名 {}", fileName, e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "导出数据失败");
        }
    }

}
