package com.example.excel.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;

import java.util.HashMap;
import java.util.Map;

/**
 * 导入 Excel 基本监听器
 *
 * @param <T>
 */
public abstract class BaseExcelListener<T> extends AnalysisEventListener<T> {

    protected final Map<String, Integer> columnMap = new HashMap<>();

    @Override
    public final void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        headMap.forEach((k, v) -> {
            columnMap.put(v.getStringValue(), v.getColumnIndex());
        });
        invokeHead(headMap, context, columnMap);
    }

    @Override
    public final void invoke(T t, AnalysisContext analysisContext) {
        Integer sheetNo = analysisContext.readSheetHolder().getSheetNo();
        Integer row = analysisContext.readSheetHolder().getRowIndex();
        invoke(t, sheetNo, row, analysisContext);
    }

    abstract public void invoke(T t, int sheetNo, int row, AnalysisContext analysisContext);

    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context, Map<String, Integer> columnMap) {
    }

}
