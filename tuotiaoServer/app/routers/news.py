from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session
from typing import Optional
from datetime import datetime
from ..database import get_db
from ..schemas.news import (
    NewsBriefResponse, NewsDetailResponse, NewsListResponse, RefreshResponse, LoadMoreResponse
)
from ..crud.news import (
    get_news_list, get_random_news, get_news_after_id, get_news_by_id,
    increment_view_count
)

router = APIRouter(prefix="/api/news", tags=["新闻"])


def format_published_at(published_at: datetime) -> str:
    """格式化发布时间显示"""
    if not published_at:
        return ""

    now = datetime.now()
    diff = now - published_at
    total_seconds = diff.total_seconds()

    if total_seconds < 0:
        return ""

    if total_seconds < 86400:
        hours = int(total_seconds // 3600)
        if hours <= 0:
            return "刚刚"
        return f"{hours}小时内"

    days = int(total_seconds // 86400)
    if days <= 3:
        return f"{days}天前"

    if published_at.year == now.year:
        return f"{published_at.month}月{published_at.day}日"

    return f"{published_at.year}年{published_at.month}月{published_at.day}日"


def build_brief_response(news) -> NewsBriefResponse:
    """构建新闻简要响应，包含格式化的时间"""
    response = NewsBriefResponse.model_validate(news)
    response.published_at = format_published_at(news.published_at)
    return response


@router.get("", response_model=NewsListResponse)
def get_news(
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    category: Optional[str] = Query(None, description="新闻分类"),
    db: Session = Depends(get_db)
):
    """
    获取新闻列表（分页）

    - page: 页码，从1开始
    - page_size: 每页数量，默认20条
    - category: 可选，按分类筛选
    """
    news_list, total = get_news_list(db, page, page_size, category)

    return NewsListResponse(
        code=200,
        message="获取成功",
        data=[build_brief_response(news) for news in news_list],
        total=total,
        page=page,
        page_size=page_size
    )


@router.get("/refresh", response_model=RefreshResponse)
def refresh_news(
    page_size: int = Query(20, ge=1, le=100, description="刷新数量"),
    category: Optional[str] = Query(None, description="新闻分类"),
    db: Session = Depends(get_db)
):
    """
    上拉刷新 - 获取随机新闻

    每次刷新返回不同（随机）的新闻列表，用于下拉刷新场景
    """
    news_list = get_random_news(db, page_size, category)

    return RefreshResponse(
        code=200,
        message="刷新成功",
        data=[build_brief_response(news) for news in news_list]
    )


@router.get("/load-more", response_model=LoadMoreResponse)
def load_more_news(
    last_id: int = Query(..., description="最后一条新闻的ID"),
    page_size: int = Query(20, ge=1, le=100, description="加载数量"),
    category: Optional[str] = Query(None, description="新闻分类"),
    db: Session = Depends(get_db)
):
    """
    下拉加载更多 - 根据last_id获取更多新闻

    用于无限滚动加载更多内容
    """
    news_list, has_more = get_news_after_id(db, last_id, page_size, category)

    return LoadMoreResponse(
        code=200,
        message="加载成功",
        data=[build_brief_response(news) for news in news_list],
        has_more=has_more
    )


@router.get("/{news_id}", response_model=NewsDetailResponse)
def get_single_news(
    news_id: int,
    db: Session = Depends(get_db)
):
    """
    获取单条新闻详情

    - news_id: 新闻ID
    """
    news = get_news_by_id(db, news_id)
    if not news:
        return NewsDetailResponse(
            id=0,
            title="",
            content="",
            category="other"
        )

    increment_view_count(db, news_id)

    return NewsDetailResponse.model_validate(news)
