#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
测试民法典API接口
"""

import requests
import json
from typing import Dict, Any

class APITester:
    """API测试器"""
    
    def __init__(self, base_url: str = "http://localhost:8082"):
        self.base_url = base_url
        self.api_base = f"{base_url}/api/legal/articles"
    
    def test_connection(self) -> bool:
        """测试服务连接"""
        try:
            response = requests.get(f"{self.base_url}/actuator/health", timeout=5)
            return response.status_code == 200
        except:
            return False
    
    def test_stats_api(self) -> Dict[str, Any]:
        """测试统计API"""
        try:
            response = requests.get(f"{self.api_base}/stats", timeout=10)
            if response.status_code == 200:
                data = response.json()
                return {
                    "success": True,
                    "data": data,
                    "total_count": data.get("data", {}).get("totalCount", 0)
                }
            else:
                return {
                    "success": False,
                    "error": f"HTTP {response.status_code}",
                    "response": response.text[:200]
                }
        except Exception as e:
            return {
                "success": False,
                "error": str(e)
            }
    
    def test_search_api(self, keyword: str = "合同") -> Dict[str, Any]:
        """测试搜索API"""
        try:
            response = requests.get(f"{self.api_base}/search?keyword={keyword}", timeout=10)
            if response.status_code == 200:
                data = response.json()
                results = data.get("data", [])
                return {
                    "success": True,
                    "count": len(results),
                    "sample": results[:3] if results else []
                }
            else:
                return {
                    "success": False,
                    "error": f"HTTP {response.status_code}"
                }
        except Exception as e:
            return {
                "success": False,
                "error": str(e)
            }
    
    def test_category_api(self, category: str = "GENERAL_PROVISIONS") -> Dict[str, Any]:
        """测试分类查询API"""
        try:
            response = requests.get(f"{self.api_base}/category/{category}", timeout=10)
            if response.status_code == 200:
                data = response.json()
                results = data.get("data", [])
                return {
                    "success": True,
                    "count": len(results),
                    "category": category
                }
            else:
                return {
                    "success": False,
                    "error": f"HTTP {response.status_code}"
                }
        except Exception as e:
            return {
                "success": False,
                "error": str(e)
            }
    
    def test_article_by_number(self, article_number: str = "第一条") -> Dict[str, Any]:
        """测试按编号查询API"""
        try:
            response = requests.get(f"{self.api_base}/number/{article_number}", timeout=10)
            if response.status_code == 200:
                data = response.json()
                article = data.get("data", {})
                return {
                    "success": True,
                    "article_number": article.get("articleNumber"),
                    "title": article.get("title", "")[:50] + "..." if len(article.get("title", "")) > 50 else article.get("title", ""),
                    "category": article.get("category")
                }
            else:
                return {
                    "success": False,
                    "error": f"HTTP {response.status_code}"
                }
        except Exception as e:
            return {
                "success": False,
                "error": str(e)
            }
    
    def run_all_tests(self) -> Dict[str, Any]:
        """运行所有测试"""
        print("🧪 开始API测试...")
        
        # 检查服务状态
        if not self.test_connection():
            print("❌ 服务未启动或无法连接")
            print("请先启动服务:")
            print("  cd civil-code-legal-service")
            print("  mvn spring-boot:run")
            return {"service_running": False}
        
        print("✅ 服务连接正常")
        
        results = {"service_running": True}
        
        # 测试统计API
        print("\n1. 测试统计API...")
        stats_result = self.test_stats_api()
        results["stats"] = stats_result
        
        if stats_result["success"]:
            total = stats_result["total_count"]
            print(f"✅ 统计API正常 - 总法条数: {total}")
        else:
            print(f"❌ 统计API失败: {stats_result.get('error', 'Unknown')}")
        
        # 测试搜索API
        print("\n2. 测试搜索API...")
        search_result = self.test_search_api()
        results["search"] = search_result
        
        if search_result["success"]:
            count = search_result["count"]
            print(f"✅ 搜索API正常 - 找到 {count} 条相关法条")
        else:
            print(f"❌ 搜索API失败: {search_result.get('error', 'Unknown')}")
        
        # 测试分类查询API
        print("\n3. 测试分类查询API...")
        category_result = self.test_category_api()
        results["category"] = category_result
        
        if category_result["success"]:
            count = category_result["count"]
            print(f"✅ 分类查询API正常 - 总则编有 {count} 条法条")
        else:
            print(f"❌ 分类查询API失败: {category_result.get('error', 'Unknown')}")
        
        # 测试按编号查询API
        print("\n4. 测试按编号查询API...")
        article_result = self.test_article_by_number()
        results["article"] = article_result
        
        if article_result["success"]:
            title = article_result["title"]
            print(f"✅ 按编号查询API正常 - 第一条: {title}")
        else:
            print(f"❌ 按编号查询API失败: {article_result.get('error', 'Unknown')}")
        
        return results
    
    def generate_curl_examples(self):
        """生成curl测试命令"""
        examples = f"""
=== API测试命令 ===

1. 统计信息:
curl -X GET "{self.api_base}/stats"

2. 搜索法条:
curl -X GET "{self.api_base}/search?keyword=合同"

3. 分类查询:
curl -X GET "{self.api_base}/category/GENERAL_PROVISIONS"

4. 按编号查询:
curl -X GET "{self.api_base}/number/第一条"

5. 分页查询:
curl -X GET "{self.api_base}/page?page=0&size=5"

6. 推荐法条:
curl -X GET "{self.api_base}/recommended"
"""
        return examples

def main():
    """主函数"""
    tester = APITester()
    
    # 运行测试
    results = tester.run_all_tests()
    
    # 显示结果
    print("\n" + "="*50)
    print("📊 API测试完成")
    print("="*50)
    
    if not results.get("service_running"):
        print("\n⚠️  服务未启动，无法进行API测试")
        print("\n启动步骤:")
        print("1. cd civil-code-legal-service")
        print("2. mvn spring-boot:run")
        print("3. 等待服务启动完成")
        print("4. 重新运行此测试脚本")
    else:
        # 统计成功的测试
        success_count = sum(1 for key in ["stats", "search", "category", "article"] 
                          if results.get(key, {}).get("success", False))
        total_tests = 4
        
        print(f"\n✅ 测试通过: {success_count}/{total_tests}")
        
        if success_count == total_tests:
            print("🎉 所有API测试通过！民法典数据集成成功！")
        else:
            print("⚠️  部分API测试失败，请检查服务日志")
    
    # 显示curl示例
    print(tester.generate_curl_examples())

if __name__ == "__main__":
    main()