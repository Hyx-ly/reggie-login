# reggie-login

瑞吉外卖管理端登录模块的复现版本，写这个仓库是为了把登录链路上每个环节单独拆开看清楚：验证码怎么发、密码怎么比、会话怎么带、未登录怎么拦。

## 启动

```bash
# 1. 建库
mysql -uroot -p < sql/db_reggie.sql

# 2. 改 application.yml 里的口令
# 3. 启动
mvn spring-boot:run
```

后端监听 8080，页面由 Spring Boot 直接提供，不需要另起前端服务。

## 登录链路

1. 前端 `fetch` 把用户名口令以 JSON 提交到 `POST /employee/login`
2. `EmployeeController` 只做转发，校验在 `EmployeeServiceImpl.login()`
3. 密码用 MD5 摘要后比对；账号不存在与密码错误返回同一句"登录失败"
4. 校验通过把员工 id 写入 Session，键名 `employee`
5. `LoginCheckFilter` 拦全部请求，白名单只有登录与退出；未登录返回 `NOTLOGIN`

## 目录

```
src/main/java/com/hyxly/reggie
├── controller/  EmployeeController
├── service/     EmployeeServiceImpl（校验 + 会话写入）
└── filter/      LoginCheckFilter（未登录拦截）
sql/             db_reggie.sql
```

## License

MIT
