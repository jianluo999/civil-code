# 民法典数据处理工具

本工具用于系统地处理项目中的`民法典.txt`文件，将其转换为结构化的数据库数据。

## 功能特性

- 🔍 **智能解析**: 自动识别法条编号、章节结构、内容分类
- 📊 **数据分析**: 提取关键词、评估重要性、计算难度等级
- 💾 **多格式输出**: 生成SQL插入语句和JSON数据文件
- 📈 **统计报告**: 生成详细的数据处理统计报告
- 🚀 **一键导入**: 支持直接导入到MySQL数据库

## 文件结构

```
scripts/
├── process_civil_code.py          # 主处理脚本
├── import_civil_code_data.py      # 数据库导入脚本
├── setup_civil_code_data.bat      # Windows一键运行脚本
├── setup_civil_code_data.sh       # Linux/Mac一键运行脚本
├── README_CIVIL_CODE_DATA.md      # 本说明文档
└── output/                        # 输出目录
    ├── civil_code_articles.sql    # SQL插入语句
    ├── civil_code_articles.json   # JSON格式数据
    └── processing_report.txt      # 处理统计报告
```

## 快速开始

### 方法一：一键运行（推荐）

**Windows系统:**
```bash
scripts/setup_civil_code_data.bat
```

**Linux/Mac系统:**
```bash
chmod +x scripts/setup_civil_code_data.sh
./scripts/setup_civil_code_data.sh
```

### 方法二：分步执行

#### 1. 处理民法典文件
```bash
python scripts/process_civil_code.py
```

#### 2. 导入数据到数据库（可选）
```bash
python scripts/import_civil_code_data.py
```

## 处理结果

### 数据统计
- **总法条数**: 1062条
- **主要分类**:
  - 合同编: 481条 (45.3%)
  - 物权编: 235条 (22.1%)
  - 总则编: 191条 (18.0%)
  - 侵权责任编: 88条 (8.3%)
  - 继承编: 45条 (4.2%)
  - 人格权编: 12条 (1.1%)
  - 婚姻家庭编: 10条 (0.9%)

### 数据字段说明

每条法条包含以下字段：

| 字段名 | 类型 | 说明 |
|--------|------|------|
| article_number | String | 法条编号（如"第一条"） |
| title | String | 法条标题（内容前50字符） |
| content | Text | 法条完整内容 |
| category | Enum | 法条分类（按民法典编章） |
| chapter | String | 所属章节 |
| section | String | 所属节次 |
| keywords | JSON | 提取的关键词数组 |
| explanation | Text | 法条解释说明 |
| importance_level | Integer | 重要程度（1-10分） |
| difficulty_level | Integer | 理解难度（1-10分） |
| usage_frequency | Integer | 使用频率（1-10分） |
| effective_date | Date | 生效日期 |
| status | Enum | 法条状态 |
| is_core | Boolean | 是否为核心条文 |
| is_recommended | Boolean | 是否推荐学习 |

## 数据库配置

### 修改数据库连接

编辑 `scripts/import_civil_code_data.py` 文件中的数据库配置：

```python
db_config = {
    'host': 'localhost',        # 数据库主机
    'port': 3306,              # 数据库端口
    'database': 'civil_code',   # 数据库名称
    'username': 'root',         # 用户名
    'password': 'root'          # 密码
}
```

### 数据库表结构

确保数据库中存在 `legal_articles` 表，表结构应与 `LegalArticle` 实体类对应。

## 使用场景

### 1. 法条检索系统
```sql
-- 按关键词搜索法条
SELECT * FROM legal_articles 
WHERE JSON_CONTAINS(keywords, '"合同"') 
AND status = 'EFFECTIVE';
```

### 2. 学习推荐系统
```sql
-- 获取推荐学习的核心法条
SELECT * FROM legal_articles 
WHERE is_recommended = true 
ORDER BY importance_level DESC;
```

### 3. 难度分级学习
```sql
-- 按难度分级获取法条
SELECT category, difficulty_level, COUNT(*) as count
FROM legal_articles 
GROUP BY category, difficulty_level
ORDER BY category, difficulty_level;
```

## 高级功能

### 自定义关键词提取

修改 `process_civil_code.py` 中的 `_extract_keywords` 方法，添加自定义关键词：

```python
legal_terms = [
    "民事权利", "民事义务", "民事行为",
    # 添加你的自定义关键词
    "你的关键词1", "你的关键词2"
]
```

### 自定义重要性评分

修改 `_calculate_importance` 方法，调整重要性评分逻辑：

```python
def _calculate_importance(self, content: str) -> int:
    score = 5  # 基础分
    
    # 自定义评分规则
    if "基本原则" in content:
        score += 3
    # 添加更多规则...
    
    return min(score, 10)
```

## 故障排除

### 常见问题

1. **文件编码问题**
   - 确保 `民法典.txt` 文件使用UTF-8编码
   - 如果出现乱码，尝试转换文件编码

2. **数据库连接失败**
   - 检查数据库服务是否启动
   - 验证连接参数是否正确
   - 确保数据库用户有相应权限

3. **Python依赖问题**
   ```bash
   pip install mysql-connector-python
   ```

### 日志调试

在脚本中添加详细日志：

```python
import logging
logging.basicConfig(level=logging.DEBUG)
```

## 扩展开发

### 添加新的数据处理功能

1. 继承 `CivilCodeProcessor` 类
2. 重写或扩展相关方法
3. 添加新的数据字段和处理逻辑

### 支持其他法律文本

修改正则表达式和分类逻辑，适配其他法律文本格式。

## 贡献指南

欢迎提交Issue和Pull Request来改进这个工具！

## 许可证

本项目遵循MIT许可证。