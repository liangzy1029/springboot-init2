package com.example.springbootinit.constants;

public interface FileConstant {

    /**
     * 系统文件保存根目录
     */
    String SYSTEM_FILE_ROOT_DIR = System.getProperty("user.dir") + "/files";

    // region 处理 excel 临时工作目录

    String EXCEL_FILE_TEMP_SAVE_DIR = System.getProperty("user.dir") + "/.temp/excel";

    String EXCEL_IMAGE_TEMP_SAVE_DIR = System.getProperty("user.dir") + "/.temp/excel/images";

    // endregion

}
