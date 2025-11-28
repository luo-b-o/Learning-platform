package com.learning.platform.service.impl;

import com.learning.platform.mapper.UserMapper;
import com.learning.platform.model.User;
import com.learning.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return false;
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 设置角色为学生（默认）
        if (user.getRole() == null) {
            user.setRole(User.UserRole.STUDENT);
        }
        
        // 设置创建时间和更新时间
        Date now = new Date();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        
        // 默认状态为正常
        user.setStatus(1);
        
        return userMapper.insert(user) > 0;
    }
    
    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null) {
            // 尝试匹配加密密码
            if (passwordEncoder.matches(password, user.getPassword())) {
                return user;
            }
            
            // 如果未匹配成功，尝试直接比较密码（用于测试账号）
            if (password.equals(user.getPassword())) {
                return user;
            }
        }
        return null;
    }
    
    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    @Override
    public boolean updateUser(User user) {
        user.setUpdateTime(new Date());
        return userMapper.update(user) > 0;
    }
    
    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user != null && passwordEncoder.matches(oldPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setUpdateTime(new Date());
            return userMapper.update(user) > 0;
        }
        return false;
    }
} 