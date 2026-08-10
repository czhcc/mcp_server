package com.trs.service;

import com.trs.entity.User;

import java.util.Optional;

/**
 * 用户服务接口
 *
 * @author czh
 * @since 2026-08-10
 */
public interface UserService {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户对象
     */
    Optional<User> findByUsername(String username);

    /**
     * 验证用户密码
     *
     * @param username 用户名
     * @param password 密码
     * @return 是否验证通过
     */
    boolean validatePassword(String username, String password);

    /**
     * 创建默认用户
     *
     * @return 创建的用户
     */
    User createDefaultUser();
}
