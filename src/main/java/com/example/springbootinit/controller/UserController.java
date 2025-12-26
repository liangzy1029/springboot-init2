package com.example.springbootinit.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springbootinit.annotation.AuthCheck;
import com.example.springbootinit.common.BaseResponse;
import com.example.springbootinit.common.DeleteRequest;
import com.example.springbootinit.common.PageResponse;
import com.example.springbootinit.common.ResultUtils;
import com.example.springbootinit.config.SystemConfig;
import com.example.springbootinit.constant.CommonConstant;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.exception.ThrowUtils;
import com.example.springbootinit.listener.UserExcelListener;
import com.example.springbootinit.manager.ExcelManager;
import com.example.springbootinit.model.dto.user.*;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictUserRole;
import com.example.springbootinit.model.vo.UserVO;
import com.example.springbootinit.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户接口
 */
@Slf4j
@RestController
@RequestMapping("/user")
@AuthCheck(mustRole = DictUserRole.ADMIN)
public class UserController {

    @Value("${system.user.adminId:0}")
    private Long adminId;

    @Resource
    private UserService userService;

    @Resource
    private ExcelManager excelManager;

    @Resource
    private SystemConfig systemConfig;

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
     * @return 脱敏后的用户登录信息
     */
    @PostMapping("/login")
    @AuthCheck(mustLogin = false)
    public BaseResponse<UserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest) {
        ThrowUtils.throwIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        UserVO loginUserVO = userService.userLogin(userAccount, userPassword);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 用户注销
     */
    @PostMapping("/logout")
    @AuthCheck(mustRole = DictUserRole.USER)
    public BaseResponse<Boolean> userLogout() {
        boolean result = userService.userLogout();
        return ResultUtils.success(result);
    }

    /**
     * 登录用户信息
     */
    @GetMapping("/get/login")
    @AuthCheck(mustRole = DictUserRole.USER)
    public BaseResponse<UserVO> getLoginUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser();
        return ResultUtils.success(userService.toUserVO(loginUser));
    }

    // endregion

    // region data 增删改查

    /**
     * 创建用户
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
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
        if (deleteRequest.getId() == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        if (adminId != null && adminId == id) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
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
        if (userUpdateRequest.getId() == null || userUpdateRequest.getId() <= 0) {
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
        return ResultUtils.success(userService.toUserVO(user));
    }

    /**
     * 分页获取用户
     */
    @PostMapping("/page/vo")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public BaseResponse<PageResponse<UserVO>> pageUserVO(@RequestBody UserQueryRequest userQueryRequest) {
        long current = Optional.ofNullable(userQueryRequest.getCurrent()).orElse(CommonConstant.DEFAULT_CURRENT_PAGE);
        long size = Optional.ofNullable(userQueryRequest.getSize()).orElse(CommonConstant.DEFAULT_PAGE_SIZE);
        // 校验参数和限制爬虫
        ThrowUtils.throwIf(current <= 0 || size <= 0 || size > CommonConstant.USER_PAGE_SIZE_LIMIT, ErrorCode.PARAMS_ERROR);
        Page<User> userPage = userService.page(new Page<>(current, size), userService.buildQueryWrapper(userQueryRequest));
        List<UserVO> userVOList = userPage.getRecords().stream().map(userService::toUserVO).collect(Collectors.toList());
        PageResponse<UserVO> userVOPageResponses = PageResponse.of(current, size, userPage.getTotal(), userVOList);
        return ResultUtils.success(userVOPageResponses);
    }

    // endregion

    // region excel 导入导出

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Boolean> importUser(@RequestParam("file") MultipartFile multipartFile) {
        excelManager.importData(multipartFile, UserVO.class, UserExcelListener::new);
        return ResultUtils.success(true);
    }

    @PostMapping("/export")
    @AuthCheck(mustRole = DictUserRole.ADMIN)
    public void exportUser(@RequestBody UserQueryRequest userQueryRequest, HttpServletResponse response) {
        QueryWrapper<User> queryWrapper = userService.buildQueryWrapper(userQueryRequest);
        List<User> userList = userService.list(queryWrapper);
        List<UserVO> userVOList = userList.stream().map(user -> {
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            // 补全头像地址
            if (StrUtil.isNotBlank(user.getUserAvatar())) {
                user.setUserAvatar(systemConfig.getFileSaveRootDir() + user.getUserAvatar());
            }
            return userVO;
        }).collect(Collectors.toList());
        String fileName = "用户列表_" + DateUtil.formatDate(new Date());
        excelManager.exportData(fileName, UserVO.class, userVOList, response);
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
        User loginUser = userService.getLoginUser();
        User user = new User();
        BeanUtils.copyProperties(userUpdateMyRequest, user);
        user.setId(loginUser.getId());
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

}
