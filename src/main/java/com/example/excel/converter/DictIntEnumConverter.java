package com.example.excel.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.example.excel.annotation.ExcelDictIntEnum;
import com.example.springbootinit.model.enums.DictIntEnum;

/**
 * Excel 字典数据转换
 */
public class DictIntEnumConverter implements Converter<Integer> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Integer.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Integer convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        String value = cellData.getStringValue();
        ExcelDictIntEnum excelDictIntEnum = contentProperty.getField().getAnnotation(ExcelDictIntEnum.class);
        if (StrUtil.isBlank(value) || excelDictIntEnum == null) {
            return null;
        }
        Class<? extends DictIntEnum> dictIntEnumClass = excelDictIntEnum.value();
        DictIntEnum dictIntEnum = DictIntEnum.getEnumByText(dictIntEnumClass, value);
        return dictIntEnum == null ? null : dictIntEnum.getValue();
    }

    @Override
    public WriteCellData<?> convertToExcelData(Integer value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        WriteCellData<String> writeCellData = new WriteCellData<>();
        ExcelDictIntEnum excelDictIntEnum = contentProperty.getField().getAnnotation(ExcelDictIntEnum.class);
        if (value == null || excelDictIntEnum == null) {
            return writeCellData;
        }
        Class<? extends DictIntEnum> dictIntEnumClass = excelDictIntEnum.value();
        DictIntEnum dictIntEnum = DictIntEnum.getEnumByValue(dictIntEnumClass, value);
        String enumText = dictIntEnum == null ? "" : dictIntEnum.getText();
        writeCellData.setType(CellDataTypeEnum.STRING);
        writeCellData.setStringValue(enumText);
        return writeCellData;
    }
}
