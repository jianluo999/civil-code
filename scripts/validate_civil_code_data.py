#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
民法典数据验证脚本
验证生成的数据质量和完整性
"""

import json
import re
from collections import Counter
from typing import List, Dict, Tuple

class CivilCodeValidator:
    """民法典数据验证器"""
    
    def __init__(self, json_file: str = "scripts/output/civil_code_articles.json"):
        self.json_file = json_file
        self.articles = []
        self.validation_results = {}
    
    def load_data(self) -> bool:
        """加载数据"""
        try:
            with open(self.json_file, 'r', encoding='utf-8') as f:
                self.articles = json.load(f)
            print(f"成功加载 {len(self.articles)} 条法条数据")
            return True
        except Exception as e:
            print(f"加载数据失败: {e}")
            return False
    
    def validate_article_numbers(self) -> Dict:
        """验证法条编号"""
        results = {
            'valid_count': 0,
            'invalid_count': 0,
            'duplicates': [],
            'invalid_format': []
        }
        
        article_numbers = []
        pattern = re.compile(r'^第[一二三四五六七八九十百千万\d]+条$')
        
        for article in self.articles:
            number = article.get('article_number', '')
            article_numbers.append(number)
            
            if pattern.match(number):
                results['valid_count'] += 1
            else:
                results['invalid_count'] += 1
                results['invalid_format'].append(number)
        
        # 检查重复
        counter = Counter(article_numbers)
        results['duplicates'] = [num for num, count in counter.items() if count > 1]
        
        return results
    
    def validate_categories(self) -> Dict:
        """验证法条分类"""
        valid_categories = {
            'GENERAL_PROVISIONS', 'PROPERTY_RIGHTS', 'CONTRACTS',
            'PERSONALITY_RIGHTS', 'MARRIAGE_FAMILY', 'INHERITANCE', 'TORT_LIABILITY'
        }
        
        results = {
            'valid_count': 0,
            'invalid_count': 0,
            'invalid_categories': [],
            'category_distribution': Counter()
        }
        
        for article in self.articles:
            category = article.get('category', '')
            results['category_distribution'][category] += 1
            
            if category in valid_categories:
                results['valid_count'] += 1
            else:
                results['invalid_count'] += 1
                results['invalid_categories'].append(category)
        
        return results
    
    def validate_content_quality(self) -> Dict:
        """验证内容质量"""
        results = {
            'empty_content': 0,
            'short_content': 0,
            'long_content': 0,
            'avg_content_length': 0,
            'empty_titles': 0,
            'missing_keywords': 0
        }
        
        total_length = 0
        
        for article in self.articles:
            content = article.get('content', '')
            title = article.get('title', '')
            keywords = article.get('keywords', [])
            
            # 检查内容
            if not content.strip():
                results['empty_content'] += 1
            elif len(content) < 10:
                results['short_content'] += 1
            elif len(content) > 1000:
                results['long_content'] += 1
            
            total_length += len(content)
            
            # 检查标题
            if not title.strip():
                results['empty_titles'] += 1
            
            # 检查关键词
            if not keywords:
                results['missing_keywords'] += 1
        
        results['avg_content_length'] = total_length / len(self.articles) if self.articles else 0
        
        return results
    
    def validate_numeric_fields(self) -> Dict:
        """验证数值字段"""
        results = {
            'importance_level': {'valid': 0, 'invalid': 0, 'out_of_range': []},
            'difficulty_level': {'valid': 0, 'invalid': 0, 'out_of_range': []},
            'usage_frequency': {'valid': 0, 'invalid': 0, 'out_of_range': []}
        }
        
        for i, article in enumerate(self.articles):
            for field in ['importance_level', 'difficulty_level', 'usage_frequency']:
                value = article.get(field)
                
                if isinstance(value, int) and 1 <= value <= 10:
                    results[field]['valid'] += 1
                else:
                    results[field]['invalid'] += 1
                    results[field]['out_of_range'].append(f"第{i+1}条: {value}")
        
        return results
    
    def validate_keywords(self) -> Dict:
        """验证关键词"""
        results = {
            'total_keywords': 0,
            'unique_keywords': set(),
            'avg_keywords_per_article': 0,
            'most_common_keywords': [],
            'articles_without_keywords': 0
        }
        
        all_keywords = []
        
        for article in self.articles:
            keywords = article.get('keywords', [])
            
            if not keywords:
                results['articles_without_keywords'] += 1
            
            all_keywords.extend(keywords)
            results['unique_keywords'].update(keywords)
        
        results['total_keywords'] = len(all_keywords)
        results['avg_keywords_per_article'] = len(all_keywords) / len(self.articles) if self.articles else 0
        results['most_common_keywords'] = Counter(all_keywords).most_common(10)
        results['unique_keywords'] = len(results['unique_keywords'])
        
        return results
    
    def check_data_consistency(self) -> Dict:
        """检查数据一致性"""
        results = {
            'chapter_section_consistency': 0,
            'category_chapter_consistency': 0,
            'inconsistent_records': []
        }
        
        for i, article in enumerate(self.articles):
            article_num = article.get('article_number', '')
            category = article.get('category', '')
            chapter = article.get('chapter', '')
            section = article.get('section', '')
            
            # 检查章节一致性
            issues = []
            
            if category == 'GENERAL_PROVISIONS' and chapter and '第一编' not in chapter:
                issues.append('分类与章节不匹配')
            
            if chapter and section and chapter == section:
                issues.append('章节与节次相同')
            
            if issues:
                results['inconsistent_records'].append({
                    'article_number': article_num,
                    'issues': issues
                })
        
        return results
    
    def generate_report(self) -> str:
        """生成验证报告"""
        if not self.articles:
            return "无数据可验证"
        
        # 执行所有验证
        article_validation = self.validate_article_numbers()
        category_validation = self.validate_categories()
        content_validation = self.validate_content_quality()
        numeric_validation = self.validate_numeric_fields()
        keyword_validation = self.validate_keywords()
        consistency_validation = self.check_data_consistency()
        
        # 生成报告
        report = f"""民法典数据验证报告
