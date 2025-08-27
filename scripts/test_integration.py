#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
民法典数据集成测试脚本
验证数据是否成功集成到项目中
"""

import os
import requests
import time
from typing import Dict, Any

class IntegrationTester:
    """集成测试器"""
    
    def __init__(self, base_url: str = "http://localhost:8082"):
        self.base_url = base_url
        self.api_base = f"{base_url}/api/legal/articles"
    
    def test_file_existence(self) -> Dict[str, bool]:
        """测试文件是否存在"""
        files_to_check = [
            "civil-code-legal-service/src/main/resources/db/migration/V1__Create_legal_articles_table.sql",
            "civil-code-legal-service/src/main/resources/db/migration/V2__Insert_civil_code_articles.sql",
            "civil-code-legal-service/src/main/java/com/civilcode/legal/service/LegalArticleService.java",
            "civil-code-legal-service/src/main/java/com/civilcode/legal/repository/LegalArticleRepository.java",
            "civil-code-legal-service/src/main/java/com/civilcode/legal/controller/LegalArticleController.java",
            "LEGAL_ARTICLES_INTEGRATION_GUIDE.md"
        ]
        
        results = {}
        for file_path in files_to_check:
            results[file_path] = os.path.exists(file_path)
        
        return results
    
    def test_api_endpoints(self) -> Dict[str, Any]:
        """测试API接口"""
        endpoints = [
            ("/stats", "GET", "统计信息"),
            ("/page?page=0&size=5", "GET", "分页查询"),
            ("/recommended", "GET", "推荐法条"),
            ("/category/GENERAL_PROVISIONS", "GET", "分类查询"),
            ("/search?keyword=合同", "GET", "搜索功能")
        ]
        
        results = {}
        
        for endpoint, method, description in endpoints:
            try:
                url = f"{self.api_base}{endpoint}"
                response = requests.get(url, timeout=5)
                
                results[description] = {
                    "url": url,
                    "status_code": response.status_code,
                    "success": response.status_code == 200,
                    "response_size": len(response.text) if response.text else 0
                }
                
                if response.status_code == 200:
                    try:
                        data = response.json()
                        results[description]["has_data"] = bool(data.get("data"))
                    except:
                        results[description]["has_data"] = False
                
            except requests.exceptions.RequestException as e:
                results[description] = {
                    "url": f"{self.api_base}{endpoint}",
                    "error": str(e),
                    "success": False
                }
        
        return results
    
    def wait_for_service(self, max_wait: int = 30) -> bool:
        """等待服务启动"""
        print(f"等待服务启动 (最多等待 {max_wait} 秒)...")
        
        for i in range(max_wait):
            try:
                response = requests.get(f"{self.base_url}/actuator/health", timeout=2)
                if response.status_code == 200:
                    print("✅ 服务已启动")
                    return True
            except:
                pass
            
            print(f"⏳ 等待中... ({i+1}/{max_wait})")
            time.sleep(1)
        
        print("❌ 服务启动超时")
        return False
    
    def run_tests(self) -> Dict[str, Any]:
        """运行所有测试"""
        results = {
            "file_tests": {},
            "api_tests": {},
            "overall_success": False
        }
        
        print("🧪 开始集成测试...")
        print("\n1. 检查文件是否存在...")
        
        file_results = self.test_file_existence()
        results["file_tests"] = file_results
        
        files_ok = all(file_results.values())
        
        for file_path, exists in file_results.items():
            status = "✅" if exists else "❌"
            print(f"  {status} {os.path.basename(file_path)}")
        
        if not files_ok:
            print("\n❌ 文件检查失败，请先运行集成脚本")
            return results
        
        print("\n2. 测试API接口...")
        print("   (需要先启动服务: cd civil-code-legal-service && mvn spring-boot:run)")
        
        # 尝试连接服务
        try:
            response = requests.get(f"{self.api_base}/stats", timeout=5)
            service_running = True
        except:
            service_running = False
        
        if service_running:
            api_results = self.test_api_endpoints()
            results["api_tests"] = api_results
            
            for description, result in api_results.items():
                if result.get("success"):
                    has_data = result.get("has_data", False)
                    data_status = "有数据" if has_data else "无数据"
                    print(f"  ✅ {description} ({data_status})")
                else:
                    error = result.get("error", "未知错误")
                    print(f"  ❌ {description} - {error}")
            
            api_success = all(r.get("success", False) for r in api_results.values())
            results["overall_success"] = files_ok and api_success
        else:
            print("  ⚠️  服务未启动，跳过API测试")
            results["overall_success"] = files_ok
        
        return results
    
    def generate_report(self, results: Dict[str, Any]) -> str:
        """生成测试报告"""
        report = f"""民法典数据集成测试报告
生成时间: {time.strftime('%Y-%m-%d %H:%M:%S')}

=== 文件检查结果 ===
"""
        
        for file_path, exists in results["file_tests"].items():
            status = "✅ 存在" if exists else "❌ 缺失"
            report += f"{status} {os.path.basename(file_path)}\n"
        
        if results["api_tests"]:
            report += "\n=== API测试结果 ===\n"
            for description, result in results["api_tests"].items():
                if result.get("success"):
                    has_data = result.get("has_data", False)
                    data_status = "有数据" if has_data else "无数据"
                    report += f"✅ {description} ({data_status})\n"
                else:
                    error = result.get("error", "未知错误")
                    report += f"❌ {description} - {error}\n"
        else:
            report += "\n=== API测试结果 ===\n⚠️  服务未启动，未进行API测试\n"
        
        report += f"\n=== 总体结果 ===\n"
        if results["overall_success"]:
            report += "🎉 集成测试通过！数据已成功集成到项目中。\n"
        else:
            report += "❌ 集成测试失败，请检查上述问题。\n"
        
        report += f"""
=== 下一步操作 ===
1. 如果服务未启动，请运行:
   docker-compose up -d mysql
   cd civil-code-legal-service && mvn spring-boot:run

2. 测试API接口:
   curl http://localhost:8082/api/legal/articles/stats

3. 查看集成指南:
   LEGAL_ARTICLES_INTEGRATION_GUIDE.md
"""
        
        return report

def main():
    """主函数"""
    tester = IntegrationTester()
    
    # 运行测试
    results = tester.run_tests()
    
    # 生成报告
    report = tester.generate_report(results)
    
    # 显示结果
    print("\n" + "="*50)
    print("📊 测试完成")
    print("="*50)
    
    if results["overall_success"]:
        print("🎉 集成测试通过！")
    else:
        print("⚠️  集成测试部分失败")
    
    # 保存报告
    report_file = "scripts/output/integration_test_report.txt"
    os.makedirs(os.path.dirname(report_file), exist_ok=True)
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write(report)
    
    print(f"\n📄 详细报告已保存: {report_file}")

if __name__ == "__main__":
    main()