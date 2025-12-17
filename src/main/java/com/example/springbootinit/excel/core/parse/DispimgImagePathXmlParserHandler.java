package com.example.springbootinit.excel.core.parse;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class DispimgImagePathXmlParserHandler extends DefaultHandler {


    private final Map<String, DispimgExcelImage> dispimgExcelImageMap;

    private final String parseRootPath;

    private String currentREmbed;

    private String currentImagePath;


    public DispimgImagePathXmlParserHandler(Map<String, DispimgExcelImage> dispimgExcelImageMap, String parseRootPath) {
        this.dispimgExcelImageMap = new HashMap<>(dispimgExcelImageMap.size());
        this.parseRootPath = parseRootPath;
        dispimgExcelImageMap.forEach((k, v) -> {
            String newkey = v.getREmbed();
            this.dispimgExcelImageMap.put(newkey, v);
        });

    }

    public Map<String, DispimgExcelImage> getDispimgExcelImageMap() {
        Map<String, DispimgExcelImage> map = new HashMap<>(this.dispimgExcelImageMap.size());
        this.dispimgExcelImageMap.forEach((k, v) -> {
            String newkey = v.getDispimgId();
            map.put(newkey, v);
        });
        return dispimgExcelImageMap;
    }

    // 遇到元素开始标签时触发
    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        if ("Relationship".equals(qName)) {
            currentREmbed = attributes.getValue("Id");
            currentImagePath = attributes.getValue("Target");
        }
    }

    // 遇到元素结束标签时触发
    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if ("Relationship".equals(qName)) {
            if (currentImagePath != null && currentREmbed != null) {
                DispimgExcelImage dispimgExcelImage = dispimgExcelImageMap.get(currentREmbed);
                if (dispimgExcelImage != null) {
                    dispimgExcelImage.setImagePath(Paths.get(this.parseRootPath, currentImagePath).toString());
                }
            }
        }
    }


}
