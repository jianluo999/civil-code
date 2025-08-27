#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
民法典数据处理脚本
系统地解析民法典.txt文件，提取法条信息并生成数据库插入SQL
"""

import re
import json
import os
from datetime import datetime
from typing import List, Dict, Optional, Tuple

class CivilCodeProcessor:
    """民法典处理器"""
    
    def __init__(self, input_file: str = "民法典.txt"):
        self.input_file = input_file
        self.articles = []
        self.current_category = None
        self.current_chapter = None
        self.current_section = None
        
        # 民法典编章映射
        self.category_mapping = {
            "第一编": "GENERAL_PROVISIONS",
            "第二编": "PROPERTY_RIGHTS", 
            "第三编": "CONTRACTS",
            "第四编": "PERSONALITY_RIGHTS",
            "第五编": "MARRIAGE_FAMILY",
            "第六编": "INHERITANCE",
            "第七编": "TORT_LIABILITY"
        }
        
        # 章节关键词映射
        self.chapter_keywords = {
            "基本规定": ["基本原则", "民事权利", "民事义务"],
            "自然人": ["民事权利能力", "民事行为能力", "监护", "失踪", "死亡"],
            "法人": ["营利法人", "非营利法人", "特别法人"],
            "物权": ["所有权", "用益物权", "担保物权", "占有"],
            "合同": ["合同订立", "合同履行", "违约责任"],
            "人格权": ["生命权", "身体权", "健康权", "姓名权", "肖像权", "名誉权", "隐私权"],
            "婚姻家庭": ["结婚", "离婚", "家庭关系", "收养"],
            "继承": ["法定继承", "遗嘱继承", "遗产处理"],
            "侵权责任": ["侵权行为", "责任承担", "损害赔偿"]
        }
    
    def read_file(self) -> str:
        """读取民法典文件"""
        try:
            with open(self.input_file, 'r', encoding='utf-8') as f:
                return f.read()
        except FileNotFoundError:
            print(f"错误: 找不到文件 {self.input_file}")
            return ""
        except Exception as e:
            print(f"读取文件时出错: {e}")
            return ""
    
    def extract_articles(self, content: str) -> List[Dict]:
        """提取法条信息"""
        lines = content.split('\n')
        articles = []
        current_article = None
        
        for line in lines:
            line = line.strip()
            if not line:
                continue
            
            # 检测编章节
            if self._is_category_line(line):
                self.current_category = self._extract_category(line)
                continue
            elif self._is_chapter_line(line):
                self.current_chapter = self._extract_chapter(line)
                continue
            elif self._is_section_line(line):
                self.current_section = self._extract_section(line)
                continue
            
            # 检测法条编号
            article_match = re.match(r'^第([一二三四五六七八九十百千万\d]+)条\s*(.*)', line)
            if article_match:
                # 保存上一条法条
                if current_article:
                    articles.append(current_article)
                
                # 开始新法条
                article_number = article_match.group(1)
                title_content = article_match.group(2).strip()
                
                current_article = {
                    'article_number': f"第{article_number}条",
                    'title': self._extract_title(title_content),
                    'content': title_content,
                    'category': self.current_category,
                    'chapter': self.current_chapter,
                    'section': self.current_section,
                    'keywords': self._extract_keywords(title_content),
                    'explanation': self._generate_explanation(title_content),
                    'importance_level': self._calculate_importance(title_content),
                    'difficulty_level': self._calculate_difficulty(title_content),
                    'usage_frequency': self._estimate_usage_frequency(title_content)
                }
            elif current_article and line:
                # 继续当前法条内容
                current_article['content'] += ' ' + line
                # 更新关键词
                current_article['keywords'].extend(self._extract_keywords(line))
                current_article['keywords'] = list(set(current_article['keywords']))  # 去重
        
        # 保存最后一条法条
        if current_article:
            articles.append(current_article)
        
        return articles
    
    def _is_category_line(self, line: str) -> bool:
        """判断是否为编的标题行"""
        return re.match(r'^第[一二三四五六七]编\s+', line) is not None
    
    def _is_chapter_line(self, line: str) -> bool:
        """判断是否为章的标题行"""
        return re.match(r'^\s*第[一二三四五六七八九十百千万\d]+章\s+', line) is not None
    
    def _is_section_line(self, line: str) -> bool:
        """判断是否为节的标题行"""
        return re.match(r'^\s*第[一二三四五六七八九十\d]+节\s+', line) is not None
    
    def _extract_category(self, line: str) -> str:
        """提取编信息"""
        match = re.match(r'^(第[一二三四五六七]编)\s+(.+)', line)
        if match:
            category_num = match.group(1)
            return self.category_mapping.get(category_num, "GENERAL_PROVISIONS")
        return "GENERAL_PROVISIONS"
    
    def _extract_chapter(self, line: str) -> str:
        """提取章信息"""
        match = re.match(r'^\s*(第[一二三四五六七八九十百千万\d]+章)\s+(.+)', line)
        if match:
            return f"{match.group(1)} {match.group(2)}"
        return None
    
    def _extract_section(self, line: str) -> str:
        """提取节信息"""
        match = re.match(r'^\s*(第[一二三四五六七八九十\d]+节)\s+(.+)', line)
        if match:
            return f"{match.group(1)} {match.group(2)}"
        return None
    
    def _extract_title(self, content: str) -> str:
        """提取法条标题"""
        # 取内容的前50个字符作为标题
        title = content[:50]
        if len(content) > 50:
            title += "..."
        return title
    
    def _extract_keywords(self, content: str) -> List[str]:
        """提取关键词"""
        keywords = []
        
        # 基于内容的关键词提取
        legal_terms = [
            "民事权利", "民事义务", "民事行为", "法律行为", "民事责任",
            "自然人", "法人", "监护", "代理", "诉讼时效",
            "物权", "所有权", "用益物权", "担保物权", "抵押权", "质权",
            "合同", "违约", "损害赔偿", "不可抗力",
            "人格权", "生命权", "健康权", "姓名权", "肖像权", "名誉权", "隐私权",
            "婚姻", "家庭", "收养", "继承", "遗嘱", "遗产",
            "侵权", "过错", "无过错", "公平责任"
        ]
        
        for term in legal_terms:
            if term in content:
                keywords.append(term)
        
        # 基于章节的关键词
        if self.current_chapter:
            for chapter_key, chapter_keywords in self.chapter_keywords.items():
                if chapter_key in self.current_chapter:
                    keywords.extend(chapter_keywords)
        
        return list(set(keywords))  # 去重
    
    def _generate_explanation(self, content: str) -> str:
        """生成法条解释"""
        # 简单的解释生成逻辑
        if "应当" in content:
            return "本条规定了相关主体的义务性规定，具有强制性。"
        elif "可以" in content:
            return "本条规定了相关主体的权利性规定，具有选择性。"
        elif "不得" in content or "禁止" in content:
            return "本条规定了禁止性规定，违反将承担相应法律责任。"
        else:
            return "本条为一般性规定，明确了相关法律关系和行为规范。"
    
    def _calculate_importance(self, content: str) -> int:
        """计算重要程度（1-10分）"""
        score = 5  # 基础分
        
        # 基于关键词调整重要性
        high_importance_keywords = ["基本原则", "民事权利", "民事义务", "法律责任", "损害赔偿"]
        medium_importance_keywords = ["应当", "不得", "禁止", "违法"]
        
        for keyword in high_importance_keywords:
            if keyword in content:
                score += 2
        
        for keyword in medium_importance_keywords:
            if keyword in content:
                score += 1
        
        return min(score, 10)
    
    def _calculate_difficulty(self, content: str) -> int:
        """计算理解难度（1-10分）"""
        score = 3  # 基础分
        
        # 基于内容长度和复杂度
        if len(content) > 200:
            score += 2
        elif len(content) > 100:
            score += 1
        
        # 基于法律术语密度
        complex_terms = ["但是", "除外", "依照", "参照", "连带", "追偿"]
        for term in complex_terms:
            if term in content:
                score += 1
        
        return min(score, 10)
    
    def _estimate_usage_frequency(self, content: str) -> int:
        """估算使用频率（1-10分）"""
        score = 5  # 基础分
        
        # 基于条文类型
        if any(keyword in content for keyword in ["基本", "一般", "原则"]):
            score += 3
        elif any(keyword in content for keyword in ["合同", "物权", "侵权"]):
            score += 2
        elif any(keyword in content for keyword in ["特殊", "例外", "但是"]):
            score -= 1
        
        return max(1, min(score, 10))
    
    def generate_sql(self, articles: List[Dict]) -> str:
        """生成SQL插入语句"""
        sql_statements = []
        
        # 添加表头注释
        sql_statements.append("-- 民法典法条数据插入SQL")
        sql_statements.append(f"-- 生成时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        sql_statements.append(f"-- 总条数: {len(articles)}")
        sql_statements.append("")
        
        # 清空现有数据（可选）
        sql_statements.append("-- 清空现有法条数据（可选）")
        sql_statements.append("-- DELETE FROM legal_articles WHERE article_number LIKE '第%条';")
        sql_statements.append("")
        
        for i, article in enumerate(articles, 1):
            # 处理特殊字符
            content = article['content'].replace("'", "''")
            title = article.get('title', '').replace("'", "''")
            explanation = article.get('explanation', '').replace("'", "''")
            
            # 构建SQL语句
            sql = f"""INSERT INTO legal_articles (
    article_number, title, content, category, chapter, section,
    keywords, explanation, importance_level, difficulty_level, usage_frequency,
    effective_date, status, view_count, citation_count, favorite_count,
    is_core, is_recommended, created_at, updated_at
) VALUES (
    '{article['article_number']}',
    '{title}',
    '{content}',
    '{article.get('category', 'GENERAL_PROVISIONS')}',
    '{article.get('chapter', '') or ''}',
    '{article.get('section', '') or ''}',
    '{json.dumps(article.get('keywords', []), ensure_ascii=False)}',
    '{explanation}',
    {article.get('importance_level', 5)},
    {article.get('difficulty_level', 3)},
    {article.get('usage_frequency', 5)},
    '2021-01-01',
    'EFFECTIVE',
    0,
    0,
    0,
    {str(article.get('importance_level', 5) >= 8).lower()},
    {str(article.get('importance_level', 5) >= 7).lower()},
    NOW(),
    NOW()
);"""
            
            sql_statements.append(sql)
            sql_statements.append("")
            
            # 每100条添加一个进度注释
            if i % 100 == 0:
                sql_statements.append(f"-- 已处理 {i}/{len(articles)} 条法条")
                sql_statements.append("")
        
        return '\n'.join(sql_statements)
    
    def generate_json_data(self, articles: List[Dict]) -> str:
        """生成JSON格式的数据"""
        return json.dumps(articles, ensure_ascii=False, indent=2)
    
    def process(self) -> Tuple[List[Dict], str, str]:
        """主处理流程"""
        print("开始处理民法典文件...")
        
        # 读取文件
        content = self.read_file()
        if not content:
            return [], "", ""
        
        print(f"文件读取成功，共 {len(content)} 个字符")
        
        # 提取法条
        articles = self.extract_articles(content)
        print(f"成功提取 {len(articles)} 条法条")
        
        # 生成SQL
        sql_content = self.generate_sql(articles)
        print("SQL语句生成完成")
        
        # 生成JSON
        json_content = self.generate_json_data(articles)
        print("JSON数据生成完成")
        
        return articles, sql_content, json_content
    
    def save_results(self, sql_content: str, json_content: str):
        """保存处理结果"""
        # 创建输出目录
        output_dir = "scripts/output"
        os.makedirs(output_dir, exist_ok=True)
        
        # 保存SQL文件
        sql_file = os.path.join(output_dir, "civil_code_articles.sql")
        with open(sql_file, 'w', encoding='utf-8') as f:
            f.write(sql_content)
        print(f"SQL文件已保存: {sql_file}")
        
        # 保存JSON文件
        json_file = os.path.join(output_dir, "civil_code_articles.json")
        with open(json_file, 'w', encoding='utf-8') as f:
            f.write(json_content)
        print(f"JSON文件已保存: {json_file}")
        
        # 生成统计报告
        self.generate_report(json_content, output_dir)
    
    def generate_report(self, json_content: str, output_dir: str):
        """生成处理报告"""
        articles = json.loads(json_content)
        
        # 统计信息
        total_articles = len(articles)
        category_stats = {}
        importance_stats = {}
        difficulty_stats = {}
        
        for article in articles:
            # 分类统计
            category = article.get('category', 'UNKNOWN')
            category_stats[category] = category_stats.get(category, 0) + 1
            
            # 重要性统计
            importance = article.get('importance_level', 5)
            importance_stats[importance] = importance_stats.get(importance, 0) + 1
            
            # 难度统计
            difficulty = article.get('difficulty_level', 3)
            difficulty_stats[difficulty] = difficulty_stats.get(difficulty, 0) + 1
        
        # 生成报告
        report = f"""民法典数据处理报告
