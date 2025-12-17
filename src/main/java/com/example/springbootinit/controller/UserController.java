package com.example.springbootinit.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springbootinit.annotation.AuthCheck;
import com.example.springbootinit.common.BaseResponse;
import com.example.springbootinit.common.DeleteRequest;
import com.example.springbootinit.common.PageResponse;
import com.example.springbootinit.common.ResultUtils;
import com.example.springbootinit.constants.CommonConstant;
import com.example.springbootinit.constants.FileConstant;
import com.example.springbootinit.excel.listener.UserExcelListener;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.exception.ThrowUtils;
import com.example.springbootinit.manager.ExcelManager;
import com.example.springbootinit.model.dto.user.*;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictUserRole;
import com.example.springbootinit.model.vo.LoginUserVO;
import com.example.springbootinit.model.vo.UserVO;
import com.example.springbootinit.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

/**
 * 用户接口
 */
@Slf4j
@RestController
@RequestMapping("/user")
@AuthCheck(mustRole = DictUserRole.ADMIN)
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private ExcelManager excelManager;

    // region auth 权限接口

    /**
     * 用户注册
     *
     * @param userRegisterRequest 用户注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    @AuthCheck(mustLogin = false)
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.throwIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        long result = userService.userRegister(userAccount, userPassword, checkPassword);
        return ResultUtils.success(result);
    }

    /**
     * 用户登录
     *
     * @param userLoginRequest 用户登录请求
     * @param request          请求对象
     * @return 脱敏后的用户登录信息
     */
    @PostMapping("/login")
    @AuthCheck(mustLogin = false)
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 用户注销
     */
    @PostMapping("/logout")
    @AuthCheck(mustRole = DictUserRole.USER)
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        boolean result = userService.userLogout(request);
        return ResultUtils.success(result);
    }

    /**
     * 登录用户信息
     */
    @GetMapping("/get/login")
    @AuthCheck(mustRole = DictUserRole.USER)
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVO(loginUser));
    }

    // endregion

    // region data 增删改查

    /**
     * 创建用户
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        ThrowUtils.throwIf(userAddRequest == null, ErrorCode.PARAMS_ERROR);
        User user = new User();
        BeanUtils.copyProperties(userAddRequest, user);
        long id = userService.addUser(user);
        return ResultUtils.success(id);
    }

    /**
     * 删除用户
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        User oldUser = userService.getById(id);
        ThrowUtils.throwIf(oldUser == null, ErrorCode.NOT_FOUND_ERROR);
        boolean b = userService.removeById(deleteRequest.getId());
        return ResultUtils.success(b);
    }

    /**
     * 更新用户
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null || userUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        // 1. 校验参数
        userService.validUser(user, false);
        // 2. 空白字符，则不更新
        user.setUserName(StrUtil.isBlank(user.getUserName()) ? null : user.getUserName());
        user.setUserAvatar(StrUtil.isBlank(user.getUserAvatar()) ? null : user.getUserAvatar());
        // 3. 判断是否存在
        User oldUser = userService.getById(user.getId());
        ThrowUtils.throwIf(oldUser == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 根据 id 获取用户
     */
    @GetMapping("/get/vo")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<UserVO> getUserVO(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        User user = userService.getById(id);
        ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(userService.getUserVO(user));
    }

    /**
     * 分页获取用户
     */
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<PageResponse<UserVO>> pageUserVO(@RequestBody UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(userQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Long current = userQueryRequest.getCurrent();
        Long size = userQueryRequest.getSize();
        ThrowUtils.throwIf(current == null || current <= 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(size == null || size <= 0, ErrorCode.PARAMS_ERROR);
        // 限制爬虫
        ThrowUtils.throwIf(size > CommonConstant.USER_PAGE_SIZE_LIMIT, ErrorCode.PARAMS_ERROR);
        Page<User> userPage = userService.page(new Page<>(current, size), userService.buildQueryWrapper(userQueryRequest));
        List<UserVO> userVOList = userService.getUserVOList(userPage.getRecords());
        PageResponse<UserVO> userVOPageResponses = PageResponse.of(current, size, userPage.getTotal(), userVOList);
        return ResultUtils.success(userVOPageResponses);
    }

    // endregion

    // region excel 导入导出

    @PostMapping("/import")
    public BaseResponse<Boolean> importUser(@RequestParam("file") MultipartFile multipartFile, HttpServletRequest request) throws IOException {
        String excelFilePath = null;
        String handleExcelImageDir = null;
        try {
            // 创建保存excel的根目录
            File mkdir = FileUtil.mkdir(FileConstant.EXCEL_FILE_TEMP_SAVE_DIR);
            if (!mkdir.exists()) {
                log.error("excel 导入，保存excel根目录创建失败，目录：{}", FileConstant.EXCEL_FILE_TEMP_SAVE_DIR);
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "数据导入失败");
            }
            String excelFileName = UUID.fastUUID().toString(true);
            String excelFileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
            // 临时保存excel的目录
            excelFilePath = Paths.get(FileConstant.EXCEL_FILE_TEMP_SAVE_DIR, excelFileName + "." + excelFileSuffix).toString();
            // 临时处理excel图片的目录
            handleExcelImageDir = Paths.get(FileConstant.EXCEL_IMAGE_TEMP_SAVE_DIR, excelFileName).toString();
            // 先保存 excel 文件到本地
            File excelFile = new File(excelFilePath);
            multipartFile.transferTo(excelFile);
            // 创建excel监听器
            UserExcelListener userExcelListener = new UserExcelListener(userService, request, excelFilePath, handleExcelImageDir);
            // 导入数据
            excelManager.importData(excelFilePath, userExcelListener);

            return ResultUtils.success(true);
        } finally {
            // 删除临时文件
            FileUtil.del(excelFilePath);
            FileUtil.del(handleExcelImageDir);
        }
    }

    @PostMapping("/export")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public void exportUser(@RequestBody UserQueryRequest userQueryRequest, HttpServletResponse response) throws IOException {
        QueryWrapper<User> queryWrapper = userService.buildQueryWrapper(userQueryRequest);
        List<User> userList = userService.list(queryWrapper);
        List<UserVO> userVOList = userList.stream().map(user -> {
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            // 补全头像地址
            if (StrUtil.isNotBlank(userVO.getUserAvatar())) {
                userVO.setUserAvatar(FileConstant.SYSTEM_FILE_ROOT_DIR + userVO.getUserAvatar());
            }
            return userVO;
        }).toList();
        excelManager.exportData("用户列表", UserVO.class, userVOList, response);
    }

    // endregion

    /**
     * 更新个人信息
     */
    @PostMapping("/update/my")
    @AuthCheck(mustRole = DictUserRole.USER)
    public BaseResponse<Boolean> updateMyUser(@RequestBody UserUpdateMyRequest userUpdateMyRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userUpdateMyRequest == null, ErrorCode.PARAMS_ERROR);
        // 获取当前登录用户信息
        User loginUser = userService.getLoginUser(request);
        User user = new User();
        BeanUtils.copyProperties(userUpdateMyRequest, user);
        user.setId(loginUser.getId());
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

}
