# 富丽宫表白墙 Web 项目

一个表白墙 Web 应用，支持发帖、回复、点赞功能。

## 技术栈

- **后端**: Spring Boot 3, Java 17, H2 Database, Spring Data JPA, Lombok
- **前端**: Vue 3 (Script Setup), Vite, Element Plus, Axios

## 项目结构

```
.
├── backend/          # Spring Boot 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/zhihu/
│   │   │   │   ├── entity/      # 实体类
│   │   │   │   ├── repository/  # 数据访问层
│   │   │   │   ├── service/     # 业务逻辑层
│   │   │   │   ├── controller/  # 控制器层
│   │   │   │   └── dto/         # 数据传输对象
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── pom.xml
│   └── README.md
├── frontend/         # Vue 3 前端项目
│   ├── src/
│   │   ├── views/    # 页面组件
│   │   ├── router/   # 路由配置
│   │   ├── api/      # API 请求封装
│   │   └── App.vue
│   ├── package.json
│   └── vite.config.js
└── README.md

```

## 快速开始

### 后端启动

1. 进入后端目录：
```bash
cd backend
```

2. 使用 Maven 运行：
```bash
mvn spring-boot:run
```

后端将在 `http://localhost:8080` 启动

### 前端启动

1. 进入前端目录：
```bash
cd frontend
```

2. 安装依赖：
```bash
npm install
```

3. 启动开发服务器：
```bash
npm run dev
```

前端将在 `http://localhost:5173` 启动

## API 接口

- `POST /api/users/login` - 用户登录
- `GET /api/questions` - 获取问题列表
- `GET /api/questions/{id}` - 获取问题详情及回答
- `POST /api/questions` - 发布问题
- `POST /api/answers` - 回答问题
- `POST /api/answers/{id}/like` - 给回答点赞

## 功能说明

1. **提问功能**: 在首页点击"我要提问"按钮，填写标题和内容即可发布问题
2. **回答功能**: 在问题详情页底部输入框填写回答内容并提交
3. **点赞功能**: 点击回答右下角的"点赞"按钮即可为回答点赞

## 注意事项

- 当前版本使用 H2 内存数据库，重启后数据会丢失
- 用户登录功能已实现但未完全集成到前端，当前使用固定的 creatorId=1
- 如需持久化数据，可修改 `application.properties` 使用 MySQL 数据库


