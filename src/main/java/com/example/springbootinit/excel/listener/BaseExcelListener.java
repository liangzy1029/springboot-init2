package com.example.springbootinit.excel.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;

import java.util.HashMap;
import java.util.Map;


public abstract class BaseExcelListener<T> extends AnalysisEventListener<T> {

    private final Map<String, Integer> columnMap = new HashMap<>();

    abstract public void invoke(T t, int sheetNo, int row, Map<String, Integer> columnMap, AnalysisContext analysisContext);


    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        headMap.forEach((k, v) -> {
            columnMap.put(v.getStringValue(), v.getColumnIndex());
        });
        invokeHead(headMap, context, columnMap);
    }

    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context, Map<String, Integer> columnMap) {

    }

    @Override
    public void invoke(T t, AnalysisContext analysisContext) {
        invoke(t, analysisContext.readSheetHolder().getSheetNo(), analysisContext.readSheetHolder().getRowIndex(), columnMap, analysisContext);
    }

}
