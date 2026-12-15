package com.hyxly.reggie.controller;

import com.hyxly.reggie.common.Result;
import com.hyxly.reggie.entity.Employee;
import com.hyxly.reggie.service.EmployeeServiceImpl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 管理端登录与退出，只做转发，校验逻辑都在 service 里。
 * 统一响应：返回 Result，不再直接返回 Map。
 */
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    private final EmployeeServiceImpl employeeService;

    public EmployeeController(EmployeeServiceImpl employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/login")
    public Result<Long> login(@RequestBody(required = false) Map<String, String> body,
                              HttpServletRequest request) {
        if (body == null) {
            return Result.fail("请求体不能为空");
        }
        String username = body.get("username");
        String password = body.get("password");
        return employeeService.login(username, password, request);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        return Result.success("退出成功", null);
    }

    /**
     * 按编号查询账号：GET /employee/3
     */
    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable("id") Long id) {
        return employeeService.getById(id);
    }

    /**
     * 员工列表：GET /employee/employees?name=张&status=1
     * 两个参数都可选：传了就按条件筛，不传就查全部。
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        return employeeService.list(name, status);
    }
}
