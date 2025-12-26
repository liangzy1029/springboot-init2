package com.example.excel.parse;

import com.example.excel.model.EmbedExcelImage;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DispimgImagePathXmlParserHandler extends DefaultHandler {


    private final Map<String, EmbedExcelImage> dispimgExcelImageMap;

    private final String parseRootPath;

    private String currentREmbed;

    private String currentImagePath;


    public DispimgImagePathXmlParserHandler(Map<String, EmbedExcelImage> dispimgExcelImageMap, String parseRootPath) {
        this.dispimgExcelImageMap = new HashMap<>(dispimgExcelImageMap.size());
        this.parseRootPath = parseRootPath;
        dispimgExcelImageMap.forEach((k, v) -> {
            String newkey = v.getREmbed();
            this.dispimgExcelImageMap.put(newkey, v);
        });

    }

    public List<EmbedExcelImage> getEmbedExcelImageList() {
        return new ArrayList<>(dispimgExcelImageMap.values());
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
                EmbedExcelImage emBedExcelImage = dispimgExcelImageMap.get(currentREmbed);
                if (emBedExcelImage != null) {
                    emBedExcelImage.setImagePath(Paths.get(this.parseRootPath, currentImagePath).toString());
                }
            }
        }
    }


}
