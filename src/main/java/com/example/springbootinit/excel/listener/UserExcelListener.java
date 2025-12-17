package com.example.springbootinit.excel.listener;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.example.springbootinit.constants.FileConstant;
import com.example.springbootinit.constants.UserConstant;
import com.example.springbootinit.excel.core.ExcelImageUtil;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictFileUploadBiz;
import com.example.springbootinit.model.vo.UserVO;
import com.example.springbootinit.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.util.*;

@RequiredArgsConstructor
public class UserExcelListener extends BaseExcelListener<UserVO> {

    private final UserService userService;

    private final HttpServletRequest request;

    private final String excelFilePath;

    private final String excelImagePath;

    private final List<User> userList = new ArrayList<>();

    private final Map<String, Integer> existUserAccountMap = new LinkedHashMap<>();

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context, Map<String, Integer> columnMap) {
        // 保存excel图片到本地
        ExcelImageUtil.extractImagesToLocal(excelFilePath, context.readSheetHolder().getSheetNo(), excelImagePath);
    }

    @Override
    public void invoke(UserVO userVO, int sheetNo, int row, Map<String, Integer> columnMap, AnalysisContext analysisContext) {
        // 校验数据
        String userAccount = userVO.getUserAccount();
        String userRole = userVO.getUserRole();
        if (StrUtil.isBlank(userAccount)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("用户账号不能为空，请检查第 %d 行", row));
        }
        userAccount = userAccount.trim();
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("用户账号不能为空，请检查第 %d 行", row));
        }
        if (existUserAccountMap.containsKey(userAccount)) {
            Integer existRow = existUserAccountMap.get(userAccount);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("Excel表中用户账号不能重复，请检查第 %d 和 %d 行", existRow, row));
        }
        if (StrUtil.isBlank(userRole)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("用户角色不能为空，请检查第 %d 行", row));
        }
        // 缓存当前账号的行号
        existUserAccountMap.put(userAccount, row + 1);

        User loginUser = userService.getLoginUser(request);
        // 获取用户头像
        byte[] imageBytes = ExcelImageUtil.getSingleImagesFromLocal(row, columnMap.get("用户头像"), this.excelImagePath);
        // 保存用户头像
        if (imageBytes != null) {
            String filename = UUID.randomUUID().toString(true) + "." + ExcelImageUtil.getImageExtension(imageBytes);
            String filepath = String.format("/%s/%s/%s", DictFileUploadBiz.USER_AVATAR.getValue(), loginUser.getId(), filename);
            FileUtil.writeBytes(imageBytes, FileConstant.SYSTEM_FILE_ROOT_DIR + filepath);
            userVO.setUserAvatar(filepath);
        }
        User user = new User();
        BeanUtils.copyProperties(userVO, user);
        // 设置默认值
        user.setUserPassword(userService.getEncryptPassword(UserConstant.DEFAULT_PASSWORD));
        user.setUserName(StrUtil.isBlank(user.getUserName()) ? RandomUtil.randomString(10) : user.getUserName().trim());
        userList.add(user);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 保存用户数据
        userService.importAddUsers(userList, existUserAccountMap);
        // 删除excel临时工作目录
        FileUtil.del(excelFilePath);
        FileUtil.del(excelImagePath);
    }
}
