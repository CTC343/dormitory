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

## 项目结构

主体采用 Vue 3 前端、Spring Boot 业务后端和独立 FastAPI 报修分析服务。下面列出当前仓库中的主要目录与关键文件；同类文件按职责归组，省略 Python 包标记 `__init__.py` 等重复项。根目录名称取决于本地克隆位置，树中沿用本机项目目录名。

```text
dormitory-management-system-master/
├── ai-service/                               # Python AI 报修分析服务
│   ├── app/
│   │   ├── main.py                           # FastAPI 入口、健康检查、分析/反馈/指标接口
│   │   ├── config.py                         # 模型、知识库、数据目录、阈值及内部令牌配置
│   │   ├── prompts/                          # 提示词与规则策略文档，属于运行资源
│   │   │   ├── 01-信息完整性检查.md           # 信息补充策略说明
│   │   │   ├── 02-工单分类.md                 # 分类模型实际加载的 Prompt
│   │   │   ├── 03-SOP问答.md                  # 维修规程问答与依据使用策略
│   │   │   ├── 04-风险检查.md                 # 风险检查策略说明
│   │   │   ├── ticket_classification_v1.md    # 旧分类提示词入口说明
│   │   │   └── solution_generation_v1.md      # 旧处理建议提示词入口说明
│   │   ├── schemas/
│   │   │   ├── ticket.py                     # 分析请求/响应、故障分类、紧急程度和部门枚举
│   │   │   └── feedback.py                   # 反馈请求和指标响应结构
│   │   ├── services/
│   │   │   ├── workflow.py                   # 风险预检 → 分类 → 规程检索 → 结果检查
│   │   │   ├── classifier.py                 # 故障分类与本地规则回退
│   │   │   ├── llm_service.py                # 兼容模型接口调用、重试和分类 JSON 校验
│   │   │   ├── prompt_library.py             # 按名称加载并缓存提示词文档
│   │   │   ├── rag_service.py                # SOP 切分、散列向量、Chroma 候选检索与重排
│   │   │   └── risk_engine.py                # 高风险、低置信度和依据不足等复核判断
│   │   └── repositories/
│   │       └── analysis_log_repository.py    # SQLite 分析日志、用户反馈和指标统计
│   ├── knowledge/                            # 6 份维修/应急 SOP，运行时读取
│   │   ├── electrical.md                     # 电气故障规程
│   │   ├── plumbing.md                       # 给排水故障规程
│   │   ├── network.md                        # 网络故障规程
│   │   ├── door_lock.md                      # 门锁故障规程
│   │   ├── air_conditioner.md                # 空调故障规程
│   │   └── emergency_escalation.md            # 紧急事件升级规程
│   ├── requirements.txt                      # Python 依赖清单
│   └── .gitignore                            # 排除虚拟环境、数据库和检索索引等本地文件
├── Dormitory_business/                       # Spring Boot 业务后端（保留现有目录名）
│   ├── pom.xml                               # 后端模块依赖与构建配置
│   └── src/main/
│       ├── java/com/example/springboot/
│       │   ├── SpringbootApplication.java    # Spring Boot 启动入口
│       │   ├── common/                       # 公共配置、认证授权、异常处理和辅助工具
│       │   │   ├── LoginInterceptor.java     # 受保护请求的登录状态检查
│       │   │   ├── SessionAuth.java          # 角色、本人身份和所属楼栋权限校验
│       │   │   ├── PasswordUtil.java         # 密码编码、验证及旧摘要兼容
│       │   │   ├── Result.java               # 统一业务响应 code/msg/data
│       │   │   ├── GlobalExceptionHandler.java # 统一异常响应
│       │   │   ├── LocalAiSchemaConfig.java  # local 模式补充 AI 报修表结构
│       │   │   ├── RepairSchemaUpgrade.java  # 启动时补齐维修工/报修照片等表和字段
│       │   │   └── UtilityCollectScheduler.java # 水电模拟采集定时任务
│       │   ├── controller/                   # HTTP 接口入口，按业务模块划分
│       │   │   ├── AssistantController.java  # 悬浮 AI 小助手接口
│       │   │   ├── AiRepairController.java   # AI 分析、待审查询、确认/驳回和反馈接口
│       │   │   ├── RepairController.java     # 人工报修、照片及维修工工作台接口
│       │   │   └── MaintenanceWorkerController.java # 维修工账户及通讯录接口
│       │   ├── entity/                       # 学生、楼栋、房间、工单、社区和告警等实体
│       │   ├── mapper/                       # MyBatis-Plus Mapper，访问业务数据表
│       │   └── service/                      # 业务接口、部分直接实现的服务及公共业务规则
│       │       ├── HousingPolicy.java        # 入住资格、楼栋条件和空床位规则
│       │       ├── RepairPhotoService.java   # 照片上传、用途、归属和访问检查
│       │       ├── MaintenanceWorkerService.java # 维修工账户、启停和密码处理
│       │       ├── dto/                      # 跨服务请求、助手动作和资料响应等传输对象
│       │       └── impl/                     # 主要业务实现和远程服务客户端
│       │           ├── AiRepairServiceImpl.java # AI 申请落库、人工审核及重复确认处理
│       │           ├── HttpAiServiceClient.java # Java 调用 Python 分析/反馈/指标接口
│       │           ├── AssistantServiceImpl.java # 助手本地指令、搜索及角色动作检查
│       │           └── OpenAiCompatibleAssistantLlmClient.java # 助手外部模型客户端
│       └── resources/
│           ├── application.properties        # 默认部署配置，包含 MySQL 和 AI 服务连接
│           ├── application-local.properties  # H2 本地演示、初始化顺序和上传目录配置
│           ├── schema-h2.sql                 # H2 基础业务表结构
│           ├── schema-ai-h2.sql              # H2 AI 申请表、工单关联字段及索引
│           └── seed.sql                      # H2/MySQL 共用的基础演示数据
├── vue/                                      # Vue 3 前端
│   ├── package.json                          # 前端依赖及 serve/build/format 命令
│   ├── package-lock.json                     # npm 依赖锁定文件
│   ├── vue.config.js                         # 开发代理、history 路由与构建配置
│   ├── .prettierrc.json                       # 前端及网关源码格式化规则
│   ├── public/                               # HTML 入口模板和站点图标
│   └── src/
│       ├── main.js                           # Vue 应用创建、插件和公共能力注册
│       ├── App.vue                           # 应用根组件
│       ├── assets/
│       │   ├── css/                          # 页面样式、全局样式和响应式布局
│       │   ├── js/                           # 登录、住宿、报修、调宿等页面逻辑
│       │   ├── images/                       # 桌面/移动端校园背景
│       │   └── logo-wnu.jpg                   # 侧栏学校标识
│       ├── components/                       # 导航、统计、表单和图片等公共组件
│       │   ├── AssistantWidget.vue           # 悬浮 AI 小助手（维修工端不显示）
│       │   ├── RepairPhotoUploader.vue       # 修前/修后照片上传
│       │   ├── RepairPhotos.vue              # 报修照片查看
│       │   ├── StudentRegisterDialog.vue     # 学生注册对话框
│       │   └── ChangePasswordDialog.vue      # 修改密码对话框
│       ├── layout/Layout.vue                 # 管理端、学生端与维修工共用页面框架
│       ├── router/index.js                   # 页面路由、登录跳转和角色访问限制
│       ├── store/index.js                    # Vuex 状态容器
│       ├── utils/
│       │   ├── request.js                    # Axios 封装、统一响应与会话失效处理
│       │   ├── assistant.js                  # 助手执行接口的请求封装
│       │   ├── assistantBridge.js            # 助手与目标页面的搜索/表单草稿事件桥
│       │   ├── studentApplicationDraft.js    # 按学生账号保存报修/调宿未提交草稿
│       │   └── sharedPageMethods.js          # 页面共用交互方法
│       └── views/                            # 各业务页面
│           ├── Login.vue                     # 多角色登录
│           ├── Home.vue                      # 管理首页统计、通知和告警
│           ├── StuInfo.vue                   # 学生资料管理
│           ├── DormManagerInfo.vue           # 宿管资料管理
│           ├── BuildingInfo.vue              # 楼栋资料管理
│           ├── RoomInfo.vue                  # 房间、容量和床位管理
│           ├── NoticeInfo.vue                # 公告维护
│           ├── MyRoomInfo.vue                # 学生本人宿舍、室友和水电概览
│           ├── ApplyChangeRoom.vue           # 学生调宿申请
│           ├── AdjustRoomInfo.vue            # 管理端调宿审核
│           ├── ApplyRepairInfo.vue           # 学生人工/AI 报修及个人记录
│           ├── RepairInfo.vue                # 管理端正式工单和 AI 申请审核
│           ├── WorkerWorkbench.vue           # 维修工按楼栋查看和办理工单
│           ├── WorkerInfo.vue                # 管理员维护维修工账户
│           ├── UtilityInfo.vue               # 水电采集、历史和超限告警
│           ├── AccessInfo.vue                # 返寝、晚归告警与大件物品登记
│           ├── VisitorInfo.vue               # 访客登记
│           ├── ForumInfo.vue                 # 学生校园社区
│           ├── ForumManageInfo.vue           # 社区内容管理
│           └── SelfInfo.vue                  # 个人资料和账户操作
├── doc/                                      # 当前仓库保留的数据库脚本
│   ├── dormitory.sql                         # MySQL 初始化建表，并读取共用 seed.sql
│   ├── ai_repair_migration.sql               # 旧版 MySQL 的 AI 报修迁移脚本
│   ├── utility_migration.sql                 # 水电模块迁移脚本
│   ├── access_migration.sql                  # 出入管理迁移脚本
│   ├── visitor_scope_migration.sql           # 访客楼栋/房间及登记人字段迁移
│   ├── access_seed.sql                       # 出入管理演示数据
│   └── campus_seed.sql                       # 校园住宿等扩展示例数据
├── scripts/public-server.cjs                 # 托管 vue/dist，并将 /api 代理到 Java 后端
├── start-public.ps1                          # 启动本地公网网关与 Cloudflare Tunnel
├── stop-public.ps1                           # 停止上述脚本记录的公网演示进程
├── pom.xml                                   # Maven 父项目，聚合 Dormitory_business 模块
├── .editorconfig                             # 编码、换行和缩进约定
├── .gitignore                                # 仓库提交范围与本地文件排除规则
└── README.md                                 # 功能、启动部署和项目结构说明
```

