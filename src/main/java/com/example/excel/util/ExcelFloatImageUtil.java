package com.example.excel.util;

import com.example.excel.function.ImageConsumer;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.*;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

@Slf4j
public class ExcelFloatImageUtil {

    /**
     * 提取 Excel 浮动的图片
     */
    @SneakyThrows
    public static void extractImage(String excelPath, int sheetNum, ImageConsumer consumer) {
        try (
                InputStream excelIs = new FileInputStream(excelPath);
                Workbook workbook = WorkbookFactory.create(excelIs)
        ) {
            Sheet sheet = workbook.getSheetAt(sheetNum);
            // 区分Excel版本提取图片
            if (workbook instanceof org.apache.poi.xssf.usermodel.XSSFWorkbook) {
                extractXSSFSheetImages((XSSFSheet) sheet, consumer);
            } else if (workbook instanceof org.apache.poi.hssf.usermodel.HSSFWorkbook) {
                extractHSSFSheetImages((HSSFSheet) sheet, consumer);
            } else {
                log.warn("不支持的Excel工作簿类型: {}", workbook.getClass().getSimpleName());
            }
        }
    }

    /**
     * 提取XSSF（.xlsx）Sheet中的浮动图片
     */
    public static void extractXSSFSheetImages(XSSFSheet sheet, ImageConsumer consumer) {
        XSSFDrawing drawing = sheet.getDrawingPatriarch();
        if (drawing == null) {
            log.debug("XSSFSheet[{}]无绘图对象，跳过浮动图片提取", sheet.getSheetName());
            return;
        }
        List<XSSFShape> shapes = drawing.getShapes();
        for (XSSFShape shape : shapes) {
            if (shape instanceof XSSFPicture picture) {
                XSSFClientAnchor anchor = picture.getClientAnchor();
                XSSFPictureData pictureData = picture.getPictureData();
                int row = anchor.getRow1();
                int col = anchor.getCol1();
                byte[] imageBytes = pictureData.getData();
                String suffix = pictureData.suggestFileExtension();
                consumer.accept(row, col, imageBytes, suffix);
            }
        }
    }

    /**
     * 提取HSSF（.xls）Sheet中的浮动图片
     */
    public static void extractHSSFSheetImages(HSSFSheet sheet, ImageConsumer consumer) {
        HSSFPatriarch drawing = sheet.getDrawingPatriarch();
        if (drawing == null) {
            log.debug("HSSFSheet[{}]无绘图对象，跳过浮动图片提取", sheet.getSheetName());
            return;
        }
        List<HSSFShape> shapes = drawing.getChildren();
        for (HSSFShape shape : shapes) {
            if (shape instanceof HSSFPicture picture) {
                HSSFClientAnchor anchor = picture.getClientAnchor();
                HSSFPictureData pictureData = picture.getPictureData();
                int row = anchor.getRow1();
                int col = anchor.getCol1();
                byte[] imageBytes = pictureData.getData();
                String suffix = pictureData.suggestFileExtension();
                consumer.accept(row, col, imageBytes, suffix);
            }
        }
    }


}
