from sqlalchemy.orm import Session
from sqlalchemy import desc
from typing import List, Optional
import random
from ..models.news import News
from ..schemas.news import NewsCreate


def _sort_with_no_image_first(news_list: List[News]) -> List[News]:
    """将无图片的新闻排在前面，有图片的排在后面"""
    no_image = [n for n in news_list if not n.cover_image]
    with_image = [n for n in news_list if n.cover_image]
    return no_image + with_image


def get_news_list(
    db: Session,
    page: int = 1,
    page_size: int = 20,
    category: Optional[str] = None
) -> tuple[List[News], int]:
    query = db.query(News).filter(News.is_published == 1)

    if category:
        query = query.filter(News.category == category)

    total = query.count()

    offset = (page - 1) * page_size
    news_list = query.order_by(desc(News.id)).offset(offset).limit(page_size).all()

    # 无图片的新闻排在前面
    news_list = _sort_with_no_image_first(news_list)

    return news_list, total


def get_random_news(db: Session, count: int = 20, category: Optional[str] = None) -> List[News]:
    """获取最近50条新闻中随机抽取的列表，用于上拉刷新"""
    base_query = db.query(News).filter(News.is_published == 1)

    if category:
        base_query = base_query.filter(News.category == category)

    # 获取最近的50条数据
    recent_news = base_query.order_by(desc(News.id)).limit(50).all()

    total = len(recent_news)

    if total <= count:
        return recent_news

    # 从最近的50条中随机选择count条
    random_news = random.sample(recent_news, min(count, total))

    # 无图片的新闻排在前面
    return _sort_with_no_image_first(random_news)


def get_news_after_id(
    db: Session,
    last_id: int,
    page_size: int = 20,
    category: Optional[str] = None
) -> tuple[List[News], bool]:
    """根据最后一条新闻的ID获取更多新闻，用于下拉加载更多"""
    query = db.query(News).filter(
        News.is_published == 1,
        News.id < last_id
    )

    if category:
        query = query.filter(News.category == category)

    news_list = query.order_by(desc(News.id)).limit(page_size + 1).all()

    # 无图片的新闻排在前面
    news_list = _sort_with_no_image_first(news_list)

    has_more = len(news_list) > page_size
    if has_more:
        news_list = news_list[:page_size]

    return news_list, has_more


def get_news_by_id(db: Session, news_id: int) -> Optional[News]:
    return db.query(News).filter(News.id == news_id, News.is_published == 1).first()


def create_news(db: Session, news: NewsCreate) -> News:
    db_news = News(**news.model_dump())
    db.add(db_news)
    db.commit()
    db.refresh(db_news)
    return db_news


def increment_view_count(db: Session, news_id: int) -> None:
    news = get_news_by_id(db, news_id)
    if news:
        news.view_count += 1
        db.commit()


def increment_like_count(db: Session, news_id: int) -> None:
    news = get_news_by_id(db, news_id)
    if news:
        news.like_count += 1
        db.commit()
