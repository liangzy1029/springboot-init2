package com.example.springbootinit.excel.core;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ZipUtil;
import com.example.springbootinit.excel.core.parse.DispimgExcelImage;
import com.example.springbootinit.excel.core.parse.DispimgImagePathXmlParserHandler;
import com.example.springbootinit.excel.core.parse.REmbedXmlParserHandler;
import com.example.springbootinit.excel.core.parse.SheetXmlParserHandler;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Stream;

/**
 * Excel图片提取工具类
 */
public class ExcelImageUtil {

    // 日志组件
    private static final Logger log = LoggerFactory.getLogger(ExcelImageUtil.class);

    // 常量定义（消除魔法值）
    private static final String XL_DIR_NAME = "xl";
    private static final String WORKSHEETS_DIR_NAME = "worksheets";
    private static final String CELL_IMAGES_XML = "cellimages.xml";
    private static final String CELL_IMAGES_XML_RELS = "cellimages.xml.rels";
    private static final String ZIP_SUFFIX = ".zip";
    private static final String DEFAULT_IMAGE_EXT = "png";
    private static final String TEMP_DISPIMG_DIR_NAME = "temp-dispimg";
    private static final String TEMP_FILE_SUFFIX = ".tmp";
    private static final String SHEET_XML_PREFIX = "sheet";
    private static final String SHEET_XML_SUFFIX = ".xml";

    // 函数式接口（添加异常声明，便于处理IO异常）
    @FunctionalInterface
    private interface ImageConsumer {
        void accept(byte[] imageBytes, int row, int col) throws IOException;
    }

    // ========================= 核心公共方法 =========================

    /**
     * 提取Excel指定sheet的所有图片，按单元格坐标分组
     *
     * @param excelPath   Excel文件路径（不能为空/不存在）
     * @param sheetNum    sheet索引（从0开始，需小于sheet总数）
     * @param tempDirPath 临时目录路径（用于解压Excel临时文件）
     * @return 键：行-列（如"10-5"），值：单元格下的所有图片字节数组列表
     */
    public static Map<String, List<byte[]>> extractImagesToMemory(String excelPath, int sheetNum, String tempDirPath) {
        Path rootTempDir = Paths.get(tempDirPath).toAbsolutePath();
        try {
            // 1. 参数校验
            validateExcelFile(excelPath);
            createDirectoryIfNotExists(rootTempDir);

            // 2. 初始化结果容器
            Map<String, List<byte[]>> resultMap = new HashMap<>();

            // 3. 定义图片消费逻辑（统一处理单元格图片）
            ImageConsumer consumer = (imageBytes, row, col) -> {
                String cellKey = buildCellKey(row, col);
                resultMap.computeIfAbsent(cellKey, k -> new ArrayList<>()).add(imageBytes);
            };

            // 4. 统一处理图片提取
            processExcelImages(excelPath, sheetNum, rootTempDir, consumer);

            return resultMap;
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            deleteTempDir(rootTempDir.toString());
        }
    }