生成时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}

=== 总体统计 ===
总法条数: {total_articles}

=== 分类统计 ===
"""
        
        for category, count in sorted(category_stats.items()):
            percentage = (count / total_articles) * 100
            report += f"{category}: {count} 条 ({percentage:.1f}%)\n"
        
        report += "\n=== 重要性分布 ===\n"
        for level in sorted(importance_stats.keys()):
            count = importance_stats[level]
            percentage = (count / total_articles) * 100
            report += f"重要性 {level}: {count} 条 ({percentage:.1f}%)\n"
        
        report += "\n=== 难度分布 ===\n"
        for level in sorted(difficulty_stats.keys()):
            count = difficulty_stats[level]
            percentage = (count / total_articles) * 100
            report += f"难度 {level}: {count} 条 ({percentage:.1f}%)\n"
        
        # 保存报告
        report_file = os.path.join(output_dir, "processing_report.txt")
        with open(report_file, 'w', encoding='utf-8') as f:
            f.write(report)
        print(f"处理报告已保存: {report_file}")

def main():
    """主函数"""
    processor = CivilCodeProcessor()
    
    try:
        # 处理数据
        articles, sql_content, json_content = processor.process()
        
        if articles:
            # 保存结果
            processor.save_results(sql_content, json_content)
            print(f"\n处理完成！共处理 {len(articles)} 条法条")
            print("输出文件:")
            print("- scripts/output/civil_code_articles.sql")
            print("- scripts/output/civil_code_articles.json") 
            print("- scripts/output/processing_report.txt")
        else:
            print("未能提取到法条数据，请检查输入文件格式")
    
    except Exception as e:
        print(f"处理过程中出现错误: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    main()