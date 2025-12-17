package com.example.springbootinit.excel.core.converter;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ImageData;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class LocalImageStringConverter implements Converter<String> {

    // 实现支持的Java类型（读取时转换为String）
    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    // 实现支持的Excel类型
    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.EMPTY;
    }

    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return null;
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (StrUtil.isBlank(value)) {
            return Converter.super.convertToExcelData(value, contentProperty, globalConfiguration);
        }
        WriteCellData<?> writeCellData = new WriteCellData<>();
        // 这里可以设置为 EMPTY 则代表不需要其他数据了
        writeCellData.setType(CellDataTypeEnum.EMPTY);
        // 可以放入多个图片
        List<ImageData> imageDataList = new ArrayList<>();
        writeCellData.setImageDataList(imageDataList);
        ImageData imageData = new ImageData();
        imageData.setImageType(ImageData.ImageType.PICTURE_TYPE_PNG);
        // 从本地获取图片
        try {
            byte[] imageBytes = FileUtil.readBytes(Paths.get(value).toString());
            imageData.setImage(imageBytes);
            imageDataList.add(imageData);
        } catch (Exception e) {
            log.error("图片加载失败，图片路径：{}", value);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "图片加载失败");
        }

        return writeCellData;
    }

}
