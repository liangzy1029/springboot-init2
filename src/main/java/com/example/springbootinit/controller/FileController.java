package com.example.springbootinit.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.example.springbootinit.annotation.AuthCheck;
import com.example.springbootinit.common.BaseResponse;
import com.example.springbootinit.common.ResultUtils;
import com.example.springbootinit.constants.FileConstant;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.model.dto.file.UploadFileRequest;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictFileUploadBiz;
import com.example.springbootinit.model.enums.DictUserRole;
import com.example.springbootinit.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Arrays;

@Slf4j
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final UserService userService;

    /**
     * 文件上传
     *
     * @param multipartFile
     * @param uploadFileRequest
     * @return
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @AuthCheck(mustRole = DictUserRole.USER)
    public BaseResponse<String> uploadFile(@RequestPart("file") MultipartFile multipartFile,
                                           UploadFileRequest uploadFileRequest,
                                           HttpServletRequest request) {
        String biz = uploadFileRequest.getBiz();
        DictFileUploadBiz dictFileUploadBiz = DictFileUploadBiz.getEnumByValue(biz);
        if (dictFileUploadBiz == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 校验文件
        validFile(multipartFile, dictFileUploadBiz);
        User loginUser = userService.getLoginUser(request);
        // 文件目录：根据业务、用户来划分
        String filename = UUID.randomUUID().toString(true) + "." + FileUtil.getSuffix(multipartFile.getOriginalFilename());
        String filepath = String.format("/%s/%s/%s", dictFileUploadBiz.getValue(), loginUser.getId(), filename);
        File file = null;
        try {
            // 上传文件
            file = new File(FileConstant.SYSTEM_FILE_ROOT_DIR, filepath);
            FileUtil.mkdir(file.getParentFile());
            multipartFile.transferTo(file);
            // 返回可访问地址
            return ResultUtils.success(filepath);
        } catch (Exception e) {
            log.error("file upload error, filepath = {}", filepath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        }
    }

    /**
     * 校验文件
     *
     * @param multipartFile
     * @param fileUploadBizEnum 业务类型
     */
    private void validFile(MultipartFile multipartFile, DictFileUploadBiz fileUploadBizEnum) {
        // 文件大小
        long fileSize = multipartFile.getSize();
        // 文件后缀
        String fileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        final long TEN_M = 1024 * 1024L * 10L;
        if (DictFileUploadBiz.USER_AVATAR.equals(fileUploadBizEnum)) {
            if (fileSize > TEN_M) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件大小不能超过 10M");
            }
            if (!Arrays.asList("jpeg", "jpg", "svg", "png", "webp").contains(fileSuffix)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件类型错误");
            }
        }
    }

}
