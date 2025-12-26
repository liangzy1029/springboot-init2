package com.example.excel.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.example.excel.ExcelImageUtil;
import com.example.excel.model.ImageData;
import com.example.excel.model.ImageInfo;
import com.example.springbootinit.constant.FileConstant;
import com.example.springbootinit.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 导入 Excel 监听器（带图片）
 *
 * @param <T>
 */
@Slf4j
@RequiredArgsConstructor
public abstract class ImageExcelListener<T> extends BaseExcelListener<T> {

    protected final String excelFilePath;

    protected final ImageExcelListener<T>.ImageHelper imageHelper = new ImageExcelListener<T>.ImageHelper();

    private String excelImageOutputDir;

    protected Map<String, List<ImageInfo>> imageInfosMap;

    private int currentRowIndex = 0;

    @Override
    public final void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context, Map<String, Integer> columnMap) {
        Integer sheetNo = context.readSheetHolder().getSheetNo();
        currentRowIndex = context.readRowHolder().getRowIndex();
        Path path = Paths.get(excelFilePath);
        String excelFileName = FileUtil.mainName(path.toString());
        excelImageOutputDir = Paths.get(FileConstant.EXCEL_IMAGE_TEMP_SAVE_DIR, excelFileName + "_" + sheetNo.toString()).toString();
        FileUtil.mkdir(excelImageOutputDir);
        // 保存所有 Excel 图片到本地
        imageInfosMap = ExcelImageUtil.extractImageToLocal(excelFilePath, sheetNo, excelImageOutputDir);
        invokeHeadWithImage(headMap, context, columnMap);
    }

    @Override
    public final void invoke(T t, int sheetNo, int row, AnalysisContext analysisContext) {
        try {
            currentRowIndex = row;
            invokeWithImage(t, row, imageHelper, analysisContext);
        } catch (Exception e) {
            log.info("Excel 导入出现异常，执行删除 Excel 图片临时目录：{}", excelImageOutputDir);
            FileUtil.del(excelImageOutputDir);
            if (e instanceof BusinessException) {
                log.error("Excel ImportData BusinessException：{}", e.getMessage(), e);
                throw new BusinessException(((BusinessException) e).getCode(), e.getMessage());
            }
            log.error("Excel ImportData SystemException：{}", e.getMessage(), e);
            throw new RuntimeException("Excel 数据导入失败，异常信息：" + e.getMessage());
        }
    }

    @Override
    public final void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 删除所有 Excel 临时图片
        FileUtil.del(excelImageOutputDir);
        doAfterAllAnalysedWithImage(analysisContext);
    }

    public void invokeHeadWithImage(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context, Map<String, Integer> columnMap) {
    }

    abstract public void invokeWithImage(T t, int row, ImageExcelListener<?>.ImageHelper imageHelper, AnalysisContext analysisContext);

    abstract public void doAfterAllAnalysedWithImage(AnalysisContext analysisContext);


    public class ImageHelper {

        public ImageData getImageData(String columnName) {
            Integer col = columnMap.get(columnName);
            if (col == null) {
                return null;
            }
            return getImageData(col);
        }

        public ImageData getImageData(int columnIndex) {
            String key = ExcelImageUtil.buildCellKey(currentRowIndex, columnIndex);
            List<ImageInfo> imageInfoList = imageInfosMap.get(key);
            if (CollUtil.isEmpty(imageInfoList)) {
                return null;
            }
            return ExcelImageUtil.getImageFromLocal(excelImageOutputDir, imageInfoList.get(0));
        }

        public List<ImageData> getImageDataList(String columnName) {
            Integer col = columnMap.get(columnName);
            if (col == null) {
                return new ArrayList<>();
            }
            return getImageDataList(col);
        }

        public List<ImageData> getImageDataList(int columnIndex) {
            String key = ExcelImageUtil.buildCellKey(currentRowIndex, columnIndex);
            List<ImageInfo> imageInfoList = imageInfosMap.get(key);
            return ExcelImageUtil.getImageFromLocal(excelImageOutputDir, imageInfoList);
        }
    }
}