### 主要调用关系

- **普通业务**：Vue 页面通过 `utils/request.js` 请求 `/api`，开发代理或公网网关转发到 Java `controller`；业务校验由 `service` 执行，再经 `mapper` 访问 MySQL/H2。后端授权依据服务端 Session，前端路由限制用于页面访问控制。
- **AI 辅助报修**：学生提交描述和修前照片，Java 校验身份、住宿及照片归属后，通过 `HttpAiServiceClient` 调用 Python 工作流。Python 返回分类、紧急程度、规程来源与复核提示，Java 保存待审核申请；有权限的管理员或宿管确认后生成正式工单，再交维修工办理。人工报修直接创建正式工单。
- **悬浮 AI 小助手**：`AssistantWidget.vue` 调用 Java 助手接口，后端先匹配本地指令，按配置使用模型补充回复。前端通过事件桥执行允许的页面跳转、搜索或打开草稿；正式业务仍需在页面中手动提交。这条链路与 Python 报修分析服务分开。
- **AI 规则与检索**：Python 分类模型实际加载 `02-工单分类.md`；信息完整性、规程建议和风险复核由当前 Python 规则与检索逻辑完成，并非四份 Prompt 分别调用模型。`knowledge/` 当前包含 6 份 SOP，Chroma 不可用时回退到本地候选集检索；SQLite 保存分析和反馈记录。

