```markdown
健身房智能管理系统

一个基于 Spring Boot + Vue 3 的全栈健身房管理平台，包含会员管理、员工管理、器材管理、课程预约以及 AI 健身助手等功能。系统区分管理员与会员双角色，通过 Session 拦截器实现权限控制，并接入 DeepSeek API 提供智能对话服务。

> 本人大二课程实践项目，用于展示 Spring Boot + MyBatis + Vue 全栈开发能力。

技术栈

后端
- **框架**：Spring Boot 3.5.11
- **ORM**：MyBatis 3.0.4
- **数据库**：MySQL 8.0
- **工具**：Lombok、Maven
- **AI 集成**：DeepSeek API（Chat Completions）

前端
- **框架**：Vue 3 + TypeScript
- **构建工具**：Vite 8
- **UI 库**：Element Plus
- **HTTP 客户端**：Axios
- **路由**：Vue Router 5

项目结构
gym-management-system/
├── src/main/java/com/gym/          # 后端代码
│   ├── controller/                 # REST API 控制器
│   ├── service/                    # 业务逻辑接口与实现
│   ├── mapper/                     # MyBatis Mapper 接口
│   ├── pojo/                       # 实体类
│   ├── security/                   # 登录拦截器
│   └── config/                     # Web 配置（CORS、拦截器注册）
├── src/main/resources/
│   ├── mapper/                     # MyBatis XML 映射文件
│   ├── application.yml             # 后端配置文件
│   └── gym_management_system.sql   # 数据库初始化脚本
├── frontend/                       # 前端项目（Vue 3）
│   ├── src/                        # 前端源码
│   ├── index.html
│   ├── package.json
│   └── vite.config.ts
└── pom.xml                         # Maven 依赖管理

```

#  如何运行

##  1.环境准备

- JDK 17 或以上
- Maven 3.6+
- MySQL 8.0
- Node.js 20+（用于前端）

## 2.数据库初始化

​	在 MySQL 中创建数据库：
​	CREATE DATABASE gym_management_system DEFAULT CHARACTER SET utf8mb4;

​	导入项目根目录下的 `gym_management_system.sql` 脚本：

```bash
mysql -u root -p gym_management_system < gym_management_system.sql
```

## 3. 修改后端配置
编辑 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gym_management_system
    username: root
    password: 你的MySQL密码        # 替换为实际密码

deepseek:
  api:
    key: "your-api-key-here"      # 替换为你的 DeepSeek API Key
```

## 4. 启动后端
在项目根目录执行：
```bash
mvn clean package
mvn spring-boot:run
```
后端默认运行在 `http://localhost:8080`。

## 5. 启动前端
进入 `frontend` 目录：
```bash
cd frontend
npm install
npm run dev
```
前端默认运行在 `http://localhost:5173`，会自动代理 `/api` 请求到后端。

## 6. 登录体验
- **管理员账号**：`1001` / `123456`
- **会员账号**：`202009867` / `123456` （或任意 SQL 中存在的会员账号）

# 主要功能截图

## 登录页
- 支持管理员/会员双入口登录
- 账号密码校验，错误提示

![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 201102.png)

![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 201117.png)

## 管理员主页

- 展示总人数、员工数、会员数、器材数统计卡片
- 侧边栏导航至会员管理、员工管理、器材管理、课程管理等模块

![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 202631.png)

## 会员主页
- 显示会员个人信息概览
- 侧边栏可进入个人信息编辑、课程报名、我的课程、AI 聊天

![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 210628.png)

## AI 对话页
- 用户输入健身相关问题
- 系统自动携带该会员已报名课程信息作为上下文，调用 DeepSeek API 返回个性化回复
- 支持多轮对话（前端本地存储历史，可清空）

![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 210750.png)

## 课程管理（管理员）
- 增删改查课程信息

- 查看某课程下的报名会员列表

  ![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 210929.png)

## 会员管理 / 员工管理 / 器材管理
- 均支持增删改查操作

- 分页展示，字段完整

  ![](D:\Code\project—1\md文档\图片\Screenshot 2026-04-22 210952.png)



# 权限控制

- 使用 `SessionAuthInterceptor` 拦截所有 `/api/**` 请求
- 根据 Session 中是否存在 `admin` 或 `user` 属性判断登录状态
- 管理员接口与会员接口自动分流，未登录返回 401

#  AI 功能说明
- 调用 DeepSeek 的 `/v1/chat/completions` 接口
- 在用户提问前，自动拼接该会员已报名课程信息到 Prompt 中
- 系统提示词设定为“健身房训练与饮食建议助手”，回答要求具体、可执行

#  项目亮点
- 前后端分离架构，接口符合 RESTful 风格
- 基于 Session + 拦截器的角色权限模型
- 引入 AI 大模型，实现上下文感知的智能问答
- 使用 TypeScript 严格模式，提升前端代码健壮性
- Vite 代理配置，开发环境联调无跨域困扰
- 使用 BCrypt 加密存储用户密码，保障数据安全
- 通过 Spring 声明式事务保证删除课程时关联订单的原子性
- 全局异常处理器统一 API 错误响应格式，提升健壮性
- 使用 Redis 缓存课程列表，降低数据库压力，提升查询性能

#  待优化 / 未来计划
- [ ] 聊天记录持久化
- [ ] 单元测试与集成测试

