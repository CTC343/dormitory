# 高校宿舍管理系统

Spring Boot + Vue 3 + FastAPI 宿舍管理系统，支持管理员、宿管、学生和维修工，包含宿舍与床位管理、报修及照片、调宿、公告、访客、水电、出入记录、校园社区和 AI 助手。

## 运行环境

- JDK 11、Maven 3.6+
- Node.js 18+、npm
- Python 3.11（AI 报修服务）
- MySQL 5.7+；也可使用内置 H2 进行本地演示

## 本地快速启动（H2，无需 MySQL）

在项目根目录打开终端，启动后端：

```sh
cd Dormitory_business
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

另开终端启动前端：

```sh
cd vue
npm ci
npm run serve
```

打开 http://localhost:8080，后端地址为 http://localhost:9091。H2 数据保存在 `Dormitory_business/data/`，首次启动自动初始化。

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 宿管 | manager1 | 123456 |
| 学生 | stu001 | 123456 |

演示账号仅供本地使用。维修工账号由管理员在系统中创建。

## AI 报修服务

在新终端中运行：

```sh
cd ai-service
python -m venv .venv
```

Windows PowerShell 激活环境后启动：

```powershell
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

Linux/macOS 使用 `source .venv/bin/activate` 激活环境，其余命令相同。健康检查地址为 http://127.0.0.1:8000/health。

未配置模型密钥时使用本地规则和知识库检索。`app/prompts/` 与 `knowledge/` 中的 Markdown 是运行时资源，请保留。报修分析经人工审核后生成正式工单。

| 环境变量 | 说明 |
| --- | --- |
| `AI_LLM_API_KEY`、`AI_LLM_BASE_URL`、`AI_LLM_MODEL` | AI 报修服务的大模型配置 |
| `LLM_API_KEY`、`LLM_BASE_URL`、`LLM_MODEL` | 后端悬浮 AI 助手的大模型配置 |
| `AI_SERVICE_BASE_URL` | 后端连接 AI 服务，默认 `http://127.0.0.1:8000` |
| `AI_SERVICE_TOKEN` | 后端和 AI 服务应配置相同的内部令牌 |
| `AI_ENV` | 生产环境设置为 `production`，此时必须配置内部令牌 |
| `CORS_ALLOWED_ORIGINS` | 允许访问后端的前端来源 |

请在启动相应服务前设置环境变量；程序不会自动加载 `.env` 文件。真实密钥不要提交到仓库。

## MySQL 部署

在项目根目录执行以下命令导入基础数据库（脚本会读取后端资源目录中的共用 seed.sql）：

```sh
mysql -u root -p < doc/dormitory.sql
```

修改 `Dormitory_business/src/main/resources/application.properties` 中的数据库连接、用户名与密码，然后不带 `local` profile 启动：

```sh
cd Dormitory_business
mvn spring-boot:run
```

`doc/` 下的其他 SQL 用于旧版数据库升级或补充演示数据，按需执行。新数据库已包含基础模块，无需重复执行建表迁移。维修工及报修照片相关表、字段由后端启动时补齐。

## 构建与启动脚本

```sh
# 后端可执行 JAR
mvn -f Dormitory_business/pom.xml -DskipTests package

# 前端静态资源
cd vue
npm run build
```

使用上述命令分别启动后端和前端。

可选公网演示：先运行后端并构建前端，安装 Cloudflare Tunnel 后执行 `start-public.ps1 -TunnelExe <cloudflared路径> -NodeExe <node路径>`，通过 `stop-public.ps1` 停止。

## 源码排版与图片替换

业务源码使用多行排版，编辑器缩进规则见 `.editorconfig`。前端和公网网关可在 `vue` 目录执行 `npm run format` 统一排版，执行 `npm run format:check` 检查格式。构建后的业务 JS、CSS 和 HTML 也保留可读排版。

系统背景图是 `vue/src/assets/images/campus-bg.jpg`，侧栏校徽是 `vue/src/assets/logo-wnu.jpg`。请替换源码中的图片，使用与扩展名一致的图片格式。开发模式会重新编译资源；部署静态页面时需重新执行 `npm run build`。

`vue/dist/` 是生成目录，请勿直接在其中替换图片或修改代码；构建时会依据源码更新这些文件，并生成带内容哈希的新资源路径。

## 目录

- `Dormitory_business/src/main/`：后端代码、配置和 H2 初始化脚本
- `vue/src/`、`vue/public/`：前端代码与静态资源
- `ai-service/app/`、`ai-service/knowledge/`：AI 服务和运行时知识库
- `doc/*.sql`：数据库初始化、迁移与演示数据
- `scripts/`：公网演示网关

仓库仅收录运行所需的源码、依赖清单、配置、脚本与本说明。报告、学习路线、设计材料、测试评估材料、虚拟环境、依赖目录、构建产物、日志和本地上传文件不随版本发布。
