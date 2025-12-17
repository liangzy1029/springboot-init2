package com.example.generator.core.manager;

import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Objects;

/**
 * JDBC管理类：实例化设计，持有数据库连接配置，封装JDBC操作
 */
@Slf4j
public class JdbcManager {

    // 实例属性：数据库连接配置（每个JdbcManager实例对应一套连接配置）
    private final String url;
    private final String username;
    private final String password;

    // 静态代码块：只加载一次MySQL驱动（兼容旧版本）
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            log.error("MySQL驱动加载失败，请检查驱动依赖", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 构造器：初始化数据库连接配置
     *
     * @param url      数据库URL
     * @param username 用户名
     * @param password 密码
     */
    public JdbcManager(String url, String username, String password) {
        this.url = Objects.requireNonNull(url, "数据库URL不能为空");
        this.username = Objects.requireNonNull(username, "数据库用户名不能为空");
        this.password = Objects.requireNonNull(password, "数据库密码不能为空");
    }

    /**
     * 获取数据库连接（自动关闭，配合try-with-resources）
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 执行查询SQL（核心方法，回调模式处理结果集）
     *
     * @param sql     查询SQL
     * @param params  SQL参数（无参数传null）
     * @param handler 结果集处理器
     * @param <T>     返回类型
     * @return 解析后的结果
     */
    public <T> T query(String sql, Object[] params, ResultSetHandler<T> handler) {
        try (
                Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            // 设置SQL参数
            setParameters(pstmt, params);

            // 执行查询并回调解析
            try (ResultSet rs = pstmt.executeQuery()) {
                return handler.handle(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("JDBC查询执行失败，SQL: " + sql, e);
        }
    }

    /**
     * 辅助方法：给PreparedStatement设置参数
     */
    private void setParameters(PreparedStatement pstmt, Object[] params) throws SQLException {
        if (params == null || params.length == 0) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]); // JDBC参数索引从1开始
        }
    }

    /**
     * 结果集处理器接口（函数式接口，支持Lambda）
     *
     * @param <T> 解析后的返回类型
     */
    @FunctionalInterface
    public interface ResultSetHandler<T> {
        T handle(ResultSet rs) throws SQLException;
    }
}