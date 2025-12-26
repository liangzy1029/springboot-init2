package com.example.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springbootinit.constant.CommonConstant;
import com.example.springbootinit.constant.UserConstant;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.exception.ThrowUtils;
import com.example.springbootinit.mapper.UserMapper;
import com.example.springbootinit.model.dto.user.UserQueryRequest;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictUserRole;
import com.example.springbootinit.model.vo.UserVO;
import com.example.springbootinit.service.UserService;
import com.example.springbootinit.utils.SqlUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import static com.example.springbootinit.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    // 读写锁（写锁=批量，读锁=单个）
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    // 读锁（单个添加用）
    private final Lock addReadLock = rwLock.readLock();
    // 写锁（批量添加用）
    private final Lock addWriteLock = rwLock.writeLock();

    @Override
    public long addUser(User user) {
        String userAccount = user.getUserAccount();
        String userName = user.getUserName();
        String userPassword = user.getUserPassword();
        // 1.填充默认值、去除前后空格
        user.setUserAccount(StrUtil.isBlank(userAccount) ? null : userAccount.trim());
        String encryptPassword = StrUtil.isBlank(userPassword) ? this.getEncryptPassword(UserConstant.DEFAULT_PASSWORD) : this.getEncryptPassword(userPassword.trim());
        user.setUserPassword(encryptPassword);
        user.setUserName(StrUtil.isBlank(userName) ? RandomUtil.randomString(10) : userName.trim());
        // 2.校验参数
        this.validUser(user, true);
        userAccount = user.getUserAccount();
        try {
            // 当前是否存在批量操作
            addReadLock.lock();
            synchronized (userAccount.intern()) {
                long count = this.count(Wrappers.lambdaQuery(User.class).eq(User::getUserAccount, userAccount));
                if (count > 0) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号重复");
                }
                boolean result = this.save(user);
                ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
            }
            return user.getId();
        } finally {
            addReadLock.unlock();
        }
    }

    @Override
    public void importUsers(List<User> userList, Map<String, Integer> AccountRowMap) {
        List<String> accountList = userList.stream().map(User::getUserAccount).toList();
        try {
            addWriteLock.lock();
            LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class).in(User::getUserAccount, accountList);
            List<User> existUserList = this.getBaseMapper().selectList(queryWrapper);
            if (CollUtil.isNotEmpty(existUserList)) {
                StringBuilder sb = new StringBuilder();
                existUserList.forEach(user -> {
                    if (AccountRowMap.containsKey(user.getUserAccount())) {
                        sb.append("、").append(AccountRowMap.get(user.getUserAccount()));
                    }
                });
                String errorMessage = sb.toString().replaceFirst("、", "");
                throw new BusinessException(ErrorCode.OPERATION_ERROR, String.format("账号已在系统中存在，请检查 %s 行", errorMessage));
            }
            this.baseMapper.insert(userList);
        } finally {
            addWriteLock.unlock();
        }
    }

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        // 1.校验参数
        if (StrUtil.hasBlank(userAccount, userPassword, checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号长度不少于 4 位");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码长度不少于 8 位");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        userAccount = userAccount.trim();
        try {
            // 当前是否存在批量操作
            addReadLock.lock();
            synchronized (userAccount.intern()) {
                // 2.查询用户是否已存在
                LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class).eq(User::getUserAccount, userAccount);
                long count = this.baseMapper.selectCount(queryWrapper);
                if (count > 0) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号已被注册");
                }
                // 3. 加密密码
                String encryptPassword = getEncryptPassword(userPassword);
                // 4. 创建用户，插入数据库
                User user = new User();
                user.setUserAccount(userAccount);
                user.setUserPassword(encryptPassword);
                user.setUserName(RandomUtil.randomString(10));
                user.setUserRole(DictUserRole.USER.getValue());
                boolean saveResult = this.save(user);
                if (!saveResult) {
                    throw new BusinessException(ErrorCode.OPERATION_ERROR, "注册失败，数据库错误");
                }
                return user.getId();
            }
        } finally {
            addReadLock.unlock();
        }
    }

    @Override
    public UserVO userLogin(String userAccount, String userPassword) {
        // 1.校验
        if (StrUtil.hasBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号长度不少于 4 位");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码长度不少于 8 位");
        }
        // 2.加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 3.查询用户是否存在
        LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class)
                .eq(User::getUserAccount, userAccount)
                .eq(User::getUserPassword, encryptPassword);
        User user = this.baseMapper.selectOne(queryWrapper);
        // 用户不存在
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }
        // 4. 如果用户存在，记录用户的登录态
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            request.getSession().setAttribute(USER_LOGIN_STATE, user);
        }
        // 5. 返回脱敏的用户信息
        return this.toUserVO(user);
    }

    @Override
    public boolean userLogout() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return true;
        }
        HttpServletRequest request = attributes.getRequest();
        // 先判断用户是否登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        if (userObj == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户未登录");
        }
        // 移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public String getEncryptPassword(String userPassword) {
        // 盐值，混淆密码
        final String SALT = "yuan";
        return DigestUtils.md5DigestAsHex((userPassword + SALT).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public User getLoginUser() {
        // 获取当前请求上下文
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从上下文中获取 HttpServletRequest 实例
        HttpServletRequest request = attributes.getRequest();
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从数据库查询
        long userId = currentUser.getId();
        currentUser = this.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    @Override
    public void validUser(User user, boolean add) {
        ThrowUtils.throwIf(user == null, ErrorCode.PARAMS_ERROR);
        // 1.从对象中取值
        String userAccount = user.getUserAccount();
        String userPassword = user.getUserPassword();
        String userRole = user.getUserRole();

        // 添加时，参数的非空校验
        if (add) {
            ThrowUtils.throwIf(StrUtil.isBlank(userAccount), ErrorCode.PARAMS_ERROR, "用户账号不能为空");
            ThrowUtils.throwIf(StrUtil.isBlank(userPassword), ErrorCode.PARAMS_ERROR, "用户密码不能为空");
            ThrowUtils.throwIf(StrUtil.isBlank(userRole), ErrorCode.PARAMS_ERROR, "用户角色不能为空");
        }
        // 添加、更新，都会校验
        if (StrUtil.isNotBlank(userAccount) && userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号长度不少于 4 位");
        }
        if (StrUtil.isNotBlank(userPassword) && userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码长度不少于 8 位");
        }
        if (StrUtil.isNotBlank(userRole)) {
            DictUserRole dictUserRole = DictUserRole.getEnumByValue(userRole);
            ThrowUtils.throwIf(dictUserRole == null, ErrorCode.PARAMS_ERROR, "用户角色错误");
        }
    }

    @Override
    public QueryWrapper<User> buildQueryWrapper(UserQueryRequest userQueryRequest) {
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = userQueryRequest.getId();
        String userAccount = userQueryRequest.getUserAccount();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        // 1. 参数校验
        ThrowUtils.throwIf(SqlUtils.validSortField(sortField), ErrorCode.PARAMS_ERROR, "参数非法");
        ThrowUtils.throwIf(id != null && id <= 0, ErrorCode.PARAMS_ERROR, "参数非法");
        // 2. 封装条件
        return Wrappers.query(User.class)
                .eq(id != null, "id", id)
                .like(StrUtil.isNotBlank(userAccount), "userAccount", userAccount)
                .like(StrUtil.isNotBlank(userName), "userName", userName)
                .eq(StrUtil.isNotBlank(userRole), "userRole", userRole)
                .like(StrUtil.isNotBlank(userProfile), "userProfile", userProfile)
                .orderBy(StrUtil.isNotBlank(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC), sortField);
    }

    @Override
    public UserVO toUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

}
