from sqlalchemy import Column, Integer, String, Text, DateTime
from datetime import datetime
from ..database import Base


class News(Base):
    __tablename__ = "news"

    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    title = Column(String(255), nullable=False, index=True)
    content = Column(Text, nullable=False)
    summary = Column(String(500), nullable=True)
    cover_image = Column(String(500), nullable=True)  # 封面图片URL
    source = Column(String(100), nullable=True)  # 新闻来源
    author = Column(String(100), nullable=True)  # 作者
    category = Column(String(50), default="other", index=True)  # 分类
    view_count = Column(Integer, default=0)  # 阅读数
    like_count = Column(Integer, default=0)  # 点赞数
    comment_count = Column(Integer, default=0)  # 评论数
    is_featured = Column(Integer, default=0)  # 是否精选
    is_published = Column(Integer, default=1)  # 是否发布
    published_at = Column(DateTime, default=datetime.utcnow, index=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    def __repr__(self):
        return f"<News {self.title}>"
