# PaiCLI 本地研究资料库

这个目录用于沉淀产品调研 Agent 的每一次研究过程。

目标不是只保存最终报告，而是把研究主题、来源链接、原始摘录、竞品矩阵、ND、PRD、路线图和 phase 文档都留在本地，方便后续复用、核对和继续开发。

## 目录规范

每次研究建议新建一个独立目录：

```text
docs/research/
└── <yyyy-mm-dd-topic>/
    ├── README.md
    ├── sources.md
    ├── competitors.md
    ├── feature-matrix.md
    ├── ND.md
    ├── PRD.md
    ├── roadmap.md
    ├── phase.md
    ├── raw/
    └── assets/screenshots/
```

## 文件职责

| 文件 | 职责 |
|------|------|
| `README.md` | 本次研究的主题、背景、输入问题、交付物索引 |
| `sources.md` | 来源 URL、可信度等级、用途、摘录摘要 |
| `competitors.md` | 竞品清单、定位、用户、功能、定价、启发 |
| `feature-matrix.md` | 横向功能矩阵 |
| `ND.md` | 需求文档，回答用户是谁、痛点是什么、机会在哪里 |
| `PRD.md` | 产品需求文档，回答做什么、怎么做、边界是什么 |
| `roadmap.md` | P0 / P1 / P2 路线图 |
| `phase.md` | 可交给 Agent 继续执行的开发任务说明书 |
| `raw/` | 原始网页摘录、搜索结果摘要、访谈材料等 |
| `assets/screenshots/` | 后续可选保存竞品截图 |

## 来源可信度等级

| 等级 | 含义 |
|------|------|
| S | 官方文档、官网、定价页、API 文档、公告 |
| A | 权威媒体、研究机构、应用市场、GitHub、公开榜单 |
| B | 用户评测、社区讨论、博客、访谈 |
| C | 二手转载、低可信聚合页 |
| D | 无法确认、疑似广告或内容农场 |
