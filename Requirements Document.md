 # 舌诊分析系统 Java 后端需求与架构文档

> 本文件为 Java 后端唯一权威需求文档；

## 1. 定位与目标
面向 Android 客户端与内部 Python AI 推理服务的业务中台，提供用户、舌象、健康报告、合规与监控等能力。
目标：MVP 快速上线 → 逐步增强可解释性与合规性 → 支撑多语言与扩展。

## 2. 技术栈与基础设施
- 语言/框架：Java 17+，Spring Boot 3.x，Spring Web，Spring Security（后续加入），Spring Data JPA
- 构建：Maven
- 存储：MySQL / PostgreSQL（可切换），MinIO / OSS
- 序列化：JSON（Jackson）
- 远程调用：RestTemplate / WebClient（初期）→ gRPC（扩展）
- 日志：SLF4J + Logback
- 文档：Springdoc OpenAPI / Swagger UI
- 认证：JWT（注册/登录/匿名试用模式）
- 部署：Docker 容器化（规划）
- 配置：application.yml 分环境（dev / prod）
- 安全：HTTPS（网关/Nginx），AES 对敏感字段加密（阶段 3）

### 2.1 开发架构（分层与依赖流向）
- 分层：Controller → Service → Repository；跨域依赖：Service → Client（AI 调用）/ Integration（对象存储）。
- 基础设施：Config（安全、Web、存储、Jackson）、Util（通用工具）、Enums（枚举常量）。
- 横切：Exception（统一异常/错误码）、Aspect（日志/耗时/限流，阶段 2/3）。
- 模型与传输：Entity（JPA 实体）与 DTO（入出参）解耦，Mapper（可选 MapStruct）负责转换。
- 安全：SecurityConfig + JwtTokenProvider，Controller 仅做参数校验与调度，不承载业务。

## 3. 功能模块与阶段
| 模块 | MVP | 增强 | 合规扩展 |
|------|-----|------|----------|
| 用户管理 | 注册/登录/JWT/匿名试用 | 角色/权限 | 加密存储/数据最小化 |
| 舌象管理 | 上传图片→存储 URL | 预签名上传/分片 | 文件名哈希脱敏 |
| AI 调用 | /ai/analyze 转发 | 可解释性热图 | 调用耗时指标 |
| 健康报告 | 基础体质结论 | PDF/分享 | 多语言模板 |
| 合规 | 免责声明接口 | 同意授权记录 | 审计追踪/加密 |
| 监控 | 简单日志 | 失败重试/熔断 | 指标上报/告警 |
| 国际化 | - | 英文 | 繁体 |

## 4. 目录结构建议
```
src/main/java/com/tcm/backend/
 ├─ controller/        # REST：UserController, TongueController, ReportController, AiController, ComplianceController
 ├─ service/           # 业务接口：UserService, TongueImageService, ReportService, AiGatewayService, PdfService, ConsentService
 ├─ service/impl/      # 实现类
 ├─ entity/            # JPA 实体：User, TongueImage, Report, AiCallLog, ConsentRecord
 ├─ repository/        # JPA Repository
 ├─ dto/               # 请求/响应 DTO：LoginRequest, UploadResultDTO, ReportDTO, AiResultDTO
 ├─ mapper/            # MapStruct（可选）
 ├─ config/            # SecurityConfig, WebConfig, MinioConfig, JacksonConfig
 ├─ client/            # AiRestClient / AiGrpcClient(扩展)
 ├─ integration/       # ObjectStorageService 封装
 ├─ util/              # AESUtil, IdGenerator, FileNameUtil
 ├─ exception/         # GlobalExceptionHandler, BusinessException
 ├─ aspect/            # 调用日志/耗时监控（阶段 2/3）
 └─ enums/             # BodyTypeEnum, ReportStatusEnum
resources/
 ├─ application.yml
 ├─ schema.sql
 ├─ data.sql
 └─ i18n/ (阶段 3)
```