### 提交范围与初始化说明

上面的目录树以当前 Git 跟踪文件为准。评测、测试、CI 和图文材料的提交范围，以及 H2 初始化脚本的职责如下：

| 目录或内容 | 当前情况 |
| --- | --- |
| `ai-service/evaluation/`、`ai-service/tests/`、`ai-service/pytest.ini` | 已由根 `.gitignore` 排除；本地即使保留，也不随当前版本发布 |
| `.github/workflows/ci.yml` | `.github/` 当前被忽略，仓库未跟踪该 CI 工作流 |
| `doc/ai-repair-workflow.md`、`doc/images/` | 当前 `doc/` 只提交 SQL；流程在本节说明，报告与截图另行保存 |
| `schema-h2.sql` 中同时存放结构和数据 | 当前已拆分：基础结构在 `schema-h2.sql`，演示数据在 `seed.sql`，AI 结构由 `LocalAiSchemaConfig` 加载 `schema-ai-h2.sql` |

`vue/node_modules/`、`vue/dist/`、后端 `target/`、H2 与上传文件目录 `Dormitory_business/data/`、AI 的 `data/`（SQLite/检索索引）及日志目录为本地运行或构建产物，不列入源码结构树。其实际位置可由运行目录或环境变量调整。

仓库仅收录运行所需的源码、依赖清单、配置、脚本与本说明。报告、学习路线、设计材料、测试评估材料、虚拟环境、依赖目录、构建产物、日志和本地上传文件不随版本发布。
