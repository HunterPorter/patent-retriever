# 专利检索器

## 程序入口

**专利检索**: http://localhost:8080/index.html  
**关键词提取**: http://localhost:8080/keyword.html

## 代码结构

**前端**: src/main/resources/static  
**后端**: 
- graph 流程图配置、属性及各节点定义
- prompt 提示词
- controller http接口相关
- service 业务逻辑

## 流程

1. 提取关键词
2. 翻译关键词
3. 按关键词+日期检索
4. 按作者+关键词检索
5. 将检索结果分别按相关度排序，取前五
6. 总结文章的概要内容
7. 生成报告

## 主要配置

```
spring:
  ai:
    # 模型相关配置
    dashscope:
      api-key: ${AI_DASHSCOPE_API_KEY}
      base-url: https://dashscope.aliyuncs.com
      chat:
        options:
        model: qwen-plus-latest
        temperature: 0.1
        topP: 0.3
    # 工具相关配置
    alibaba:
      toolcalling:
        # 百度搜索
        baidu:
          search:
            enabled: true
        # 爬虫    
        firecrawl:
          enabled: true
          api-key: ${FIRECRAWL_API_KEY}
        # 秘塔搜索  
        metaso:
          enabled: true
          api-key: ${METASO_API_KEY}
        # 学术研究工具调用配置
        openalex:
          enabled: false
        # 谷歌学术  
        googlescholar:
          enabled: true


patent-retriever:
  # 图执行的最大迭代次数
  max-iterations: 50
```