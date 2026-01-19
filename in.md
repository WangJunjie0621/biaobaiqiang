分步式开发提示词（推荐）

第 1 步：项目初始化与数据库设计
此步骤确立数据结构，这是项目的基石。

提示词： 你是一个全栈架构师。我要开发一个简易版的知乎（Zhihu-like）Web 应用。 技术栈要求：

后端：Spring Boot 3, Java 17, H2 Database (为了简化，或者使用 MySQL), Spring Data JPA, Lombok。

前端：Vue 3 (Script Setup), Vite, Element Plus, Axios。

核心功能：

用户系统（简化版，仅需注册登录）。

提问/发帖（纯文本，无图片）。

回复/回答。

点赞功能。

当前任务： 请帮我设计数据库模型（Entity），并给出对应的建表 SQL 或 Java Entity 代码。 需要包含以下表：

User (id, username, password)

Question (id, title, content, creator_id, create_time)

Answer (id, content, question_id, creator_id, like_count, create_time) - 注意：这里将回复视为对问题的回答

请注意：不需要复杂的关联映射，使用简单的 ID 关联即可，保持代码量最少。

第 2 步：后端 API 开发
在确认数据结构后，让 AI 生成后端逻辑。

提示词： 基于上述的数据模型，请帮我编写 Spring Boot 后端代码。 要求：

创建 Repository 接口。

创建 Service 层，处理简单的业务逻辑。

创建 Controller 层，提供 RESTful API。

需要的 API 接口：

POST /api/users/login (模拟登录，返回简单的用户ID或 mock token)

POST /api/questions (发布问题)

GET /api/questions (获取问题列表)

GET /api/questions/{id} (获取问题详情及所有回答)

POST /api/answers (回答问题)

POST /api/answers/{id}/like (给回答点赞，每次调用+1)

请给出核心代码，省略 import 和样板代码，专注于逻辑实现。

第 3 步：前端基础搭建与视图
后端接口确定后，开始写前端。

提示词： 现在进行 Vue 3 前端开发。请使用 <script setup> 语法和 Element Plus 组件库。

请帮我生成以下页面的核心代码：

首页 (HomeView.vue)： 展示问题列表，右侧有一个“我要提问”的按钮。点击跳转到详情或弹出框。

详情页 (DetailView.vue)： 展示问题标题、内容，下方是回答列表。

每个回答右下角有一个“点赞”按钮，显示当前赞数。

底部有一个输入框用于提交新的回答。

提问页/组件： 简单的表单，输入标题和内容，提交到后端。

请封装一个简单的 axios 实例用于请求后端接口 /api/...。

第 4 步：联调与优化
最后让 AI 帮你把逻辑串起来。

提示词： 我已经有了基本的页面结构。现在请帮我完善 Vue 3 的逻辑部分：

在 DetailView.vue 中，页面加载时通过 Axios 调用 GET /api/questions/{id} 获取数据并渲染。

实现点赞逻辑：点击按钮调用 API，成功后前端点赞数立即 +1。

实现回答逻辑：输入内容后点击提交，调用 API，成功后刷新回答列表。

请给出修改后的 DetailView.vue 完整代码。