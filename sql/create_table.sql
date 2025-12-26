# 数据库初始化

-- 创建库
create database if not exists my_db;

-- 切换库
use my_db;

-- 用户表
create table if not exists `user`
(
    id           bigint auto_increment comment 'id' primary key,
    userAccount  varchar(256)                           not null comment '账号',
    userPassword varchar(512)                           not null comment '密码',
    userName     varchar(256)                           null comment '用户昵称',
    userAvatar   varchar(1024)                          null comment '用户头像',
    userProfile  varchar(512)                           null comment '用户简介',
    userRole     varchar(256) default 'user'            not null comment '用户角色：user/admin',
    editTime     datetime     default CURRENT_TIMESTAMP not null comment '编辑时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    UNIQUE KEY uk_userAccount (userAccount),
    INDEX idx_userName (userName)
) comment '用户' collate = utf8mb4_unicode_ci;

-- 插入数据
INSERT INTO `user` (id, userAccount, userPassword, userName, userAvatar, userProfile, userRole, editTime, createTime,
                    updateTime, isDelete)
VALUES (2003902233649721355, 'yuange', '3d9f25f9f4c6f20c94ae8857bf899a8a', '远哥', '', '我是站长', 'admin',
        '2025-01-01 00:00:00', '2025-01-01 00:00:00', '2025-01-01 00:00:00', 0);

