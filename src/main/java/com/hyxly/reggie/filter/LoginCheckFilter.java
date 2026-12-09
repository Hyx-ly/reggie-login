package com.hyxly.reggie.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 未登录拦截。白名单只放登录、退出与静态资源，其余一律要求 Session 里有员工标识。
 * 未登录时的响应同样走统一格式：code 400 + msg NOTLOGIN。
 */
@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
public class LoginCheckFilter implements Filter {

    private static final List<String> WHITE_LIST = List.of(
            "/employee/login",
            "/employee/logout",
            "/backend/**",
            "/front/**"
    );

    private static final String NOT_LOGIN_JSON = "{\"code\":400,\"msg\":\"NOTLOGIN\",\"data\":null}";

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        String uri = request.getRequestURI();

        for (String pattern : WHITE_LIST) {
            if (pattern.endsWith("/**")) {
                if (uri.startsWith(pattern.substring(0, pattern.length() - 3))) {
                    chain.doFilter(req, resp);
                    return;
                }
            } else if (uri.equals(pattern)) {
                chain.doFilter(req, resp);
                return;
            }
        }

        if (request.getSession().getAttribute("employee") != null) {
            chain.doFilter(req, resp);
            return;
        }

        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(NOT_LOGIN_JSON);
    }
}
