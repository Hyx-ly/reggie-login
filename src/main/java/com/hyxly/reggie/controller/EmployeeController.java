package com.hyxly.reggie.controller;

import com.hyxly.reggie.common.Result;
import com.hyxly.reggie.service.EmployeeServiceImpl;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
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
}
