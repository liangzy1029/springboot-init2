package com.example.springbootinit.constant;

/**
 * 通用常量
 */
public interface CommonConstant {

    /**
     * 升序
     */
    String SORT_ORDER_ASC = "ascend";

    /**
     * 降序
     */
    String SORT_ORDER_DESC = "descend";

    /**
     * 默认查询当前页
     */
    Long DEFAULT_CURRENT_PAGE = 1L;

    /**
     * 默认每页查询大小
     */
    Long DEFAULT_PAGE_SIZE = 10L;

    /**
     * 用户查询每页大小限制
     */
    int USER_PAGE_SIZE_LIMIT = 50;

}
