#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
直接导入民法典数据到数据库
"""

import json
import mysql.connector
from mysql.connector import Error
from datetime import datetime

def connect_db():
    """连接数据库"""
    try:
        connection = mysql.connector.connect(
            host='localhost',
            port=3307,
            database='civil_code_game',
            user='civilcode',
            password='civilcode123',
            charset='utf8mb4',
            collation='utf8mb4_unicode_ci'
        )
        return connection
    except Error as e:
        print(f"数据库连接失败: {e}")
        return None

def load_articles():
    """加载法条数据"""
    try:
        with open('scripts/output/civil_code_articles.json', 'r', encoding='utf-8') as f:
            return json.load(f)
    except Exception as e:
        print(f"加载数据失败: {e}")
        return []

def import_articles(connection, articles):
    """导入法条数据"""
    cursor = connection.cursor()
    
    # 清空现有数据
    print("清空现有数据...")
    cursor.execute("DELETE FROM legal_articles WHERE article_number LIKE '第%条'")
    print(f"删除了 {cursor.rowcount} 条现有数据")
    
    # 重置自增ID
    cursor.execute("ALTER TABLE legal_articles AUTO_INCREMENT = 1")
    
    # 准备插入语句
    insert_sql = """
    INSERT INTO legal_articles (
        article_number, title, content, category, chapter, section,
        keywords, explanation, importance_level, difficulty_level, usage_frequency,
        effective_date, status, view_count, citation_count, favorite_count,
        is_core, is_recommended, created_at, updated_at
    ) VALUES (
        %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s
    )
    """
    
    success_count = 0
    error_count = 0
    
    print(f"开始导入 {len(articles)} 条法条...")
    
    for i, article in enumerate(articles, 1):
        try:
            # 准备数据
            data = (
                article.get('article_number', ''),
                article.get('title', ''),
                article.get('content', ''),
                article.get('category', 'GENERAL_PROVISIONS'),
                article.get('chapter', ''),
                article.get('section', ''),
                json.dumps(article.get('keywords', []), ensure_ascii=False),
                article.get('explanation', ''),
                article.get('importance_level', 5),
                article.get('difficulty_level', 3),
                article.get('usage_frequency', 5),
                '2021-01-01',  # effective_date
                'EFFECTIVE',   # status
                0,             # view_count
                0,             # citation_count
                0,             # favorite_count
                article.get('importance_level', 5) >= 8,  # is_core
                article.get('importance_level', 5) >= 7,  # is_recommended
                datetime.now(),  # created_at
                datetime.now()   # updated_at
            )
            
            cursor.execute(insert_sql, data)
            success_count += 1
            
            # 每100条显示进度
            if i % 100 == 0:
                print(f"已导入 {i}/{len(articles)} 条法条")
        
        except Error as e:
            print(f"导入第 {i} 条法条失败: {article.get('article_number', 'Unknown')} - {e}")
            error_count += 1
            continue
    
    # 提交事务
    connection.commit()
    cursor.close()
    
    print(f"\n导入完成:")
    print(f"  成功: {success_count} 条")
    print(f"  失败: {error_count} 条")
    
    return success_count, error_count

def verify_import(connection):
    """验证导入结果"""
    cursor = connection.cursor()
    
    # 统计总数
    cursor.execute("SELECT COUNT(*) FROM legal_articles")
    total_count = cursor.fetchone()[0]
    
    # 按分类统计
    cursor.execute("""
        SELECT category, COUNT(*) 
        FROM legal_articles 
        GROUP BY category
        ORDER BY COUNT(*) DESC
    """)
    category_stats = cursor.fetchall()
    
    # 查看前5条数据
    cursor.execute("""
        SELECT article_number, title, category, importance_level
        FROM legal_articles 
        ORDER BY id 
        LIMIT 5
    """)
    sample_data = cursor.fetchall()
    
    cursor.close()
    
    print(f"\n=== 验证结果 ===")
    print(f"总法条数: {total_count}")
    
    print(f"\n分类统计:")
    for category, count in category_stats:
        print(f"  {category}: {count} 条")
    
    print(f"\n前5条数据:")
    for row in sample_data:
        print(f"  {row[0]} - {row[1][:30]}... (分类: {row[2]}, 重要性: {row[3]})")
    
    return total_count > 0

def main():
    """主函数"""
    print("🚀 开始直接导入民法典数据...")
    
    # 连接数据库
    connection = connect_db()
    if not connection:
        return
    
    try:
        # 加载数据
        articles = load_articles()
        if not articles:
            print("❌ 没有找到数据文件")
            return
        
        # 导入数据
        success_count, error_count = import_articles(connection, articles)
        
        if success_count > 0:
            # 验证导入
            if verify_import(connection):
                print("\n🎉 数据导入成功！")
            else:
                print("\n❌ 数据验证失败")
        else:
            print("\n❌ 数据导入失败")
    
    except Exception as e:
        print(f"❌ 导入过程中出现错误: {e}")
        import traceback
        traceback.print_exc()
    
    finally:
        if connection.is_connected():
            connection.close()
            print("数据库连接已关闭")

if __name__ == "__main__":
    main()