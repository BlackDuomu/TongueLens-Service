以下为从零到 MVP 的建议开发流程与顺序（严格围绕文档第 16、22 节）：


## 项目初始化
- 创建 Spring Boot 3 + Java 17 的 Maven 工程。
- 按文档落地目录骨架到 `src/main/java/com/tcm/backend/*`。
- 加入依赖：web, validation, jpa, mysql/postgresql 驱动, security, springdoc-openapi, lombok, jackson, minio, jjwt。
- 编写 `application.yml`（dev）。


## 基础设施与统一返回
- 实现 GlobalExceptionHandler、错误码枚举与统一响应 ApiResponse。
- 配置 WebConfig、JacksonConfig。
- 预置 CORS 白名单与日志框架。


## 数据层建模
- 落地实体与仓库：User、TongueImage、Report、AiCallLog、ConsentRecord。
- 补齐关联与索引。
- 准备 `schema.sql`、`data.sql`。
- JPA 基本 CRUD 自检。


## 安全与 JWT
- 实现 SecurityConfig、JwtTokenProvider、BCrypt。
- 放行 `/api/auth/*` 与 `/api/compliance/disclaimer`。
- 其余路径要求认证。
- 集成方法参数拿当前用户。


## 用户模块（优先级 1）
- 编写 DTO、UserService、UserController，完成注册、登录、匿名试用，返回 JWT。
- 覆盖核心单测（注册去重、密码匹配、匿名限次策略预留）。


## 对象存储集成（优先级 2 的前置）
- 实现 MinioConfig 与 ObjectStorageService（可先提供本地存储适配器）。
- 创建桶与健康检查。
- 封装上传、获取 URL、删除。


## 舌象上传（优先级 2）
- 实现 TongueImageService、TongueController 的 `/api/tongue/upload`。
- 校验大小与 MIME，生成文件名哈希，上传存储，记录 tongue_image。
- 返回 URL 与元数据。


## AI 调用（优先级 3）
- 实现 AiRestClient（WebClient 或 RestTemplate，超时 5s）、AiGatewayService。
- 定义请求/响应 DTO。
- 失败映射为 RemoteCallException，记录 AiCallLog。
- 按文档请求\响应契约完成联调开关与重试策略占位。


## 报告生成与查询（优先级 4）
- 实现 ReportService：调用 AI、落 report（含 `ai_raw_json`、`heatmap_url`、`body_type`、`suggestions_json`），保证事务回滚。
- ReportController 提供详情与分页列表。
- 完善领域校验与降级提示。


## 合规接口（优先级 5）
- 实现 ComplianceController 的免责声明查询与 ConsentService 的同意记录。
- 明确版本与时间戳。


## 文档与监控
- 集成 Swagger UI。
- 在登录、上传、生成报告等关键路径打 INFO，AI 超时或存储失败打 WARN，异常打 ERROR。
- 预留 Metrics 埋点接口名与耗时。


## 测试与质量保障
- 编写 Service 单测（用户、存储、报告装配）。
- 使用 MockWebServer/WireMock 模拟 AI。
- 准备集成测试链路“注册→上传→分析→查询”。
- 静态检查与简单风格校验。
- 验证失败回滚不留脏数据。


## 运行与交付
- Docker 启动数据库与 MinIO。
- `mvn spring-boot:run` 本地联调。
- 准备 `Dockerfile` 与 `compose`（可后置到部署阶段）。


## 验收
- 按第 22 节逐项验收：注册/登录/匿名、上传入库、AI 返回并生成报告、列表+详情、统一响应格式、免责声明可访问。


## 后续增强顺序
- 热力图与统计。
- PDF 导出。
- 失败重试/熔断。
- 限流（Bucket4j）。
- MapStruct。
- AES 列加密。
- 审计事件。
- 国际化与多语言模板。
- gRPC 与异步化。


## 建议 Git 流程
- master 受保护。
- 按模块拆 `feature/*` 分支。
- 小步提交与 PR 评审。
- 合入前通过单测与集成测试。
