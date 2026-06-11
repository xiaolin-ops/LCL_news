from pydantic import BaseModel, Field
from datetime import datetime
from typing import Optional, List


class NewsBase(BaseModel):
    title: str = Field(..., max_length=255, description="标题")
    content: str = Field(..., description="内容")
    summary: Optional[str] = Field(None, max_length=500, description="摘要")
    cover_image: Optional[str] = Field(None, max_length=500, description="封面图片URL")
    source: Optional[str] = Field(None, max_length=100, description="新闻来源")
    author: Optional[str] = Field(None, max_length=100, description="作者")
    category: str = Field("other", description="分类")


class NewsCreate(NewsBase):
    pass


class NewsDetailResponse(NewsBase):
    """新闻详情响应，包含完整字段"""
    id: int
    view_count: int = 0
    like_count: int = 0
    comment_count: int = 0
    is_featured: int = 0
    created_at: datetime

    class Config:
        from_attributes = True


class NewsBriefResponse(BaseModel):
    """新闻简要响应，只包含列表展示需要的字段"""
    id: int
    title: str
    category: str
    source: Optional[str] = None
    view_count: int = 0
    like_count: int = 0
    published_at: Optional[datetime] = None
    cover_image: Optional[str] = None

    class Config:
        from_attributes = True


class NewsListResponse(BaseModel):
    code: int = 200
    message: str = "获取成功"
    data: List[NewsBriefResponse]
    total: int = 0
    page: int = 1
    page_size: int = 20


class RefreshResponse(BaseModel):
    code: int = 200
    message: str = "刷新成功"
    data: List[NewsBriefResponse]


class LoadMoreResponse(BaseModel):
    code: int = 200
    message: str = "加载成功"
    data: List[NewsBriefResponse]
    has_more: bool = True