## 5. 数据模型
| 表 | 说明 | 关键字段 |
|----|------|----------|
| user | 用户 | id, username, password_hash, role, status, created_at |
| tongue_image | 舌象图片 | id, user_id, object_url, original_name, hash, uploaded_at |
| report | 报告 | id, user_id, tongue_image_id, body_type, suggestions_json, ai_raw_json, heatmap_url, status, created_at |
| ai_call_log | AI 调用日志 | id, request_id, image_id, duration_ms, success, code, created_at |
| consent_record | 授权记录 | id, user_id, consent_type, version, accepted, accepted_at |
| audit_event(阶段3) | 审计 | id, user_id, action, resource_type, resource_id, ip, created_at |

索引：user(username unique)，tongue_image(user_id, uploaded_at)，report(user_id, created_at DESC)。

## 6. 主要接口（MVP）
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| POST | /api/auth/register | 注册 | 否 |
| POST | /api/auth/login | 登录 | 否 |
| POST | /api/auth/anonymous | 匿名试用 | 否 |
| POST | /api/tongue/upload | 上传舌象 | 是 |
| POST | /api/ai/analyze | 发起分析 | 是 |
| GET | /api/report/{id} | 报告详情 | 是 |
| GET | /api/report/list | 报告分页 | 是 |
| GET | /api/report/{id}/pdf | 导出 PDF（增强） | 是 |
| GET | /api/compliance/disclaimer | 免责声明 | 否 |
| POST | /api/compliance/consent | 记录同意 | 是 |
| GET | /api/monitor/ai/stats | AI 统计（后期） | 管理员 |

统一响应：{"code":0,"message":"OK","data":{}}
错误码：1000 参数 / 2000 认证 / 3000 业务 / 5000 系统。

## 7. AI 服务交互
请求：
```
POST /predict
{
  "image_url": "https://storage/xxx.jpg" | null,
  "image_base64": "..." | null,
  "request_id": "UUID",
  "options": { "explain": true }
}
```
响应：
```
{
  "body_type": "气虚",
  "confidence": 0.87,
  "heatmap_url": "https://storage/heat/xxx.png",
  "features": {"fissure_score":0.4,"toothmark_score":0.7},
  "suggestions": ["建议保持充足睡眠"],
  "model_version": "v1.0.0",
  "inference_ms": 132
}
```
失败：`{"error_code":"MODEL_TIMEOUT","message":"Inference timeout"}`
超时：5s（后续缩短），重试：0（增强可加）。

## 8. 业务流程（MVP）
1. 用户登录获取 JWT
2. 上传舌象 → 存对象存储 → 记录 tongue_image
3. 发起分析 → 调用 AI → 生成 report
4. 返回报告数据（同步或轮询）
5. 前端展示

## 9. 安全与合规
| 项 | MVP | 后续 |
|----|-----|------|
| 认证 | JWT HS256 | RSA/密钥轮换 |
| 密码 | BCrypt | Argon2 |
| 上传 | 大小≤5MB | MIME 深度校验/压缩 |
| 数据最小化 | 必需字段 | 字段脱敏等级 |
| 存储加密 | - | AES 列加密 |
| 审计 | - | audit_event |
| 频控 | 匿名限次 | IP+用户 Bucket4j |

CORS：白名单。 异常：GlobalExceptionHandler 统一格式。

## 10. 日志与监控
| 级别 | 内容 |
|------|------|
| INFO | 登录、生成报告 |
| WARN | AI 超时、存储失败 |
| ERROR | 系统异常 |
| Metrics | AI 耗时/失败率/报告数 |

后期：Micrometer + Prometheus + Grafana。

## 11. PDF 导出（增强）
- 模板：Freemarker/Thymeleaf → HTML → Flying Saucer/OpenPDF
- 内容：基本信息/体质/建议/热力图/时间/免责声明
- 缓存：report 增加 pdf_url 列

