package com.datalabel.service;

import com.datalabel.annotation.OperationLog;
import com.datalabel.entity.User;
import com.datalabel.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @OperationLog(value = "用户登录", type = "登录")
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    public List<User> findAll() {
        return userMapper.findAll();
    }
    
    public List<User> findByOrganizationId(Long orgId) {
        return userMapper.findByOrganizationId(orgId);
    }
    
    public List<User> findByRoleId(Long roleId) {
        return userMapper.findByRoleId(roleId);
    }
    
    @OperationLog(value = "保存用户", type = "新增/修改")
    public boolean save(User user) {
        if (user.getId() == null) {
            return userMapper.insert(user) > 0;
        } else {
            return userMapper.update(user) > 0;
        }
    }

    @OperationLog(value = "更新用户", type = "修改")
    public boolean update(User user) {
        return userMapper.update(user) > 0;
    }

    @OperationLog(value = "删除用户", type = "删除")
    public boolean deleteById(Long id) {
        return userMapper.deleteById(id) > 0;
    }

    @OperationLog(value = "用户绑定角色", type = "绑定")
    public boolean bindRole(Long userId, Long roleId) {
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setRoleId(roleId);
            return userMapper.update(user) > 0;
        }
        return false;
    }
}
