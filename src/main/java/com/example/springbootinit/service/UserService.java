package com.example.springbootinit.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springbootinit.model.dto.user.UserQueryRequest;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.vo.UserVO;

import java.util.List;
import java.util.Map;

/**
 * 用户服务
 */
public interface UserService extends IService<User> {

    /**
     * 添加用户
     */
    long addUser(User user);

    /**
     * Excel 批量添加用户
     */
    void importUsers(List<User> userList, Map<String, Integer> AccountRowMap);

    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @return 新用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);

    /**
     * 用户登录
     *
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @return 脱敏后的用户信息
     */
    UserVO userLogin(String userAccount, String userPassword);

    /**
     * 用户注销
     *
     * @return 退出登录是否成功
     */
    boolean userLogout();

    /**
     * 加密
     *
     * @param userPassword 用户密码
     * @return 加密后的用户密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 获取当前登录用户
     *
     * @return 登录用户信息
     */
    User getLoginUser();

    /**
     * 校验数据
     *
     * @param user 添加用户
     * @param add  对创建的数据进行校验
     */
    void validUser(User user, boolean add);

    /**
     * 构建查询条件
     */
    QueryWrapper<User> buildQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 获取用户 VO
     */
    UserVO toUserVO(User user);

}
