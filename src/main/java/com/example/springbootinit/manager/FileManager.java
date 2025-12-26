package com.example.springbootinit.manager;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.example.springbootinit.config.SystemConfig;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictFileUploadBiz;
import com.example.springbootinit.service.UserService;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Date;

@Slf4j
@Component
public class FileManager {

    @Resource
    private UserService userService;

    @Resource
    private SystemConfig systemConfig;

    public String uploadFile(MultipartFile multipartFile, DictFileUploadBiz fileUploadBizEnum) {
        String uploadPathPrefix = getUploadPathPrefix(fileUploadBizEnum);
        return uploadFile(multipartFile, uploadPathPrefix);
    }

    @SneakyThrows
    public String uploadFile(MultipartFile multipartFile, String uploadPathPrefix) {
        return uploadFile(multipartFile.getInputStream(), uploadPathPrefix, FileUtil.getSuffix(multipartFile.getOriginalFilename()));
    }

    @SneakyThrows
    public String uploadFile(byte[] fileBytes, String suffix, DictFileUploadBiz fileUploadBizEnum) {
        String uploadPathPrefix = getUploadPathPrefix(fileUploadBizEnum);
        try (InputStream inputStream = new ByteArrayInputStream(fileBytes)) {
            return uploadFile(inputStream, uploadPathPrefix, suffix);
        }
    }

    public String uploadFile(InputStream inputStream, String uploadPathPrefix, String fileSuffix) {
        if (StrUtil.isBlank(fileSuffix)) {
            fileSuffix = "";
        }
        String uuid = RandomUtil.randomString(16);
        String uploadFilename = String.format("%s_%s.%s", DateUtil.formatDate(new Date()), uuid, fileSuffix);
        String uploadPath = String.format("%s/%s", uploadPathPrefix, uploadFilename);
        try {
            // 上传文件
            File file = new File(systemConfig.getFileSaveRootDir(), uploadPath);
            FileUtil.mkdir(file.getParentFile());
            FileUtil.writeFromStream(inputStream, file);
            return uploadPath;
        } catch (Exception e) {
            log.error("file upload error, uploadPath = {}", uploadPath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        }
    }

    public String getUploadPathPrefix(DictFileUploadBiz fileUploadBizEnum) {
        User loginUser = userService.getLoginUser();
        // 文件目录：根据业务、用户来划分
        return String.format("/%s/%s", fileUploadBizEnum.getValue(), loginUser.getId());
    }

}
