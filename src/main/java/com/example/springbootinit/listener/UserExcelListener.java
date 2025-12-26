package com.example.springbootinit.listener;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.example.excel.listener.ImageExcelListener;
import com.example.excel.model.ImageData;
import com.example.springbootinit.constant.UserConstant;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.manager.FileManager;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictFileUploadBiz;
import com.example.springbootinit.model.vo.UserVO;
import com.example.springbootinit.service.UserService;
import com.example.springbootinit.utils.SpringContextUtils;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserExcelListener extends ImageExcelListener<UserVO> {

    private final UserService userService = SpringContextUtils.getBean(UserService.class);

    private final FileManager fileManager = SpringContextUtils.getBean(FileManager.class);

    private final List<User> userList = new ArrayList<>();

    private final Map<String, Integer> existUserAccountMap = new LinkedHashMap<>();

    public UserExcelListener(String excelFilePath) {
        super(excelFilePath);
    }

    @Override
    public void invokeWithImage(UserVO userVO, int row, ImageExcelListener<?>.ImageHelper imageHelper, AnalysisContext analysisContext) {
        String userName = userVO.getUserName();
        userVO.setCreateTime(null);
        userVO.setUserAccount(StrUtil.isBlank(userVO.getUserAccount()) ? null : userVO.getUserAccount().trim());
        userVO.setUserName(StrUtil.isBlank(userName) ? RandomUtil.randomString(10) : userName.trim());
        // 校验数据
        validUser(userVO, row);
        // 获取用户头像
        ImageData imageData = imageHelper.getImageData("用户头像");
        // 保存用户头像
        if (imageData != null) {
            userVO.setUserAvatar(fileManager.uploadFile(imageData.getData(), imageData.getSuffix(), DictFileUploadBiz.USER_AVATAR));
        }
        User user = new User();
        BeanUtils.copyProperties(userVO, user);
        // 设置默认值
        user.setUserPassword(userService.getEncryptPassword(UserConstant.DEFAULT_PASSWORD));
        userList.add(user);
    }


    @Override
    public void doAfterAllAnalysedWithImage(AnalysisContext analysisContext) {
        // 保存用户数据
        userService.importUsers(userList, existUserAccountMap);
    }

    private void validUser(UserVO userVO, int row) {
        String userAccount = userVO.getUserAccount();
        String userRole = userVO.getUserRole();
        if (StrUtil.isBlank(userAccount)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("用户账号不能为空，请检查第 %d 行", row));
        }
        userAccount = userAccount.trim();
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("账号长度不少于 4 位，请检查第 %d 行", row));
        }
        if (StrUtil.isBlank(userRole)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("用户角色不能为空，请检查第 %d 行", row));
        }
        if (existUserAccountMap.containsKey(userAccount)) {
            Integer existRow = existUserAccountMap.get(userAccount);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("用户账号不能重复，请检查第 %d 和 %d 行", existRow, row));
        }
        // 缓存当前账号的行号
        existUserAccountMap.put(userAccount, row + 1);
    }
}
