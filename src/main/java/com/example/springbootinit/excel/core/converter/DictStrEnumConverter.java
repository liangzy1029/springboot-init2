package com.example.springbootinit.excel.core.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.example.springbootinit.annotation.ExcelDictStrEnum;
import com.example.springbootinit.model.enums.DictStrEnum;

public class DictStrEnumConverter implements Converter<String> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        String value = cellData.getStringValue();
        if (StrUtil.isBlank(value)) {
            return null;
        }
        ExcelDictStrEnum excelDictStrEnum = contentProperty.getField().getAnnotation(ExcelDictStrEnum.class);
        Class<? extends DictStrEnum> dictStrEnumClass = excelDictStrEnum.value();
        DictStrEnum dictStrEnum = DictStrEnum.getEnumByText(dictStrEnumClass, value);
        return dictStrEnum == null ? null : dictStrEnum.getValue();
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        WriteCellData<String> writeCellData = new WriteCellData<>();
        if (StrUtil.isBlank(value)) {
            return writeCellData;
        }
        ExcelDictStrEnum excelDictStrEnum = contentProperty.getField().getAnnotation(ExcelDictStrEnum.class);
        Class<? extends DictStrEnum> dictStrEnumClass = excelDictStrEnum.value();
        DictStrEnum dictStrEnum = DictStrEnum.getEnumByValue(dictStrEnumClass, value);
        String enumText =  dictStrEnum == null ? "" : dictStrEnum.getText();
        writeCellData.setType(CellDataTypeEnum.STRING);
        writeCellData.setStringValue(enumText);
        return writeCellData;
    }
}