## 12. 国际化（阶段 3）
messages.properties：bodyType.qixu=气虚体质
建议文案使用码表映射。

## 13. 异常分类
- ValidationException
- AuthException
- BusinessException
- RemoteCallException
- StorageException

## 14. 代码规范
- Controller 只做校验+调用
- Service 保持事务边界
- DTO / Entity 分离
- 禁止在 Controller 写远程/存储细节
- 工具类无状态

## 15. 性能与扩展
- 初期 QPS < 50
- 分页：limit 20
- 直传：阶段 2 使用预签名 URL
- AI 降级：提示“稍后再试”

## 16. 开发优先级（MVP）
1. 用户注册/登录（JWT）
2. 舌象上传（MinIO 或本地）
3. AI 调用（RestTemplate）
4. 报告生成与查询
5. 免责声明接口
6. 全局异常 + 统一响应包装

增强：热力图、PDF、统计、限流、MapStruct。
合规：同意记录、AES、耗时 AOP、审计事件。

## 17. 关键类职责
| 类 | 说明 |
|----|------|
| UserController | 用户认证与匿名 |
| TongueController | 上传/列表 |
| AiController | 分析触发 |
| ReportController | 报告查询/PDF |
| ComplianceController | 免责声明/同意 |
| UserService | 用户逻辑 |
| TongueImageService | 图片元数据管理 |
| AiGatewayService | 调用 AI 服务 |
| ReportService | 组装报告 |
| ObjectStorageService | 存储封装 |
| PdfService | PDF 生成 |
| JwtTokenProvider | JWT 生成解析 |
| SecurityConfig | 安全配置 |
| GlobalExceptionHandler | 异常统一 |

## 18. 配置示例
```
server:
  port: 8080
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tongue?useSSL=false&characterEncoding=UTF-8
    username: root
    password: root
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
ai:
  base-url: http://localhost:9000
storage:
  type: minio
  endpoint: http://localhost:9001
  bucket: tongue-images
  access-key: xxx
  secret-key: yyy
jwt:
  secret: change-me
  expire-minutes: 120
```

## 19. 质量保障
- 单元测试：Service 核心逻辑
- 集成测试：Mock AI 调用
- 静态检查：可加 Checkstyle/Spotless
- 回滚：报告生成失败不残留无用记录

## 20. 风险与缓解
| 风险 | 缓解 |
|------|------|
| AI 超时 | 超时+友好降级 |
| 图片过大 | 限制+压缩 |
| 匿名滥用 | 频控+验证码（必要时） |
| 合规缺失 | 分阶段补齐授权/审计 |
| 模型不稳定 | 版本号+存 raw json |

## 21. 扩展挂钩
- gRPC：新增 AiGrpcClient
- 异步：Kafka/RabbitMQ 分析队列
- 报告版本化：report.version
- 多租户：预留 tenant_id

## 22. 完成标准（MVP）
- 注册/登录/匿名试用可用
- 上传舌象成功并入库
- AI 调用返回并生成报告
- 报告列表+详情查询
- 统一响应结构/错误处理
- 免责声明接口可访问

---

## 附录 A：精简速览
### 精简目录结构（无注释版）
```
src/main/java/com/tcm/backend/
 ├─ controller/
 ├─ service/
 ├─ service/impl/
 ├─ entity/
 ├─ repository/
 ├─ dto/
 ├─ mapper/
 ├─ config/
 ├─ client/
 ├─ integration/
 ├─ util/
 ├─ exception/
 ├─ aspect/
 └─ enums/
resources/
 ├─ application.yml
 ├─ schema.sql
 ├─ data.sql
 └─ i18n/
```

### 核心流程速览
上传 → AI 推理 → 报告生成 → 查询/展示。

### 最小完成标准速记
注册/登录、上传、分析、报告查询、免责声明、统一错误。


### minio启动代码
D:\minio\minio.exe server D:\minio\data\tongue-images
