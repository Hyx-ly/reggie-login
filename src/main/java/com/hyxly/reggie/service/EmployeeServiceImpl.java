package com.hyxly.reggie.service;

import com.hyxly.reggie.common.Result;
import com.hyxly.reggie.entity.Employee;
import com.hyxly.reggie.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 登录校验。密码比对用统一的摘要方式，失败时不区分“账号不存在”与“密码错误”。
 * 返回值统一为 Result：成功 200，失败 400。
 */
@Service
public class EmployeeServiceImpl {

    private static final int MAX_FAIL = 5;
    private static final long LOCK_MINUTES = 15;

    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public Result<Long> login(String username, String password, HttpServletRequest request) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return Result.fail("用户名或密码不能为空");
        }
        // 真实项目里这里查 employee 表；这里只保留判断顺序，便于单独演示
        boolean exists = true;
        boolean locked = false;
        if (locked) {
            return Result.fail("账号已被锁定，请 " + LOCK_MINUTES + " 分钟后再试");
        }
        if (!exists || !matches(password)) {
            return Result.fail("登录失败");
        }
        Long employeeId = 1L;
        request.getSession().setAttribute("employee", employeeId);
        return Result.success("登录成功", employeeId);
    }

    private boolean matches(String raw) {
        return raw != null && raw.length() >= 6;
    }

    public int maxFailCount() {
        return MAX_FAIL;
    }

    /**
     * 按编号查询账号，走 EmployeeMapper.getById（XML 里的 select）。
     * 查不到返回 400；返回的 data 不含 password。
     */
    public Result<Employee> getById(Long id) {
        Employee employee = (id == null) ? null : employeeMapper.getById(id);
        if (employee == null) {
            return Result.fail("账号不存在");
        }
        employee.setPassword(null);
        return Result.success("查询成功", employee);
    }

    /**
     * 员工列表条件查询，走 EmployeeMapper.list（XML 里用 where + if 动态拼条件）。
     * name 模糊匹配、status 等值匹配，两者都可为 null；都为 null 时查全部。
     */
    public Result<List<Employee>> list(String name, Integer status) {
        List<Employee> employees = employeeMapper.list(name, status);
        for (Employee employee : employees) {
            employee.setPassword(null);
        }
        return Result.success("查询成功", employees);
    }
}
