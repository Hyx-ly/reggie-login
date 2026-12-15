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

## 按编号查询账号

`GET /employee/{id}`，需要先登录（`LoginCheckFilter` 会拦未登录请求）。

- Controller：`@GetMapping("/{id}")` 转发给 `EmployeeServiceImpl.getById(Long id)`，返回 `Result<Employee>`
- Service：调 `EmployeeMapper.getById`，返回前把 `password` 置空
- Mapper：`resources/mapper/EmployeeMapper.xml` 里 `select ... from employee where id = #{id}`
- 查不到返回 `Result.fail("账号不存在")`（`code` 400）；成功返回 `code` 200 + `data`

```bash
curl -c cj.txt -H "Content-Type: application/json" -d '{"username":"admin","password":"123456"}' localhost:8080/employee/login
curl -b cj.txt localhost:8080/employee/3
```

## 员工列表条件查询

`GET /employee/employees`，需要先登录。两个查询参数都可选，传了就筛、不传就全查：

| 请求 | 效果 |
| --- | --- |
| `/employee/employees` | 全部员工 |
| `/employee/employees?name=张` | 姓名模糊匹配（`like concat('%', name, '%')`） |
| `/employee/employees?status=1` | 状态等值匹配（1 启用 / 0 停用） |
| `/employee/employees?name=张&status=1` | 两个条件同时生效 |

- Controller：`@GetMapping("/employees")`，两个参数都标 `@RequestParam(required = false)`，不传时为 `null`、不报错
- Service：`EmployeeServiceImpl.list(name, status)` 调 Mapper，返回前把 `password` 置空
- Mapper：`EmployeeMapper.list(@Param("name"), @Param("status"))`
- XML：`<where>` 包两个 `<if>`，条件成立才拼 `and ...`，`<where>` 会自动去掉多余的开头 `and`；没有条件时等同于 `select * from employee order by id`

```bash
curl -b cj.txt "localhost:8080/employee/employees"
curl -b cj.txt "localhost:8080/employee/employees?name=张"
curl -b cj.txt "localhost:8080/employee/employees?status=1"
curl -b cj.txt "localhost:8080/employee/employees?name=张&status=1"
```

## 目录

```
src/main/java/com/hyxly/reggie
├── controller/  EmployeeController
├── entity/      Employee
├── mapper/      EmployeeMapper
├── service/     EmployeeServiceImpl（校验 + 会话写入 + 按编号/条件查询）
└── filter/      LoginCheckFilter（未登录拦截）
src/main/resources
├── application.yml
└── mapper/EmployeeMapper.xml
sql/             db_reggie.sql
```

## License

MIT
