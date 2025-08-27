#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
民法典数据处理脚本
将民法典.txt文件转换为JavaScript数据格式
"""

import re
import json
import jieba
from collections import Counter

class CivilCodeProcessor:
    def __init__(self, input_file='../民法典.txt'):
        self.input_file = input_file
        self.articles = []
        self.chapters = {}
        
    def extract_keywords(self, text, num_keywords=5):
        """提取关键词"""
        # 定义法律专业词汇
        legal_terms = {
            '民事主体', '民事权利', '民事义务', '民事行为', '民事责任', '法律行为',
            '自然人', '法人', '非法人组织', '监护人', '被监护人', '代理人',
            '人身权利', '财产权利', '合法权益', '法律保护', '公序良俗',
            '民事权利能力', '民事行为能力', '完全民事行为能力', '限制民事行为能力',
            '无民事行为能力', '成年人', '未成年人', '胎儿', '宣告失踪', '宣告死亡',
            '个体工商户', '农村承包经营户', '营利法人', '非营利法人', '特别法人',
            '物权', '债权', '知识产权', '人格权', '身份权', '继承权',
            '所有权', '用益物权', '担保物权', '占有', '共有', '相邻关系',
            '合同', '违约责任', '侵权责任', '无因管理', '不当得利',
            '婚姻', '家庭', '收养', '监护', '扶养', '赡养', '抚养',
            '诉讼时效', '除斥期间', '期间计算', '法定代表人', '清算'
        }
        
        # 使用jieba分词
        words = jieba.lcut(text)
        
        # 过滤词汇
        filtered_words = []
        for word in words:
            if len(word) >= 2 and word in legal_terms:
                filtered_words.append(word)
        
        # 统计词频
        word_count = Counter(filtered_words)
        
        # 返回最常见的关键词
        keywords = [word for word, count in word_count.most_common(num_keywords)]
        
        # 如果关键词不足，添加一些通用的法律词汇
        if len(keywords) < 3:
            common_legal_words = ['民事', '法律', '权利', '义务', '责任']
            for word in common_legal_words:
                if word not in keywords and word in text:
                    keywords.append(word)
                if len(keywords) >= 3:
                    break
        
        return keywords[:num_keywords]
    
    def parse_civil_code(self):
        """解析民法典文本"""
        try:
            with open(self.input_file, 'r', encoding='utf-8') as f:
                content = f.read()
        except FileNotFoundError:
            print(f"文件 {self.input_file} 不存在")
            return
        
        lines = content.split('\n')
        
        current_book = ""
        current_chapter = ""
        current_section = ""
        article_id = 1
        
        # 正则表达式模式
        book_pattern = r'^第[一二三四五六七八九十]+编\s+(.+)$'
        chapter_pattern = r'^第[一二三四五六七八九十百千万]+章\s+(.+)$'
        section_pattern = r'^第[一二三四五六七八九十百千万]+节\s+(.+)$'
        article_pattern = r'^第([一二三四五六七八九十百千万]+)条\s+(.+)$'
        
        for line in lines:
            line = line.strip()
            if not line:
                continue
            
            # 匹配编
            book_match = re.match(book_pattern, line)
            if book_match:
                current_book = f"第{self.chinese_to_number(book_match.group(0).split()[0][1:-1])}编 {book_match.group(1)}"
                continue
            
            # 匹配章
            chapter_match = re.match(chapter_pattern, line)
            if chapter_match:
                current_chapter = line
                continue
            
            # 匹配节
            section_match = re.match(section_pattern, line)
            if section_match:
                current_section = line
                continue
            
            # 匹配条文
            article_match = re.match(article_pattern, line)
            if article_match:
                article_number = article_match.group(1)
                article_content = article_match.group(2)
                
                # 处理多行条文内容
                full_content = article_content
                
                # 提取关键词
                keywords = self.extract_keywords(full_content)
                
                # 构建完整的章节信息
                full_chapter = current_book
                if current_chapter:
                    full_section = current_chapter
                    if current_section:
                        full_section = current_section
                else:
                    full_section = "基本规定"
                
                article = {
                    'id': article_id,
                    'chapter': full_chapter or "第一编 总则",
                    'section': full_section or "第一章 基本规定",
                    'number': f"第{self.chinese_to_arabic(article_number)}条",
                    'content': full_content,
                    'keywords': keywords
                }
                
                self.articles.append(article)
                article_id += 1
        
        print(f"成功解析 {len(self.articles)} 个法条")
    
    def chinese_to_number(self, chinese_num):
        """中文数字转阿拉伯数字（简化版）"""
        chinese_dict = {
            '一': 1, '二': 2, '三': 3, '四': 4, '五': 5,
            '六': 6, '七': 7, '八': 8, '九': 9, '十': 10
        }
        
        if chinese_num in chinese_dict:
            return chinese_dict[chinese_num]
        
        # 处理十几、几十等
        if '十' in chinese_num:
            if chinese_num.startswith('十'):
                return 10 + chinese_dict.get(chinese_num[1:], 0)
            elif chinese_num.endswith('十'):
                return chinese_dict.get(chinese_num[0], 0) * 10
            else:
                parts = chinese_num.split('十')
                return chinese_dict.get(parts[0], 0) * 10 + chinese_dict.get(parts[1], 0)
        
        return 1  # 默认返回1
    
    def chinese_to_arabic(self, chinese_num):
        """中文数字转阿拉伯数字（更完整的版本）"""
        chinese_dict = {
            '一': 1, '二': 2, '三': 3, '四': 4, '五': 5,
            '六': 6, '七': 7, '八': 8, '九': 9, '十': 10,
            '零': 0, '百': 100, '千': 1000, '万': 10000
        }
        
        # 简单的转换逻辑
        result = 0
        temp = 0
        
        for char in chinese_num:
            if char in ['一', '二', '三', '四', '五', '六', '七', '八', '九']:
                temp = chinese_dict[char]
            elif char == '十':
                if temp == 0:
                    temp = 1
                result += temp * 10
                temp = 0
            elif char == '百':
                result += temp * 100
                temp = 0
            elif char == '千':
                result += temp * 1000
                temp = 0
            elif char == '万':
                result = (result + temp) * 10000
                temp = 0
        
        result += temp
        return result if result > 0 else 1
    
    def generate_javascript_data(self, output_file='civil-code-data.js'):
        """生成JavaScript数据文件"""
        if not self.articles:
            print("没有解析到法条数据")
            return
        
        # 生成JavaScript代码
        js_content = f"""// 民法典数据 - 自动生成
