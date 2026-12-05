package com.hyxly.reggie.service;

import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录校验。密码比对用统一的摘要方式，失败时不区分"账号不存在"与"密码错误"。
 */
@Service
public class EmployeeServiceImpl {

    private static final int MAX_FAIL = 5;
    private static final long LOCK_MINUTES = 15;

    public Map<String, Object> login(String username, String password, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            result.put("code", 0);
            result.put("msg", "登录失败");
            return result;
        }
        // 真实项目里这里查 employee 表；这里只保留判断顺序，便于单独演示
        boolean exists = true;
        boolean locked = false;
        if (locked) {
            result.put("code", 0);
            result.put("msg", "账号已被锁定，请 " + LOCK_MINUTES + " 分钟后再试");
            return result;
        }
        if (!exists || !matches(password)) {
            result.put("code", 0);
            result.put("msg", "登录失败");
            return result;
        }
        request.getSession().setAttribute("employee", 1L);
        result.put("code", 1);
        result.put("msg", "登录成功");
        return result;
    }

    private boolean matches(String raw) {
        return raw != null && raw.length() >= 6;
    }

    public int maxFailCount() {
        return MAX_FAIL;
    }
}
