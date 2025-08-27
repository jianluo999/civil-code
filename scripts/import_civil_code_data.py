#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
民法典数据导入脚本
将处理好的民法典数据导入到数据库中
"""

import json
import mysql.connector
from mysql.connector import Error
import os
from datetime import datetime
from typing import List, Dict

class CivilCodeImporter:
    """民法典数据导入器"""
    
    def __init__(self, host='localhost', port=3306, database='civil_code', 
                 username='root', password='root'):
        self.host = host
        self.port = port
        self.database = database
        self.username = username
        self.password = password
        self.connection = None
    
    def connect(self):
        """连接数据库"""
        try:
            self.connection = mysql.connector.connect(
                host=self.host,
                port=self.port,
                database=self.database,
                user=self.username,
                password=self.password,
                charset='utf8mb4',
                collation='utf8mb4_unicode_ci'
            )
            if self.connection.is_connected():
                print(f"成功连接到数据库 {self.database}")
                return True
        except Error as e:
            print(f"数据库连接失败: {e}")
            return False
    
    def disconnect(self):
        """断开数据库连接"""
        if self.connection and self.connection.is_connected():
            self.connection.close()
            print("数据库连接已关闭")
    
    def load_json_data(self, json_file: str) -> List[Dict]:
        """加载JSON数据"""
        try:
            with open(json_file, 'r', encoding='utf-8') as f:
                return json.load(f)
        except FileNotFoundError:
            print(f"错误: 找不到文件 {json_file}")
            return []
        except json.JSONDecodeError as e:
            print(f"JSON解析错误: {e}")
            return []
    
    def clear_existing_data(self):
        """清空现有法条数据"""
        try:
            cursor = self.connection.cursor()
            cursor.execute("DELETE FROM legal_articles WHERE article_number LIKE '第%条'")
            deleted_count = cursor.rowcount
            self.connection.commit()
            cursor.close()
            print(f"已清空 {deleted_count} 条现有法条数据")
            return True
        except Error as e:
            print(f"清空数据失败: {e}")
            return False
    
    def import_articles(self, articles: List[Dict]) -> bool:
        """导入法条数据"""
        if not articles:
            print("没有数据需要导入")
            return False
        
        try:
            cursor = self.connection.cursor()
            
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
                    
                    # 每100条提交一次
                    if i % 100 == 0:
                        self.connection.commit()
                        print(f"已导入 {i}/{len(articles)} 条法条")
                
                except Error as e:
                    print(f"导入第 {i} 条法条失败: {e}")
                    error_count += 1
                    continue
            
            # 最终提交
            self.connection.commit()
            cursor.close()
            
            print(f"导入完成: 成功 {success_count} 条，失败 {error_count} 条")
            return error_count == 0
        
        except Error as e:
            print(f"导入过程中出现错误: {e}")
            return False
    
    def verify_import(self) -> bool:
        """验证导入结果"""
        try:
            cursor = self.connection.cursor()
            
            # 统计总数
            cursor.execute("SELECT COUNT(*) FROM legal_articles WHERE article_number LIKE '第%条'")
            total_count = cursor.fetchone()[0]
            
            # 按分类统计
            cursor.execute("""
                SELECT category, COUNT(*) 
                FROM legal_articles 
                WHERE article_number LIKE '第%条'
                GROUP BY category
                ORDER BY COUNT(*) DESC
            """)
            category_stats = cursor.fetchall()
            
            # 按重要性统计
            cursor.execute("""
                SELECT importance_level, COUNT(*) 
                FROM legal_articles 
                WHERE article_number LIKE '第%条'
                GROUP BY importance_level
                ORDER BY importance_level
            """)
            importance_stats = cursor.fetchall()
            
            cursor.close()
            
            # 输出验证结果
            print(f"\n=== 导入验证结果 ===")
            print(f"总法条数: {total_count}")
            
            print(f"\n分类统计:")
            for category, count in category_stats:
                print(f"  {category}: {count} 条")
            
            print(f"\n重要性统计:")
            for level, count in importance_stats:
                print(f"  重要性 {level}: {count} 条")
            
            return total_count > 0
        
        except Error as e:
            print(f"验证导入结果失败: {e}")
            return False
    
    def create_indexes(self):
        """创建索引以提高查询性能"""
        indexes = [
            "CREATE INDEX IF NOT EXISTS idx_article_category ON legal_articles(category)",
            "CREATE INDEX IF NOT EXISTS idx_article_importance ON legal_articles(importance_level)",
            "CREATE INDEX IF NOT EXISTS idx_article_difficulty ON legal_articles(difficulty_level)",
            "CREATE INDEX IF NOT EXISTS idx_article_status ON legal_articles(status)",
            "CREATE INDEX IF NOT EXISTS idx_article_core ON legal_articles(is_core)",
            "CREATE INDEX IF NOT EXISTS idx_article_recommended ON legal_articles(is_recommended)"
        ]
        
        try:
            cursor = self.connection.cursor()
            for index_sql in indexes:
                cursor.execute(index_sql)
            self.connection.commit()
            cursor.close()
            print("索引创建完成")
        except Error as e:
            print(f"创建索引失败: {e}")

def main():
    """主函数"""
    # 配置数据库连接参数（根据docker-compose.yml配置）
    db_config = {
        'host': 'localhost',
        'port': 3307,                    # Docker映射端口
        'database': 'civil_code_game',   # Docker中的数据库名
        'username': 'civilcode',         # Docker中的用户名
        'password': 'civilcode123'       # Docker中的密码
    }
    
    json_file = 'scripts/output/civil_code_articles.json'
    
    # 检查JSON文件是否存在
    if not os.path.exists(json_file):
        print(f"错误: 找不到数据文件 {json_file}")
        print("请先运行 process_civil_code.py 生成数据文件")
        return
    
    # 创建导入器
    importer = CivilCodeImporter(**db_config)
    
    try:
        # 连接数据库
        if not importer.connect():
            return
        
        # 加载数据
        print("正在加载JSON数据...")
        articles = importer.load_json_data(json_file)
        if not articles:
            return
        
        print(f"成功加载 {len(articles)} 条法条数据")
        
        # 询问是否清空现有数据
        response = input("是否清空现有法条数据? (y/N): ").strip().lower()
        if response in ['y', 'yes']:
            importer.clear_existing_data()
        
        # 导入数据
        print("开始导入法条数据...")
        if importer.import_articles(articles):
            print("数据导入成功!")
            
            # 创建索引
            print("正在创建索引...")
            importer.create_indexes()
            
            # 验证导入结果
            importer.verify_import()
        else:
            print("数据导入失败!")
    
    except Exception as e:
        print(f"导入过程中出现错误: {e}")
        import traceback
        traceback.print_exc()
    
    finally:
        # 断开连接
        importer.disconnect()

if __name__ == "__main__":
    main()