// 生成时间: {self.get_current_time()}
// 法条总数: {len(self.articles)}

const CIVIL_CODE_DATA = {json.dumps(self.articles, ensure_ascii=False, indent=2)};

// 导出数据
if (typeof module !== 'undefined' && module.exports) {{
    module.exports = CIVIL_CODE_DATA;
}} else if (typeof window !== 'undefined') {{
    window.CIVIL_CODE_DATA = CIVIL_CODE_DATA;
}}
"""
        
        try:
            with open(output_file, 'w', encoding='utf-8') as f:
                f.write(js_content)
            print(f"JavaScript数据文件已生成: {output_file}")
        except Exception as e:
            print(f"生成JavaScript文件失败: {e}")
    
    def get_current_time(self):
        """获取当前时间"""
        from datetime import datetime
        return datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    
    def generate_statistics(self):
        """生成统计信息"""
        if not self.articles:
            return
        
        # 按章节统计
        chapter_stats = {}
        for article in self.articles:
            chapter = article['chapter']
            if chapter not in chapter_stats:
                chapter_stats[chapter] = 0
            chapter_stats[chapter] += 1
        
        print("\n=== 民法典法条统计 ===")
        print(f"总法条数: {len(self.articles)}")
        print("\n各编法条数量:")
        for chapter, count in chapter_stats.items():
            print(f"  {chapter}: {count}条")
        
        # 关键词统计
        all_keywords = []
        for article in self.articles:
            all_keywords.extend(article['keywords'])
        
        keyword_count = Counter(all_keywords)
        print(f"\n最常见的关键词:")
        for keyword, count in keyword_count.most_common(10):
            print(f"  {keyword}: {count}次")

def main():
    """主函数"""
    print("开始处理民法典数据...")
    
    processor = CivilCodeProcessor()
    processor.parse_civil_code()
    processor.generate_statistics()
    processor.generate_javascript_data()
    
    print("\n数据处理完成！")
    print("请将生成的 civil-code-data.js 文件复制到单机学习系统目录中。")

if __name__ == "__main__":
    main()