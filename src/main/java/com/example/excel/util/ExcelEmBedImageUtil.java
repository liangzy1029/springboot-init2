package com.example.excel.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.example.excel.function.ImageConsumer;
import com.example.excel.model.Cell;
import com.example.excel.model.EmbedExcelImage;
import com.example.excel.parse.DispimgImagePathXmlParserHandler;
import com.example.excel.parse.REmbedXmlParserHandler;
import com.example.excel.parse.SheetXmlParserHandler;
import lombok.SneakyThrows;
import org.xml.sax.SAXException;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class ExcelEmBedImageUtil {

    /**
     * 提取 Excel 嵌入的图片
     */
    @SneakyThrows
    public static void extractImage(String excelPath, int sheetNo, String imageHandleDir, ImageConsumer consumer) {
        if (!(StrUtil.isAllNotBlank(excelPath, imageHandleDir))) {
            return;
        }
        String uuid = UUID.randomUUID().toString();
        Path handleDirPath = Paths.get(imageHandleDir, uuid);
        try {
            FileUtil.mkdir(handleDirPath);
            List<EmbedExcelImage> embedExcelImageList = parseEmbedImage(excelPath, sheetNo, handleDirPath);
            for (EmbedExcelImage embedExcelImage : embedExcelImageList) {
                String imagePath = embedExcelImage.getImagePath();
                List<Cell> cellList = embedExcelImage.getCellList();
                if (cellList == null || cellList.isEmpty()) {
                    continue;
                }
                byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
                String suffix = FileUtil.getSuffix(imagePath);
                for (Cell cell : cellList) {
                    int row = cell.getRow();
                    int col = cell.getCol();
                    consumer.accept(row, col, imageBytes, suffix);
                }
            }
        } finally {
            FileUtil.del(handleDirPath);
        }
    }

    private static List<EmbedExcelImage> parseEmbedImage(String excelPath, int sheetNo, Path handleDirPath) throws SAXException, IOException {
        Path unzipDir = excelFileToZipFile(excelPath, handleDirPath);
        // 创建 SAX 解析器
        SAXParser saxParser = createSAXParser();

        // "/xl"
        Path xlDir = unzipDir.resolve("xl");
        // "/xl/worksheets/sheet1.xml"
        Path sheetXmlPath = xlDir.resolve("worksheets").resolve("sheet" + (sheetNo + 1) + ".xml");
        // "/xl/cellimages.xml"
        Path rEmbedXmlPath = xlDir.resolve("cellimages.xml");
        // "/xl/cellimages.xml.rels"
        Path dispimgRelsPath = xlDir.resolve("_rels").resolve("cellimages.xml.rels");

        // 6. 依次解析XML文件
        Map<String, EmbedExcelImage> embedExcelImageMap = new HashMap<>();
        if (Files.exists(sheetXmlPath)) {
            SheetXmlParserHandler sheetHandler = new SheetXmlParserHandler();
            saxParser.parse(sheetXmlPath.toFile(), sheetHandler);
            embedExcelImageMap = Optional.ofNullable(sheetHandler.getDispimgExcelImageMap()).orElse(Collections.emptyMap());
        }

        if (Files.exists(rEmbedXmlPath) && !embedExcelImageMap.isEmpty()) {
            REmbedXmlParserHandler rEmbedHandler = new REmbedXmlParserHandler(embedExcelImageMap);
            saxParser.parse(rEmbedXmlPath.toFile(), rEmbedHandler);
            embedExcelImageMap = Optional.ofNullable(rEmbedHandler.getEmbedExcelImageMap()).orElse(Collections.emptyMap());
        }

        List<EmbedExcelImage> embedExcelImageList = new ArrayList<>();
        if (Files.exists(dispimgRelsPath) && !embedExcelImageMap.isEmpty()) {
            DispimgImagePathXmlParserHandler pathHandler = new DispimgImagePathXmlParserHandler(embedExcelImageMap, xlDir.toString());
            saxParser.parse(dispimgRelsPath.toFile(), pathHandler);
            embedExcelImageList = Optional.ofNullable(pathHandler.getEmbedExcelImageList()).orElse(Collections.emptyList());
        }
        return embedExcelImageList;
    }

    /**
     * 将 Excel 文件变成压缩包，并解压
     *
     * @return 解压路径
     */
    private static Path excelFileToZipFile(String excelPath, Path handleDirPath) {
        String zipFileName = UUID.randomUUID().toString();
        Path zipFilePath = handleDirPath.resolve(zipFileName + ".zip");
        Path unzipDir = handleDirPath.resolve(zipFileName);
        // 复制 Excel 文件并把后缀改为.zip
        FileUtil.copy(excelPath, zipFilePath.toAbsolutePath().toString(), true);
        // 解压ZIP文件
        ZipUtil.unzip(zipFilePath.toFile(), unzipDir.toFile());
        return unzipDir;
    }

    /**
     * 创建SAX解析器
     */
    @SneakyThrows
    private static SAXParser createSAXParser() {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setValidating(false);
        // 禁用外部实体引用（防止XXE漏洞）
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        return factory.newSAXParser();
    }

}