    /**
     * 提取Excel图片并写入本地目录
     * 目录结构：localDirPath/行-列/行-列_随机UUID.扩展名
     *
     * @param excelPath    Excel文件路径
     * @param sheetNum     sheet索引（从0开始）
     * @param localDirPath 图片输出根目录
     */
    public static void extractImagesToLocal(String excelPath, int sheetNum, String localDirPath) {
        try {
            // 1. 参数校验
            validateExcelFile(excelPath);
            Path outputRootDir = Paths.get(localDirPath).toAbsolutePath();
            createDirectoryIfNotExists(outputRootDir);

            // 2. 定义图片写入逻辑
            ImageConsumer consumer = (imageBytes, row, col) -> {
                String cellKey = buildCellKey(row, col);
                // 创建单元格专属目录
                Path cellDir = outputRootDir.resolve(cellKey);
                createDirectoryIfNotExists(cellDir);

                // 生成唯一文件名（避免覆盖）
                String ext = getImageExtension(imageBytes);
                String fileName = String.format("%s_%s.%s", cellKey, UUID.randomUUID(), ext);
                Path imageFile = cellDir.resolve(fileName);

                // 写入文件（原子操作，避免文件损坏）
                writeBytesToFile(imageBytes, imageFile);
                log.info("图片写入成功: {}", imageFile);
            };

            // 3. 统一处理图片提取
            processExcelImages(excelPath, sheetNum, outputRootDir, consumer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static byte[] getSingleImagesFromLocal(int row, int col, String localDirPath) {
        List<byte[]> imagesList = getImagesFromLocal(row, col, localDirPath);
        if (!imagesList.isEmpty()) {
            return imagesList.get(0);
        }

        return null;
    }

    /**
     * 从本地目录读取指定单元格的图片字节数组
     *
     * @param row          行号
     * @param col          列号
     * @param localDirPath 图片存储根目录
     * @return 该单元格下的所有图片字节数组列表
     */
    public static List<byte[]> getImagesFromLocal(int row, int col, String localDirPath) {
        try {
            List<byte[]> imageList = new ArrayList<>();
            String cellKey = buildCellKey(row, col);
            Path cellDir = Paths.get(localDirPath).resolve(cellKey).toAbsolutePath();

            if (!Files.exists(cellDir)) {
                log.warn("单元格目录不存在，无图片可读取: {}", cellDir);
                return imageList;
            }
            if (!Files.isDirectory(cellDir)) {
                log.error("路径不是目录，无法读取图片: {}", cellDir);
                return imageList;
            }

            // 流式读取文件（自动关闭流）
            try (Stream<Path> fileStream = Files.list(cellDir)) {
                fileStream.filter(Files::isRegularFile)
                        .forEach(path -> {
                            try {
                                byte[] bytes = Files.readAllBytes(path);
                                imageList.add(bytes);
                                log.debug("读取图片成功: {}", path);
                            } catch (IOException e) {
                                log.error("读取图片文件失败: {}", path, e);
                            }
                        });
            }

            return imageList;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ========================= 公共工具方法 =========================

    /**
     * 构建单元格唯一标识键（行-列）
     *
     * @param row 行号
     * @param col 列号
     * @return 单元格键（如"10-5"）
     */
    public static String buildCellKey(int row, int col) {
        return String.format("%d-%d", row, col);
    }

    /**
     * 安全删除临时目录（递归删除，忽略空路径）
     *
     * @param tempDirPath 临时目录路径
     */
    public static void deleteTempDir(String tempDirPath) {
        if (tempDirPath == null || tempDirPath.isBlank()) {
            log.warn("临时目录路径为空，跳过删除操作");
            return;
        }

        Path tempDir = Paths.get(tempDirPath).toAbsolutePath();
        if (Files.exists(tempDir)) {
            FileUtil.del(tempDir);
            log.debug("临时目录删除成功: {}", tempDir);
        }
    }

    /**
     * 根据图片字节数组识别扩展名
     * 支持：JPG/PNG/GIF/SVG/WebP，无法识别返回默认值（png）
     *
     * @param imageBytes 图片字节数组
     * @return 图片扩展名（小写）
     */
    public static String getImageExtension(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            log.warn("图片字节数组为空，使用默认扩展名: {}", DEFAULT_IMAGE_EXT);
            return DEFAULT_IMAGE_EXT;
        }

        // 图片格式魔数校验（按常见度排序）
        if (isPng(imageBytes)) return "png";
        if (isJpg(imageBytes)) return "jpg";
        if (isGif(imageBytes)) return "gif";
        if (isWebp(imageBytes)) return "webp";
        if (isSvg(imageBytes)) return "svg";

        log.warn("无法识别图片格式（魔数不匹配），使用默认扩展名: {}", DEFAULT_IMAGE_EXT);
        return DEFAULT_IMAGE_EXT;
    }

    // ========================= 私有核心方法 =========================

    /**
     * 统一处理Excel图片提取
     *
     * @param excelPath Excel文件路径
     * @param sheetNum  sheet索引
     * @param rootDir   根目录（临时/输出）
     * @param consumer  图片消费逻辑
     * @throws IOException                  文件操作异常
     * @throws ParserConfigurationException XML解析器配置异常
     * @throws SAXException                 XML解析异常
     */
    private static void processExcelImages(String excelPath, int sheetNum, Path rootDir, ImageConsumer consumer)
            throws IOException, ParserConfigurationException, SAXException {
        // 1. 提取DISPIMG类型图片（嵌入式单元格图片）
        Path dispimgTempDir = rootDir.resolve(TEMP_DISPIMG_DIR_NAME);
        try {
            extractDispimgImages(excelPath, sheetNum, dispimgTempDir, consumer);
        } finally {
            // 确保临时目录删除（无论是否异常）
            deleteTempDir(dispimgTempDir.toString());
        }

        // 2. 提取浮动图片（XSSF/HSSF）
        try (
                InputStream excelIs = new FileInputStream(excelPath);
                Workbook workbook = WorkbookFactory.create(excelIs)
        ) {
            // 增强sheet索引校验
            validateSheetNum(workbook, sheetNum);
            Sheet sheet = workbook.getSheetAt(sheetNum);

            // 区分Excel版本提取图片
            if (workbook instanceof org.apache.poi.xssf.usermodel.XSSFWorkbook) {
                extractXSSFSheetImages((XSSFSheet) sheet, consumer);
            } else if (workbook instanceof org.apache.poi.hssf.usermodel.HSSFWorkbook) {
                extractHSSFSheetImages((HSSFSheet) sheet, consumer);
            } else {
                log.warn("不支持的Excel工作簿类型: {}", workbook.getClass().getSimpleName());
            }
        }
    }

    /**
     * 提取DISPIMG类型图片（Excel内部特殊存储的图片）
     * 优化点：临时文件UUID命名、自动清理、资源闭环、异常捕获、空值校验
     */
    private static void extractDispimgImages(String excelPath, int sheetNum, Path tempDirPath, ImageConsumer consumer)
            throws IOException, SAXException, ParserConfigurationException {
        Map<String, DispimgExcelImage> dispimgExcelImageMap = new HashMap<>();
        // 1. 创建唯一临时目录（避免并发冲突）
        String tempFileUuid = UUID.randomUUID().toString();
        Path dispimgDir = tempDirPath.resolve(tempFileUuid);
        createDirectoryIfNotExists(dispimgDir);

        Path zipFilePath = dispimgDir.resolve(tempFileUuid + ZIP_SUFFIX);
        Path unzipDir = dispimgDir.resolve(tempFileUuid);

        // 2. 复制Excel为临时ZIP文件（资源闭环）
        try (
                InputStream is = new FileInputStream(excelPath);
                OutputStream os = Files.newOutputStream(zipFilePath)
        ) {
            IoUtil.copy(is, os);
        }

        // 3. 解压ZIP文件
        ZipUtil.unzip(zipFilePath.toFile(), unzipDir.toFile());

        // 4. SAX解析器初始化（配置复用）
        SAXParser saxParser = createSAXParser();

        // 5. 构建解析路径（规范化）
        Path xlDir = unzipDir.resolve(XL_DIR_NAME);
        Path sheetXmlPath = xlDir.resolve(WORKSHEETS_DIR_NAME)
                .resolve(SHEET_XML_PREFIX + (sheetNum + 1) + SHEET_XML_SUFFIX);
        Path rEmbedXmlPath = xlDir.resolve(CELL_IMAGES_XML);
        Path dispimgRelsPath = xlDir.resolve("_rels").resolve(CELL_IMAGES_XML_RELS);

        // 6. 依次解析XML文件（空值校验增强）
        if (Files.exists(sheetXmlPath)) {
            SheetXmlParserHandler sheetHandler = new SheetXmlParserHandler();
            saxParser.parse(sheetXmlPath.toFile(), sheetHandler);
            dispimgExcelImageMap = Optional.ofNullable(sheetHandler.getDispimgExcelImageMap())
                    .orElse(Collections.emptyMap());
            log.debug("解析Sheet XML完成，提取到{}个DISPIMG图片元数据", dispimgExcelImageMap.size());
        } else {
            log.warn("Sheet XML文件不存在: {}", sheetXmlPath);
        }

        if (Files.exists(rEmbedXmlPath) && !dispimgExcelImageMap.isEmpty()) {
            REmbedXmlParserHandler rEmbedHandler = new REmbedXmlParserHandler(dispimgExcelImageMap);
            saxParser.parse(rEmbedXmlPath.toFile(), rEmbedHandler);
            dispimgExcelImageMap = Optional.ofNullable(rEmbedHandler.getDispimgExcelImageMap())
                    .orElse(Collections.emptyMap());
        }

        if (Files.exists(dispimgRelsPath) && !dispimgExcelImageMap.isEmpty()) {
            DispimgImagePathXmlParserHandler pathHandler = new DispimgImagePathXmlParserHandler(dispimgExcelImageMap, xlDir.toString());
            saxParser.parse(dispimgRelsPath.toFile(), pathHandler);
            dispimgExcelImageMap = Optional.ofNullable(pathHandler.getDispimgExcelImageMap())
                    .orElse(Collections.emptyMap());
        }

        // 7. 读取图片字节并消费（异常捕获增强）
        for (Map.Entry<String, DispimgExcelImage> entry : dispimgExcelImageMap.entrySet()) {
            DispimgExcelImage imageMeta = entry.getValue();
            try {
                int row = imageMeta.getRow();
                int col = imageMeta.getCol();
                String imagePath = imageMeta.getImagePath();

                if (imagePath == null || imagePath.isBlank()) {
                    log.warn("DISPIMG图片路径为空，跳过: row={}, col={}", row, col);
                    continue;
                }

                byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
                consumer.accept(imageBytes, row, col);
                log.debug("处理DISPIMG图片成功: row={}, col={}, 大小={}字节", row, col, imageBytes.length);
            } catch (IOException e) {
                log.error("读取DISPIMG图片失败: {}", entry.getKey(), e);
            }
        }
    }

    // ========================= 私有工具方法 =========================

    /**
     * 创建SAX解析器（配置复用，线程安全）
     */
    private static SAXParser createSAXParser() throws ParserConfigurationException, SAXException {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setValidating(false);
        // 禁用外部实体引用（防止XXE漏洞）
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        return factory.newSAXParser();
    }

    /**
     * 初始化目录（不存在则创建，存在则校验是否为目录）
     */
    private static void createDirectoryIfNotExists(Path dirPath) {
        try {
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
                log.debug("目录创建成功: {}", dirPath);
            } else if (!Files.isDirectory(dirPath)) {
                throw new IOException("路径不是有效目录: " + dirPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("目录操作失败: " + dirPath, e);
        }
    }

    /**
     * 提取XSSF（.xlsx）Sheet中的浮动图片
     */
    private static void extractXSSFSheetImages(XSSFSheet sheet, ImageConsumer consumer) throws IOException {
        XSSFDrawing drawing = sheet.getDrawingPatriarch();
        if (drawing == null) {
            log.debug("XSSFSheet[{}]无绘图对象，跳过浮动图片提取", sheet.getSheetName());
            return;
        }

        drawing.getShapes().stream()
                .filter(shape -> shape instanceof XSSFPicture)
                .map(shape -> (XSSFPicture) shape)
                .forEach(picture -> {
                    try {
                        XSSFClientAnchor anchor = picture.getClientAnchor();
                        byte[] imageBytes = picture.getPictureData().getData();
                        consumer.accept(imageBytes, anchor.getRow1(), anchor.getCol1());
                        log.debug("提取XSSF浮动图片成功: row={}, col={}, 大小={}字节",
                                anchor.getRow1(), anchor.getCol1(), imageBytes.length);
                    } catch (IOException e) {
                        log.error("处理XSSF浮动图片失败", e);
                    }
                });
    }

    /**
     * 提取HSSF（.xls）Sheet中的浮动图片
     */
    private static void extractHSSFSheetImages(HSSFSheet sheet, ImageConsumer consumer) throws IOException {
        HSSFPatriarch drawing = sheet.getDrawingPatriarch();
        if (drawing == null) {
            log.debug("HSSFSheet[{}]无绘图对象，跳过浮动图片提取", sheet.getSheetName());
            return;
        }

        drawing.getChildren().stream()
                .filter(shape -> shape instanceof HSSFPicture)
                .map(shape -> (HSSFPicture) shape)
                .forEach(picture -> {
                    try {
                        HSSFClientAnchor anchor = picture.getClientAnchor();
                        byte[] imageBytes = picture.getPictureData().getData();
                        consumer.accept(imageBytes, anchor.getRow1(), anchor.getCol1());
                        log.debug("提取HSSF浮动图片成功: row={}, col={}, 大小={}字节",
                                anchor.getRow1(), anchor.getCol1(), imageBytes.length);
                    } catch (IOException e) {
                        log.error("处理HSSF浮动图片失败", e);
                    }
                });
    }

    /**
     * 字节数组写入文件（原子操作，先写临时文件再重命名，避免文件损坏）
     */
    private static void writeBytesToFile(byte[] bytes, Path targetPath) throws IOException {
        // 写入临时文件
        Path tempFile = targetPath.resolveSibling(targetPath.getFileName() + TEMP_FILE_SUFFIX);
        try (FileOutputStream fos = new FileOutputStream(tempFile.toFile());
             FileChannel channel = fos.getChannel()) {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            channel.write(buffer);
            channel.force(true); // 强制刷盘，确保数据写入磁盘
        }

        // 原子重命名（替换已存在的文件）
        Files.move(tempFile, targetPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * 校验Excel文件合法性
     */
    private static void validateExcelFile(String excelPath) throws FileNotFoundException {
        if (excelPath == null || excelPath.isBlank()) {
            throw new IllegalArgumentException("Excel文件路径不能为空");
        }
        File excelFile = new File(excelPath);
        if (!excelFile.exists()) {
            throw new FileNotFoundException("Excel文件不存在: " + excelPath);
        }
        if (!excelFile.isFile()) {
            throw new FileNotFoundException("路径不是有效文件: " + excelPath);
        }
    }

    /**
     * 校验Sheet索引合法性
     */
    private static void validateSheetNum(Workbook workbook, int sheetNum) {
        int sheetCount = workbook.getNumberOfSheets();
        if (sheetNum < 0 || sheetNum >= sheetCount) {
            throw new IllegalArgumentException(
                    String.format("Sheet索引越界（有效范围: 0-%d），当前索引: %d", sheetCount - 1, sheetNum)
            );
        }
    }

    // ========================= 图片格式校验工具方法 =========================

    /**
     * 校验是否为PNG格式（魔数：89 50 4E 47）
     */
    private static boolean isPng(byte[] bytes) {
        return bytes.length >= 4
                && bytes[0] == (byte) 0x89
                && bytes[1] == (byte) 0x50
                && bytes[2] == (byte) 0x4E
                && bytes[3] == (byte) 0x47;
    }

    /**
     * 校验是否为JPG格式（魔数：FF D8）
     */
    private static boolean isJpg(byte[] bytes) {
        return bytes.length >= 2
                && bytes[0] == (byte) 0xFF
                && bytes[1] == (byte) 0xD8;
    }

    /**
     * 校验是否为GIF格式（魔数：47 49）
     */
    private static boolean isGif(byte[] bytes) {
        return bytes.length >= 2
                && bytes[0] == (byte) 0x47
                && bytes[1] == (byte) 0x49;
    }

    /**
     * 校验是否为WebP格式（魔数：RIFF + WEBP）
     */
    private static boolean isWebp(byte[] bytes) {
        return bytes.length >= 12
                && bytes[0] == (byte) 0x52 && bytes[1] == (byte) 0x49 && bytes[2] == (byte) 0x46 && bytes[3] == (byte) 0x46
                && bytes[8] == (byte) 0x57 && bytes[9] == (byte) 0x45 && bytes[10] == (byte) 0x42 && bytes[11] == (byte) 0x50;
    }

    /**
     * 校验是否为SVG格式（魔数：<svg）
     */
    private static boolean isSvg(byte[] bytes) {
        return bytes.length >= 4
                && bytes[0] == (byte) 0x3C
                && bytes[1] == (byte) 0x73
                && bytes[2] == (byte) 0x76
                && bytes[3] == (byte) 0x67;
    }
}