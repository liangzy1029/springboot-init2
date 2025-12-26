package com.example.excel;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.example.excel.function.ImageConsumer;
import com.example.excel.model.ImageData;
import com.example.excel.model.ImageInfo;
import com.example.excel.util.ExcelEmBedImageUtil;
import com.example.excel.util.ExcelFloatImageUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Excel图片提取工具类
 */
public class ExcelImageUtil {

    /**
     * 提取Excel指定sheet的所有图片，按单元格坐标分组
     *
     * @param excelPath      Excel文件路径（不能为空/不存在）
     * @param sheetNo        sheet索引（从0开始，需小于sheet总数）
     * @param imageHandleDir 临时目录路径（用于解压Excel临时文件）
     * @return 键：使用 buildCellKey() 方法生成，值：图片数据列表
     */
    public static Map<String, List<ImageData>> extractImageToMemory(String excelPath, int sheetNo, String imageHandleDir) {
        try {
            Map<String, List<ImageData>> resultMap = new HashMap<>();
            // 定义图片消费逻辑
            ImageConsumer consumer = (row, col, imageBytes, suffix) -> {
                String cellKey = buildCellKey(row, col);
                ImageData imageData = new ImageData();
                imageData.setData(imageBytes);
                imageData.setSuffix(suffix);
                List<ImageData> imageDataList = resultMap.computeIfAbsent(cellKey, k -> new ArrayList<>());
                imageDataList.add(imageData);
            };
            // 提取 Excel 图片提
            extractImage(excelPath, sheetNo, imageHandleDir, consumer);
            return resultMap;
        } finally {
            FileUtil.del(imageHandleDir);
        }

    }

    /**
     * 提取Excel图片并写入本地目录
     * 目录结构：localDirPath/行-列_自增数字.扩展名
     *
     * @param excelPath      Excel文件路径（不能为空/不存在）
     * @param sheetNo        sheet索引（从0开始，需小于sheet总数）
     * @param imageOutputDir 图片输出目录
     * @return 键：使用 buildCellKey() 方法生成，值：图片数据列表
     */
    public static Map<String, List<ImageInfo>> extractImageToLocal(String excelPath, int sheetNo, String imageOutputDir) {
        HashMap<String, List<ImageInfo>> resultMap = new HashMap<>();
        AtomicInteger atomicCount = new AtomicInteger(0);
        Path outputDirPath = Paths.get(imageOutputDir);
        // 定义图片消费逻辑
        ImageConsumer consumer = (row, col, imageBytes, suffix) -> {
            String cellKey = buildCellKey(row, col);
            // 文件名
            String fileName = String.format("%s_%d.%s", cellKey, atomicCount.addAndGet(1), suffix);
            // 写入图片到本地
            FileUtil.writeBytes(imageBytes, outputDirPath.resolve(fileName).toFile());
            List<ImageInfo> imageInfoList = resultMap.computeIfAbsent(cellKey, k -> new ArrayList<>());
            ImageInfo imageInfo = new ImageInfo();
            imageInfo.setFileName(fileName);
            imageInfo.setSuffix(suffix);
            imageInfoList.add(imageInfo);
        };
        // 提取 Excel 图片提
        extractImage(excelPath, sheetNo, imageOutputDir, consumer);
        return resultMap;
    }

    /**
     * Excel 图片提取
     *
     * @param excelPath      Excel文件路径（不能为空/不存在）
     * @param sheetNo        sheet索引（从0开始，需小于sheet总数）
     * @param imageHandleDir 临时目录路径（用于解压Excel临时文件）
     * @param consumer       图片消费
     */
    public static void extractImage(String excelPath, int sheetNo, String imageHandleDir, ImageConsumer consumer) {
        if (StrUtil.isBlank(excelPath)) {
            return;
        }
        // 1. 嵌入式单元格图片
        ExcelEmBedImageUtil.extractImage(excelPath, sheetNo, imageHandleDir, consumer);
        // 2. 提取浮动图片（XSSF/HSSF）
        ExcelFloatImageUtil.extractImage(excelPath, sheetNo, consumer);
    }

    /**
     * 从本地获取 Excel 图片
     */
    public static ImageData getImageFromLocal(String imageRootDir, ImageInfo imageInfo) {
        ArrayList<ImageInfo> imageInfoList = new ArrayList<>();
        imageInfoList.add(imageInfo);
        List<ImageData> list = getImageFromLocal(imageRootDir, imageInfoList);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    /**
     * 从本地获取 Excel 图片
     */
    public static List<ImageData> getImageFromLocal(String imageRootDir, List<ImageInfo> imageInfoList) {
        ArrayList<ImageData> list = new ArrayList<>();
        if (StrUtil.isBlank(imageRootDir) || CollUtil.isEmpty(imageInfoList)) {
            return list;
        }
        for (ImageInfo imageInfo : imageInfoList) {
            String fileName = imageInfo.getFileName();
            String suffix = imageInfo.getSuffix();
            if (StrUtil.isBlank(fileName)) {
                continue;
            }
            byte[] bytes = FileUtil.readBytes(Paths.get(imageRootDir, fileName));
            ImageData imageData = new ImageData();
            imageData.setData(bytes);
            imageData.setSuffix(suffix);
            list.add(imageData);
        }
        return list;
    }

    /**
     * 构建单元格唯一标识键（行-列）
     *
     * @param row 行号
     * @param col 列号
     * @return 单元格键（如"10-5"）
     */
    public static String buildCellKey(int row, int col) {
        return String.format("%d-%d", row, col);
    }

}