package com.example.excel.parse;

import cn.hutool.poi.excel.ExcelUtil;
import com.example.excel.model.Cell;
import com.example.excel.model.EmbedExcelImage;
import lombok.Getter;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SheetXmlParserHandler extends DefaultHandler {

    @Getter
    private final Map<String, EmbedExcelImage> dispimgExcelImageMap;


    private String rowTag;

    private String cTag;

    private final StringBuilder content;

    private int rowIndex;

    private int colIndex;

    public SheetXmlParserHandler() {
        dispimgExcelImageMap = new HashMap<>();
        content = new StringBuilder();
    }


    // 遇到元素开始标签时触发
    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        content.setLength(0);
        if ("row".equals(qName)) {
            rowTag = qName;
            String r = attributes.getValue("r").trim();
            rowIndex = Integer.parseInt(r) - 1;
        }
        if ("c".equals(qName) && rowTag != null) {
            cTag = qName;
            String c = attributes.getValue("r").trim().replaceAll("\\d", "");
            colIndex = ExcelUtil.colNameToIndex(c);
        }

    }

    // 遇到标签内文本时触发
    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        content.append(ch, start, length);
    }

    // 遇到元素结束标签时触发
    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if ("v".equals(qName) && rowTag != null && cTag != null) {
            String value = content.toString().trim();
            if (value.startsWith("=DISPIMG(\"")) {
                String dispimgId = value.replace("=DISPIMG(\"", "").replace("\",1)", "");
                EmbedExcelImage embedExcelImage = dispimgExcelImageMap.computeIfAbsent(dispimgId, k -> {
                    EmbedExcelImage excelImage = new EmbedExcelImage();
                    excelImage.setCellList(new ArrayList<>());
                    return excelImage;
                });
                embedExcelImage.setDispimgId(dispimgId);
                List<Cell> cellList = embedExcelImage.getCellList();
                cellList.add(new Cell(rowIndex, colIndex));
            }
        }
        if ("row".equals(qName) && rowTag != null) {
            rowTag = null;
            cTag = null;
        }
    }


}