生成时间: {json.dumps(self.articles[0], ensure_ascii=False, indent=2)[:50]}...

=== 总体概况 ===
总法条数: {len(self.articles)}

=== 法条编号验证 ===
有效编号: {article_validation['valid_count']} 条
无效编号: {article_validation['invalid_count']} 条
重复编号: {len(article_validation['duplicates'])} 个
无效格式: {article_validation['invalid_format'][:5]}

=== 分类验证 ===
有效分类: {category_validation['valid_count']} 条
无效分类: {category_validation['invalid_count']} 条
分类分布:"""
        
        for category, count in category_validation['category_distribution'].most_common():
            percentage = (count / len(self.articles)) * 100
            report += f"\n  {category}: {count} 条 ({percentage:.1f}%)"
        
        report += f"""

=== 内容质量验证 ===
空内容: {content_validation['empty_content']} 条
内容过短(<10字符): {content_validation['short_content']} 条
内容过长(>1000字符): {content_validation['long_content']} 条
平均内容长度: {content_validation['avg_content_length']:.1f} 字符
空标题: {content_validation['empty_titles']} 条
缺少关键词: {content_validation['missing_keywords']} 条

=== 数值字段验证 ==="""
        
        for field, data in numeric_validation.items():
            report += f"\n{field}:"
            report += f"\n  有效: {data['valid']} 条"
            report += f"\n  无效: {data['invalid']} 条"
        
        report += f"""

=== 关键词验证 ===
总关键词数: {keyword_validation['total_keywords']}
唯一关键词数: {keyword_validation['unique_keywords']}
平均每条法条关键词数: {keyword_validation['avg_keywords_per_article']:.1f}
无关键词法条: {keyword_validation['articles_without_keywords']} 条

最常见关键词:"""
        
        for keyword, count in keyword_validation['most_common_keywords']:
            report += f"\n  {keyword}: {count} 次"
        
        report += f"""

=== 数据一致性检查 ===
不一致记录: {len(consistency_validation['inconsistent_records'])} 条"""
        
        if consistency_validation['inconsistent_records']:
            report += "\n问题记录:"
            for record in consistency_validation['inconsistent_records'][:5]:
                report += f"\n  {record['article_number']}: {', '.join(record['issues'])}"
        
        # 计算总体质量评分
        total_articles = len(self.articles)
        quality_score = 100
        
        # 扣分项
        quality_score -= (article_validation['invalid_count'] / total_articles) * 20
        quality_score -= (category_validation['invalid_count'] / total_articles) * 15
        quality_score -= (content_validation['empty_content'] / total_articles) * 25
        quality_score -= (content_validation['missing_keywords'] / total_articles) * 10
        quality_score -= (len(consistency_validation['inconsistent_records']) / total_articles) * 10
        
        quality_score = max(0, quality_score)
        
        report += f"""

=== 质量评分 ===
总体质量评分: {quality_score:.1f}/100

评分说明:
- 90-100: 优秀
- 80-89: 良好  
- 70-79: 一般
- 60-69: 需要改进
- <60: 质量较差

=== 建议 ==="""
        
        if article_validation['invalid_count'] > 0:
            report += "\n- 修复无效的法条编号格式"
        
        if content_validation['empty_content'] > 0:
            report += "\n- 补充空内容的法条"
        
        if content_validation['missing_keywords'] > 0:
            report += "\n- 为缺少关键词的法条添加关键词"
        
        if len(consistency_validation['inconsistent_records']) > 0:
            report += "\n- 检查并修复数据一致性问题"
        
        return report
    
    def save_report(self, report: str, filename: str = "scripts/output/validation_report.txt"):
        """保存验证报告"""
        try:
            with open(filename, 'w', encoding='utf-8') as f:
                f.write(report)
            print(f"验证报告已保存: {filename}")
        except Exception as e:
            print(f"保存报告失败: {e}")

def main():
    """主函数"""
    validator = CivilCodeValidator()
    
    if validator.load_data():
        print("开始数据验证...")
        report = validator.generate_report()
        
        print("\n" + "="*50)
        print(report)
        print("="*50)
        
        validator.save_report(report)
    else:
        print("数据加载失败，请先运行 process_civil_code.py 生成数据")

if __name__ == "__main__":
    main()