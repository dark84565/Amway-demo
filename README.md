# Amway Demo

本專案提供「抽獎活動」相關 API，包含活動查詢、登入取得 Token、以及抽獎流程（含票券、名額、庫存控管）。

---

## 環境需求
- Docker / Docker Compose
- （可選）Java 21、Maven（若要在本機直接啟動）

---

## 服務啟動

### 使用 Docker Compose 啟動
```bash
docker compose up -d
```

## API 文件
- Swagger UI：http://localhost:8080/swagger-ui/index.html

### 認證方式（Bearer Token）
需先呼叫登入 API 取得 Token
- 在 Header 帶入：Authorization: Bearer
- 使用 Swagger UI 測試： 點右上角 Authorize 輸入 Token

## Table Schema
- src/main/resources/schema.sql
- src/main/resources/data.sql