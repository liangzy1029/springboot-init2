package com.example.springbootinit.excel.core.parse;

import cn.hutool.poi.excel.ExcelUtil;
import lombok.Getter;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.HashMap;
import java.util.Map;

public class SheetXmlParserHandler extends DefaultHandler {


    @Getter
    private final Map<String, DispimgExcelImage> dispimgExcelImageMap;

    private DispimgExcelImage currentDispIMGExcelImage;

    private String currentTag;

    private String cTag;

    private final StringBuilder content;

    public SheetXmlParserHandler() {
        dispimgExcelImageMap = new HashMap<>();
        content = new StringBuilder();
    }


    // 遇到元素开始标签时触发
    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        content.setLength(0); // 清空文本拼接器
        // 遇到<user>标签，初始化当前User对象
        if ("row".equals(qName)) {
            currentDispIMGExcelImage = new DispimgExcelImage();
            currentTag = qName; // 记录当前标签名
            String r = attributes.getValue("r").trim();
            currentDispIMGExcelImage.setRow(Integer.parseInt(r) - 1);
        }
        if ("c".equals(qName) && currentTag != null) {
            cTag = qName;
            String c = attributes.getValue("r").trim().replaceAll("\\d", "");
            currentDispIMGExcelImage.setCol(ExcelUtil.colNameToIndex(c));
        }

    }

    // 遇到标签内文本时触发
    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        content.append(ch, start, length); // 拼接文本内容
    }

    // 遇到元素结束标签时触发
    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if ("v".equals(qName) && currentTag != null && cTag != null) {
            String value = content.toString().trim();
            if (value.startsWith("=DISPIMG(\"")) {
                currentDispIMGExcelImage.setDispimgId(value.replace("=DISPIMG(\"", "").replace("\",1)", ""));
                dispimgExcelImageMap.put(currentDispIMGExcelImage.getDispimgId(), currentDispIMGExcelImage);
            }
        }
        if ("row".equals(qName) && currentTag != null) {
            currentTag = null;
            cTag = null;
            currentDispIMGExcelImage = null;
        }
    }


}
