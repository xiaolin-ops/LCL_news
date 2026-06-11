# FastAPI News App Backend

一个基于 FastAPI 和 MySQL 的新闻应用后端服务。

## 功能特性

- 新闻列表获取（上拉刷新和下拉加载更多）
- 分页和随机排序

## 技术栈

- **框架**: FastAPI
- **数据库**: MySQL
- **ORM**: SQLAlchemy

## 项目结构

```
.
├── app/
│   ├── __init__.py
│   ├── main.py              # 应用入口
│   ├── config.py            # 配置管理
│   ├── database.py          # 数据库连接
│   ├── models/              # 数据库模型
│   │   ├── __init__.py
│   │   └── news.py
│   ├── schemas/             # Pydantic 模型
│   │   ├── __init__.py
│   │   └── news.py
│   ├── crud/                # CRUD 操作
│   │   ├── __init__.py
│   │   └── news.py
│   └── routers/             # API 路由
│       ├── __init__.py
│       └── news.py
├── scripts/
│   └── mock_news.sql          # 数据mock的SQL代码
├── requirements.txt
└── README.md
```

## 安装

1. 安装依赖:
```bash
pip install -r requirements.txt
```
2. 配置 MySQL 数据库连接 
# 修改响应的 用户名:密码@主机:端口/数据库名
```bash
DATABASE_URL=mysql+pymysql://root:password@localhost:3306/newsapp
```
3. 初始化数据库:

创建newsapp数据库
然后运行mock_news.sql文件

4. 启动服务:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

## API 文档

启动服务后访问:
- Swagger UI: http://localhost:8000/docs
- ReDoc: http://localhost:8000/redoc

## API 接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/news` | 获取新闻列表 |
| GET | `/api/news/refresh` | 上拉刷新（随机20条） |
| GET | `/api/news/load-more` | 下拉加载更多 |

## 请求示例

GET /api/news?page=1&page_size=20  
GET /api/news/refresh?page_size=20  
GET /api/news/load-more?last_id=100&page_size=20  
```
