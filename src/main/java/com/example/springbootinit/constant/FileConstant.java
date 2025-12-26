package com.example.springbootinit.constant;

public interface FileConstant {

    // region excel 临时工作目录

    /**
     * excel 文件保存位置
     */
    String EXCEL_FILE_TEMP_SAVE_DIR = System.getProperty("user.dir") + "/.temp/excel";

    /**
     * excel 图片保存位置
     */
    String EXCEL_IMAGE_TEMP_SAVE_DIR = System.getProperty("user.dir") + "/.temp/excel/images";

    // endregion

}
