package com.example.springbootinit.excel.core.parse;

import lombok.Getter;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.Map;

public class REmbedXmlParserHandler extends DefaultHandler {

    @Getter
    private final Map<String, DispimgExcelImage> dispimgExcelImageMap;

    private String xdrPic;
    private String xdrNvPicPr;
    private String xdrBlipFill;

    private String currentDispimgId;
    private String currentREmbed;


    public REmbedXmlParserHandler(Map<String, DispimgExcelImage> dispimgExcelImageMap) {
        this.dispimgExcelImageMap = dispimgExcelImageMap;
    }


    // 遇到元素开始标签时触发
    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        if ("xdr:pic".equals(qName)) {
            xdrPic = qName;
        }
        if ("xdr:nvPicPr".equals(qName) && xdrPic != null) {
            xdrNvPicPr = qName;
        }
        if ("xdr:cNvPr".equals(qName) && xdrPic != null && xdrNvPicPr != null) {
            currentDispimgId = attributes.getValue("name").trim();
        }
        if ("xdr:blipFill".equals(qName) && xdrPic != null) {
            xdrBlipFill = qName;
        }
        if ("a:blip".equals(qName) && xdrPic != null && xdrBlipFill != null) {
            currentREmbed = attributes.getValue("r:embed").trim();
        }
    }

    // 遇到元素结束标签时触发
    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if ("xdr:pic".equals(qName)) {
            if (currentDispimgId != null && currentREmbed != null && dispimgExcelImageMap.containsKey(currentDispimgId)) {
                DispimgExcelImage dispimgExcelImage = dispimgExcelImageMap.get(currentDispimgId);
                if (dispimgExcelImage != null) {
                    dispimgExcelImage.setDispimgId(currentDispimgId);
                    dispimgExcelImage.setREmbed(currentREmbed);
                }
            }
            xdrPic = null;
            xdrNvPicPr = null;
            xdrBlipFill = null;
            currentDispimgId = null;
            currentREmbed = null;
        }
    }


}
