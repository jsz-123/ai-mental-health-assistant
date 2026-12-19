# AI 心理健康咨询系统

基于 Spring AI 接入大模型的多轮心理疏导对话系统，支持流式回复、会话记忆与 JWT 鉴权。

## 技术栈

- 后端：Spring Boot、Spring AI（OpenAI 兼容接口）、Spring Security + JWT、MyBatis-Plus、MySQL
- 前端：Vue 3、Vite、Pinia、Element Plus、ECharts、fetch-event-source

## 目录结构

```
ai-springboot/   后端服务（Spring Boot）
ai-vue/          前端（Vue 3 + Vite）
```

## 本地运行

### 1. 后端

```bash
cd ai-springboot
# 复制配置模板并填写数据库密码与模型 API Key
cp src/main/resources/application.example.yml src/main/resources/application.yml
mvn spring-boot:run
```

前提：本地 MySQL 已创建数据库 `mental_health_assistant`（含对应表结构）。

### 2. 前端

```bash
cd ai-vue
npm install
npm run dev
```

## 配置说明

真实配置 `application.yml` 已被 `.gitignore` 忽略，仓库仅提供 `application.example.yml` 模板。
