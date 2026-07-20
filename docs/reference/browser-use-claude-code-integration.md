# browser-use 集成 Claude Code 使用教程

> 本文用于验证 `browser-use` 在 Claude Code 中控制浏览器的能力，重点覆盖知乎、小红书、抖音这类内容平台的阅读、总结、提取、草稿生成和人工确认式填写场景。

---

## 1. browser-use 是什么

`browser-use` 是一个 Python 浏览器自动化框架，用来让 AI Agent 控制浏览器完成任务。

它的核心价值不是替代浏览器，而是把浏览器包装成 AI 可以操作的工具环境：

- 打开网页
- 读取当前页面内容
- 识别按钮、输入框、链接等可交互元素
- 点击、输入、滚动、切换标签页
- 提取网页信息
- 根据自然语言任务规划下一步操作
- 在登录态页面里辅助阅读、总结、填写表单

官方资料：

- GitHub: <https://github.com/browser-use/browser-use>
- 文档: <https://docs.browser-use.com/>
- CLI 文档: <https://docs.browser-use.com/open-source/browser-use-cli>
- Claude Code 集成: <https://docs.browser-use.com/cloud/tutorials/integrations/claude-code>

---

## 2. 适合学习的地方

如果要开发自己的 AI 内置浏览器，`browser-use` 最值得学习的是以下几部分。

### 2.1 Agent 操作循环

典型流程：

```text
用户任务
→ 观察当前网页
→ 提取可操作元素
→ 让 LLM 判断下一步
→ 执行浏览器动作
→ 再次观察结果
→ 直到任务完成或需要用户确认
```

这个循环是 AI 浏览器的核心。

### 2.2 网页状态抽象

不要把整个 HTML 原样塞给大模型。

更好的做法是把页面抽象成：

- 当前 URL
- 页面标题
- 可见文本
- 可点击元素
- 输入框
- 表单
- 主要按钮
- 链接列表
- 截图或视觉上下文

这样模型更容易判断下一步操作。

### 2.3 浏览器动作工具集

可以把浏览器能力设计成一组稳定工具：

```text
navigate(url)
click(selector_or_index)
type(text)
scroll(direction)
extract_text()
extract_links()
get_dom()
evaluate_js(code)
inject_css(css)
inject_html(html)
confirm_before_publish()
```

这些能力也是未来自研桌面端 AI 浏览器的基础 API。

### 2.4 登录态复用

知乎、小红书、抖音这类网站通常需要登录。

推荐策略：

- 账号密码由用户手动输入
- AI 不读取、不保存账号密码
- 每个平台使用独立浏览器 profile
- 登录态通过浏览器 cookies/session 保留
- 发布、评论、私信等操作必须人工确认

### 2.5 自定义工具

`browser-use` 支持自定义工具，可以把站点能力封装成更稳定的动作。

例如：

```text
extract_zhihu_answer()
extract_xiaohongshu_note()
extract_douyin_visible_text()
fill_article_editor()
wait_for_human_login()
ask_human_before_publish()
```

这比让 AI 每次临时猜 DOM 更稳定。

---

## 3. 安装环境

以下命令以 Windows PowerShell 为例。

### 3.1 检查 Python 和 Claude Code

```powershell
python --version
claude --version
```

建议使用：

```text
Python 3.12+
Claude Code
Chrome / Chromium
```

### 3.2 安装 browser-use CLI

本教程只推荐一种安装方式：**专用 Python venv + `browser-use.cmd` 包装命令**。

这样做的好处是：

- browser-use 的 100 多个 Python 依赖只放在专用目录里。
- 不污染系统 Python。
- 坏了只需要删除 `C:\Users\<你的用户名>\.browser-use-venv`。
- Claude Code 仍然可以通过 `browser-use` 命令找到它。
- 避免 Windows 上 `uv tool` 自升级时锁住 `Scripts` 目录的问题。

创建专用环境：

```powershell
python -m venv "$env:USERPROFILE\.browser-use-venv"
```

升级 pip：

```powershell
& "$env:USERPROFILE\.browser-use-venv\Scripts\python.exe" -m pip install --upgrade pip
```

安装 browser-use：

```powershell
& "$env:USERPROFILE\.browser-use-venv\Scripts\python.exe" -m pip install browser-use
```

创建命令目录：

```powershell
New-Item -ItemType Directory -Force "$env:USERPROFILE\.local\bin"
```

创建 `browser-use.cmd`：

```powershell
@'
@echo off
"%USERPROFILE%\.browser-use-venv\Scripts\python.exe" -m browser_use.cli %*
'@ | Set-Content -Encoding ASCII "$env:USERPROFILE\.local\bin\browser-use.cmd"
```

确认 `C:\Users\<你的用户名>\.local\bin` 在 `PATH` 中：

```powershell
where.exe browser-use
```

预期输出类似：

```text
C:\Users\admin\.local\bin\browser-use.cmd
```

验证命令：

```powershell
browser-use --help
browser-use --version
```

如果 `where.exe browser-use` 找不到命令，把目录加入用户 PATH：

```powershell
[Environment]::SetEnvironmentVariable(
  "Path",
  [Environment]::GetEnvironmentVariable("Path", "User") + ";$env:USERPROFILE\.local\bin",
  "User"
)
```

然后重启 PowerShell / CMD / Claude Code。

---

### 3.3 如果之前用 uv tool 装坏了

如果之前执行过 `uv tool install browser-use` 或 `browser-use skill install`，可能会遇到下面的错误：

```text
error: failed to remove directory `C:\Users\admin\AppData\Roaming\uv\tools\browser-use\Scripts`: 拒绝访问。 (os error 5)
Error: Failed to install browser-use with `uv tool install --python 3.12 --upgrade --force browser-use`.
```

如果出现下面的错误，说明命令入口还在，但背后的 Python 包环境已经坏了：

```text
ModuleNotFoundError: No module named 'browser_use'
```

清理方式：

```powershell
Remove-Item -LiteralPath "$env:USERPROFILE\.local\bin\browser-use.exe" -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath "$env:USERPROFILE\.local\bin\browser-use.cmd" -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath "$env:USERPROFILE\.local\bin\browser-use-tui.exe" -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath "$env:USERPROFILE\.local\bin\browser.exe" -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath "$env:USERPROFILE\.local\bin\browseruse.exe" -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath "$env:USERPROFILE\.local\bin\bu.exe" -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath "$env:APPDATA\uv\tools\browser-use" -Recurse -Force -ErrorAction SilentlyContinue
```

清理后只使用 `3.2 安装 browser-use CLI` 中的 venv 方案。

---

## 4. 集成 Claude Code

### 4.1 安装 browser-use Skill

Windows 上建议手动安装 Skill，不执行 `browser-use skill install`。原因是官方安装命令可能触发自升级，进而再次遇到 `拒绝访问。 (os error 5)`。

创建目录：

```powershell
New-Item -ItemType Directory -Force "$env:USERPROFILE\.claude\skills\browser-use"
```

导出官方 Skill 内容：

```powershell
browser-use skill > "$env:USERPROFILE\.claude\skills\browser-use\SKILL.md"
```

实际长期使用时，不建议直接保留完整官方模板或大段示例代码。推荐把 `SKILL.md` 改成中文精简版，只保留 Claude Code 每次调用必须遵守的行动准则：

```text
用途：前端 Bug 排查，而不是批量网页自动化。
调用方式：Windows 下使用 browser-use.cmd。
工具选择：page_info() / capture_screenshot() / js(...) / cdp(...)。
排查顺序：console → network → DOM/CSS → JS 逻辑 → 注入验证 → 源码修复。
jQuery + JSP 专项：DOM ready、事件委托、重复 id、JSP 变量输出、AJAX、contextPath、CSS 显隐。
安全边界：注入只做临时验证，提交/发布/删除/支付等动作必须先确认。
输出格式：结论、现象、证据、原因、验证、建议修复、准备修改。
```

建议控制在 `5KB - 10KB`。长示例、安装踩坑和详细脚本放在本文档里，不放进 `SKILL.md`，避免每次触发 Skill 都消耗过多 token。

检查：

```powershell
Get-Item "$env:USERPROFILE\.claude\skills\browser-use\SKILL.md"
```

安装后建议重启 Claude Code。

### 4.2 可选：登录 browser-use 云服务

如果只控制本机浏览器，可以先不登录。

如果要使用 browser-use 云浏览器能力，可以执行：

```powershell
browser-use auth login
```

### 4.3 验证 CLI 是否可用

PowerShell 中执行：

```powershell
@'
new_tab("https://example.com")
print(page_info())
'@ | browser-use
```

如果提示找不到 `browser-use`，回到 `3.2 安装 browser-use CLI`，检查 `where.exe browser-use` 是否能输出 `C:\Users\admin\.local\bin\browser-use.cmd`。

预期结果：

- 浏览器打开 `https://example.com`
- 终端输出页面标题、URL 或页面信息

如果 `browser-use --doctor` 输出：

```text
[FAIL] chrome running — start chrome/edge
[FAIL] daemon alive — see install.md
[FAIL] active browser connections — 0
[FAIL] Browser Use cloud auth — optional
```

含义是：

- `chrome running`：当前没有可连接的 Chrome / Edge，需要先打开浏览器。
- `daemon alive`：browser-use 后台 daemon 还没启动或没连上浏览器。
- `active browser connections`：当前没有活跃 CDP 连接。
- `Browser Use cloud auth`：云浏览器登录是可选项，本地浏览器不一定需要。

这不代表安装失败。先打开 Chrome / Edge，然后重新执行：

```powershell
browser-use --doctor
```

如果它打开 `chrome://inspect/#remote-debugging`，按页面提示允许 remote debugging，再重试。

---

## 5. 在 Claude Code 中使用

进入项目目录：

```powershell
cd D:\your-project
claude
```

然后在 Claude Code 中输入：

```text
Use browser-use to open https://example.com and tell me what is on the page.
```

中文也可以：

```text
使用 browser-use 打开 https://example.com，总结这个页面的主要内容。
```

如果要控制本机浏览器，建议明确说明：

```text
使用 browser-use 控制本机可见浏览器打开 https://example.com，读取页面标题和正文摘要。
```

---

## 6. 能力边界

### 6.1 可以做

```text
打开网页
读取页面可见内容
识别 DOM 元素
查看按钮、链接、输入框
执行点击、输入、滚动
提取结构化数据
运行页面 JavaScript
注入调试用 CSS / HTML / JS
辅助填写编辑器
在发布前请求人工确认
```

### 6.2 不应该做

```text
绕过验证码
绕过平台风控
批量发帖
批量评论
批量私信
刷赞、刷收藏、刷关注
未经用户确认直接发布内容
读取或保存用户账号密码
```

### 6.3 看 DOM 和 JS 的限制

它能看到浏览器端已经加载的内容：

- DOM
- HTML
- CSS
- 页面可见文本
- 浏览器能访问到的 JS bundle
- 公开接口返回的数据

它看不到：

- 服务端源码
- 平台内部私有代码
- 用户无权访问的数据
- 被权限、登录、风控拦截的内容

---

## 7. DOM / JS / 注入能力提示词

下面这些提示词用于确认 browser-use 是否能查看 DOM、执行 JS、注入样式。

### 7.1 查看页面基础信息

```text
使用 browser-use 打开 https://example.com，返回当前页面的 title、url、主要可见文本和所有可点击链接。
```

### 7.2 查看 DOM 元素

```text
使用 browser-use 检查当前页面 DOM，列出页面上的 input、button、a、textarea 元素，并说明它们的可见文本、placeholder、href 或可能用途。不要点击任何按钮。
```

### 7.3 执行 JavaScript

```text
使用 browser-use 在当前页面执行 JavaScript，返回 document.title、location.href、document.body.innerText 的前 1000 个字符，以及页面上所有 button 的文本。
```

### 7.4 注入 CSS

```text
使用 browser-use 给当前页面注入一段 CSS：给所有 button 加红色 outline，给所有 input 加蓝色 outline。只用于调试展示，不要修改网站数据。
```

### 7.5 注入 HTML 浮层

```text
使用 browser-use 在当前页面右上角注入一个固定定位的调试浮层，内容为“AI browser-use connected”。不要提交表单，不要点击发布类按钮。
```

### 7.6 注入 JavaScript 读取页面结构

```text
使用 browser-use 在当前页面注入 JavaScript，统计 h1、h2、button、input、textarea、a 的数量，并返回结果。不要修改页面业务数据。
```

---

## 8. 知乎场景验证提示词

### 8.1 打开知乎问题并总结高赞回答

```text
使用 browser-use 打开一个知乎问题页面。我会手动处理登录或验证码。进入页面后，请读取当前可见的问题标题、问题描述和高赞回答内容，总结出 5 个核心观点。不要点赞、评论、关注或发布任何内容。
```

### 8.2 提取知乎回答结构化信息

```text
使用 browser-use 读取当前知乎问题页，提取当前可见回答的作者、赞同数、回答摘要和回答链接，整理成 Markdown 表格。不要点击任何会产生账号行为的按钮。
```

### 8.3 生成知乎回答草稿

```text
使用 browser-use 读取当前知乎问题和已有高赞回答，总结讨论焦点，然后帮我生成一篇新的知乎回答草稿。只生成草稿，不要填入编辑器，不要发布。
```

### 8.4 半自动填写知乎编辑器

```text
使用 browser-use 在当前知乎页面找到回答编辑器，把下面这篇草稿填入编辑器。填入后停止，等待我人工检查。禁止点击发布、提交、评论、关注、点赞按钮。

草稿：
【在这里粘贴你的回答草稿】
```

---

## 9. 小红书场景验证提示词

### 9.1 打开小红书搜索页并提取笔记标题

```text
使用 browser-use 打开小红书网页版。我会手动登录。登录后搜索关键词“AI 写作”，读取当前搜索结果页可见笔记的标题、作者、点赞/收藏等可见指标，整理成 Markdown 表格。不要点赞、收藏、关注或评论。
```

### 9.2 打开笔记详情并总结内容

```text
使用 browser-use 打开当前小红书搜索结果中的一篇笔记详情页，读取标题、正文、评论区可见观点，输出：
1. 笔记核心观点
2. 评论区高频问题
3. 可以借鉴的选题角度
4. 适合改写成我自己内容的提纲

不要点赞、收藏、关注、评论或发布。
```

### 9.3 提取评论观点

```text
使用 browser-use 读取当前小红书笔记详情页的可见评论，提取用户最关心的问题、正面反馈、反对意见和潜在选题。只读取当前可见内容，不要批量爬取，不要模拟异常滚动。
```

### 9.4 生成小红书笔记草稿

```text
使用 browser-use 基于当前小红书笔记和评论观点，帮我生成一篇新的小红书笔记草稿，要求：
- 标题 5 个备选
- 正文 1 篇
- 封面文案 3 个
- 话题标签 10 个

只生成草稿，不要填入发布器。
```

### 9.5 半自动填写小红书发布器

```text
使用 browser-use 在当前小红书发布页面中找到标题和正文输入区域，把下面的标题和正文填进去。填完后停止，等待我人工确认。禁止点击发布按钮。

标题：
【在这里粘贴标题】

正文：
【在这里粘贴正文】
```

---

## 10. 抖音场景验证提示词

### 10.1 读取抖音网页可见文本

```text
使用 browser-use 打开抖音网页版。我会手动登录。进入页面后读取当前可见视频标题、作者名称、描述、评论区可见文本，整理成摘要。不要点赞、评论、关注、转发或发布。
```

### 10.2 提取视频选题信息

```text
使用 browser-use 读取当前抖音视频页面的可见信息，提取：
1. 视频主题
2. 标题/文案风格
3. 评论区用户关注点
4. 可复用的内容结构
5. 适合改写成图文或短视频脚本的提纲

不要执行任何账号行为。
```

### 10.3 生成抖音脚本草稿

```text
使用 browser-use 基于当前抖音视频页面的可见内容，帮我生成一个新的短视频脚本草稿，包含：
- 3 个标题
- 5 秒开头钩子
- 口播正文
- 分镜建议
- 结尾引导语

只生成草稿，不要发布。
```

### 10.4 检查发布页输入框

```text
使用 browser-use 检查当前抖音发布页面的 DOM，找出标题、描述、话题、上传、发布等相关输入框或按钮。只列出元素和用途，不要点击发布、上传或提交。
```

---

## 11. 跨平台内容工作流提示词

### 11.1 从多个平台提取选题

```text
使用 browser-use 分别打开我指定的知乎、小红书、抖音页面。每个平台只读取当前可见内容，不要批量爬取。请提取每个平台的热门观点、用户痛点、标题风格和可复用选题，最后合并成一份选题清单。
```

### 11.2 从素材生成多平台草稿

```text
使用 browser-use 读取当前浏览器页面中的素材，然后为我生成三版内容：
1. 知乎长回答
2. 小红书图文笔记
3. 抖音短视频口播脚本

只生成草稿，不要填写网页，不要发布。
```

### 11.3 填写前人工确认

```text
使用 browser-use 准备把下面的草稿填入当前网页编辑器。执行前先告诉我你识别到的输入框、将要填写的字段和值，等我明确回复“确认填写”后再执行。无论如何都禁止点击发布按钮。
```

### 11.4 发布前强制停止

```text
使用 browser-use 辅助我填写当前网页发布器，但必须遵守：
1. 可以填写标题、正文、标签
2. 可以检查预览效果
3. 禁止点击发布、提交、发送、评论、私信、关注、点赞、收藏
4. 到达发布前一步必须停止，并向我汇报已填写内容
```

---

## 12. 推荐验证顺序

不要一开始就测试小红书、抖音发布页。建议按下面顺序验证。

```text
1. example.com 页面读取
2. 普通新闻网页总结
3. 知乎公开问题页总结
4. 知乎登录态页面读取
5. 小红书搜索结果页读取
6. 小红书笔记详情页总结
7. 抖音网页可见文本读取
8. 编辑器识别
9. 草稿填充
10. 发布前人工确认停止
```

每一步都要记录：

```text
是否能打开页面
是否能识别主要内容
是否能识别输入框/按钮
是否发生误点击
是否需要人工登录
是否触发验证码或风控
总结质量是否可用
结构化提取是否稳定
```

---

## 13. 常见问题

### 13.1 browser-use 命令找不到

检查：

```powershell
where.exe browser-use
Get-Item "$env:USERPROFILE\.local\bin\browser-use.cmd"
```

如果找不到，先确认 `C:\Users\<你的用户名>\.local\bin` 已加入用户 `PATH`，然后重启 PowerShell / CMD / Claude Code。

也可以直接检查 venv 中的 Python 包是否安装成功：

```powershell
& "$env:USERPROFILE\.browser-use-venv\Scripts\python.exe" -c "import browser_use; import browser_use.cli; print('browser_use import ok')"
```

### 13.2 Claude Code 里没有识别到 browser-use

检查 Skill 文件是否存在：

```powershell
Get-Item "$env:USERPROFILE\.claude\skills\browser-use\SKILL.md"
```

如果不存在，按 `4.1 安装 browser-use Skill` 手动安装，然后重启 Claude Code。不要在 Windows 上反复执行 `browser-use skill install`。

### 13.3 页面打不开或无法控制浏览器

执行：

```powershell
browser-use doctor
```

按提示检查 Chrome / Chromium、权限、浏览器 profile、CDP 连接。

### 13.4 登录态不稳定

建议：

- 先手动登录目标网站
- 不让 AI 输入账号密码
- 每个平台使用独立 profile
- 避免频繁切换账号
- 不做批量自动化动作

### 13.5 小红书、抖音效果不稳定

这是正常现象。

原因可能包括：

- 动态渲染
- 反自动化检测
- 验证码
- 页面结构频繁变化
- 内容在 canvas / video / shadow DOM 中
- 评论需要滚动加载

解决方向：

- 先做读取和总结，不做发布
- 站点单独写 adapter
- 让用户手动处理登录和验证码
- 限制滚动次数和读取范围
- 关键动作前要求人工确认

---

## 14. 自研 AI 浏览器时的建议架构

如果后续要做自己的桌面端 AI 浏览器，不建议完全依赖 `browser-use`。可以先学习和验证，再逐步自研控制层。

推荐架构：

```text
桌面端 App
├── 内置 Chromium 浏览器
├── 浏览器控制层
│   ├── CDP / Playwright
│   ├── DOM 读取
│   ├── JS 执行
│   ├── CSS / HTML 注入
│   └── 截图 / 可访问性树
├── Agent 编排层
│   ├── observe
│   ├── plan
│   ├── act
│   ├── extract
│   └── verify
├── 站点适配器
│   ├── zhihu
│   ├── xiaohongshu
│   └── douyin
└── 安全层
    ├── 发布前确认
    ├── 敏感操作拦截
    ├── 操作日志
    └── 登录态隔离
```

第一版 MVP 推荐只做：

```text
网页总结
素材提取
评论观点提取
草稿生成
编辑器填充
发布前停止
```

不要第一版就做全自动发布、批量互动或账号运营自动化。

---

## 15. 最小验收清单

完成 browser-use + Claude Code 集成后，至少验证以下能力：

- [ ] Claude Code 能调用 browser-use
- [ ] 能打开 `https://example.com`
- [ ] 能返回页面标题和正文摘要
- [ ] 能列出页面 DOM 中的按钮、输入框、链接
- [ ] 能执行只读 JavaScript
- [ ] 能注入调试 CSS
- [ ] 能打开知乎页面并总结可见内容
- [ ] 能打开小红书页面并提取可见标题
- [ ] 能打开抖音页面并读取可见文本
- [ ] 能生成平台化草稿
- [ ] 能填写编辑器但不点击发布
- [ ] 发布、评论、私信、关注、点赞、收藏前会停止等待人工确认

---

## 16. 开发者调试专项：DOM / CSS / JS

如果把 `browser-use` 用在开发场景里，最值得验证的不是“会不会点按钮”，而是它能不能帮助开发者定位页面问题。

重点能力包括：

```text
DOM 元素查找
selector 候选生成
元素可见性判断
元素可点击性诊断
iframe / shadow DOM 识别
CSS 样式和布局诊断
JS 报错捕获
console 输出捕获
网络请求失败定位
页面状态注入和调试浮层
```

建议把 browser-use 当成“会读页面、会执行 Playwright/CDP 动作的 AI 调试助手”，而不是只当成网页总结工具。

---

## 17. DOM 元素查找能力验证

### 17.1 让它列出页面关键元素

```text
使用 browser-use 检查当前页面 DOM，列出所有 button、input、textarea、select、a、form、dialog 元素。每个元素输出：
- 标签名
- 可见文本
- placeholder
- aria-label
- role
- id
- class
- name
- href
- 是否可见
- 是否 disabled
- 推荐 selector

不要点击任何元素。
```

### 17.2 让它为某个元素生成 selector 候选

```text
使用 browser-use 在当前页面找到“登录”按钮，为它生成 5 种 selector 候选：
1. role/name selector
2. text selector
3. aria-label selector
4. data-testid 或 data-* selector
5. CSS selector

请说明哪个 selector 最稳定，哪个 selector 最不推荐，以及原因。不要点击按钮。
```

### 17.3 诊断元素为什么找不到

```text
使用 browser-use 诊断当前页面为什么找不到“提交”按钮。请检查：
- 页面可见文本中是否存在“提交”
- DOM 中是否存在 button 或 role=button
- 元素是否在 iframe 中
- 元素是否在 shadow DOM 中
- 元素是否被动态渲染延迟加载
- 元素是否被 CSS 隐藏
- 元素是否需要滚动后才出现

最后给出最可能原因和下一步排查建议。不要点击任何按钮。
```

### 17.4 诊断元素为什么不可点击

```text
使用 browser-use 诊断当前页面中目标按钮为什么不可点击。请检查：
- 元素是否存在
- 元素是否可见
- 元素是否 disabled
- 元素 bounding box 是否为 0
- 元素是否被其他元素遮挡
- pointer-events 是否为 none
- z-index 是否异常
- 是否有 fixed header / modal / loading 遮罩挡住
- 点击位置是否在 viewport 内

请只做诊断，不要实际点击。
```

### 17.5 检查 iframe

```text
使用 browser-use 检查当前页面是否包含 iframe。请列出每个 iframe 的 src、title、name、可见性，以及 iframe 内部是否存在输入框、按钮或主要文本。不要在 iframe 内执行提交类操作。
```

### 17.6 检查 shadow DOM

```text
使用 browser-use 检查当前页面是否存在 shadow DOM。请找出所有带 shadowRoot 的元素，列出 host 标签、id、class，以及 shadowRoot 内部的 button、input、a、textarea。不要点击任何元素。
```

---

## 18. CSS / 布局问题验证提示词

### 18.1 查看元素 computed style

```text
使用 browser-use 检查当前页面中“保存”按钮的 computed style，输出：
- display
- visibility
- opacity
- position
- z-index
- pointer-events
- width / height
- color / background-color
- font-size
- overflow 相关样式

并判断它是否可能因为 CSS 导致不可见或不可点击。不要点击按钮。
```

### 18.2 检查遮挡问题

```text
使用 browser-use 检查当前页面里目标输入框是否被其他元素遮挡。请用 elementFromPoint 或等价方式检查目标元素中心点上方实际命中的元素，并输出遮挡元素的 tag、id、class、文本、z-index 和 position。不要修改页面。
```

### 18.3 给页面注入调试描边

```text
使用 browser-use 给当前页面注入调试 CSS：
- 所有 button 红色描边
- 所有 input / textarea 蓝色描边
- 所有 a 绿色描边
- 所有 iframe 紫色描边
- 所有 fixed / sticky 元素橙色描边

只用于视觉调试，不要修改业务数据，不要提交表单。
```

### 18.4 标记可点击元素

```text
使用 browser-use 在当前页面注入调试脚本，为所有可点击元素添加编号浮层。编号浮层应显示在元素左上角，内容包含 index、tagName、可见文本前 20 个字符。不要改变原页面业务状态。
```

### 18.5 找出溢出和横向滚动来源

```text
使用 browser-use 检查当前页面为什么出现横向滚动条。请遍历页面元素，找出 width 超过 viewport 或 right 边界超出 viewport 的元素，输出前 20 个可疑元素的 selector、宽度、left、right、class 和文本摘要。
```

---

## 19. JavaScript 注入和报错捕获

### 19.1 读取当前页面 JS 状态

```text
使用 browser-use 在当前页面执行 JavaScript，返回：
- location.href
- document.readyState
- document.title
- window.innerWidth / innerHeight
- localStorage 的 key 列表
- sessionStorage 的 key 列表
- 当前页面 script 标签数量和 src 列表

不要读取 token、cookie、账号密码或敏感字段的值，只列出 key 名。
```

### 19.2 捕获 console error

```text
使用 browser-use 监听当前页面 console error 和 console warn，然后刷新页面，收集首屏加载期间的 console 报错。输出每条报错的 type、message、location/source、stack。如果无法监听历史日志，请说明只能监听注入之后的新日志。
```

注意：页面已经发生过的 console 日志通常无法通过普通页面 JS 倒查。要稳定捕获，需要在页面加载前通过 Playwright/CDP 注册 `page.on("console")` 或等价监听，再刷新页面。

### 19.3 捕获运行时错误

```text
使用 browser-use 在当前页面注入错误监听脚本，监听 window error 和 unhandledrejection。注入后让我手动复现问题，然后读取捕获到的错误列表，包含 message、filename、lineno、colno、stack。不要修改业务数据。
```

### 19.4 临时覆盖 console.error

```text
使用 browser-use 注入 JavaScript，临时代理 console.error 和 console.warn，把后续输出保存到 window.__AI_DEBUG_CONSOLE__。然后等待我复现问题，再读取 window.__AI_DEBUG_CONSOLE__ 的内容。
```

### 19.5 检查事件绑定

```text
使用 browser-use 检查目标按钮点击后没有反应的原因。请分析：
- 元素是否有 onclick 属性
- 元素或父级是否有 data-* 标记
- 点击前后 DOM 是否变化
- 点击前后 URL 是否变化
- 点击前后 console 是否报错
- 点击前后 network 是否有请求

如果无法直接读取框架内部事件绑定，请说明限制，并给出可替代的验证方法。
```

说明：Chrome DevTools 控制台里的 `getEventListeners()` 是 DevTools helper，不一定能直接在页面上下文里用。更可靠的办法是结合 CDP、Playwright 事件监听、点击前后状态 diff、console/network 捕获来判断。

### 19.6 注入 MutationObserver

```text
使用 browser-use 在当前页面注入 MutationObserver，监听 body 下 DOM 增删、属性变化和文本变化。然后让我手动操作页面，操作后输出最近 50 条 DOM 变化记录。不要提交表单，不要发布内容。
```

---

## 20. 网络请求和前端报错诊断

页面问题经常不是 DOM 本身，而是 API 请求失败、接口返回异常、资源加载失败。

### 20.1 捕获失败请求

```text
使用 browser-use 监听当前页面网络请求，然后刷新页面，记录所有失败请求和 4xx / 5xx 响应。输出：
- method
- url
- status
- resource type
- initiator 或来源
- 可能影响的页面功能
```

### 20.2 检查资源加载失败

```text
使用 browser-use 检查当前页面加载失败的 JS、CSS、图片、字体资源。请输出资源 URL、类型、HTTP 状态码、错误信息，并判断是否可能导致页面样式异常或功能失效。
```

### 20.3 检查点击后的网络请求

```text
使用 browser-use 先监听网络请求，然后点击我指定的按钮。点击后输出新增请求列表、状态码、响应耗时和失败原因。点击前请先告诉我你识别到的按钮 selector，等我确认后再点击。
```

---

## 21. 推荐给 Claude Code 的开发调试总提示词

下面这段可以直接复制给 Claude Code，用来测试 browser-use 的开发者调试能力。

```text
使用 browser-use 作为浏览器调试助手，检查当前页面的问题。请按以下顺序执行：

1. 输出当前 URL、title、document.readyState。
2. 列出页面主要 button、input、textarea、select、a、form、iframe 元素。
3. 为目标元素生成稳定 selector 候选，优先使用 role/name、aria-label、data-testid、name、id，最后才使用长 CSS selector。
4. 判断目标元素是否可见、是否 disabled、是否被遮挡、bounding box 是否正常、pointer-events 是否可点击。
5. 检查 console error、window error、unhandledrejection。
6. 检查失败的网络请求、4xx / 5xx 请求、JS/CSS 资源加载失败。
7. 如果需要注入 CSS 或 JS，只做调试用途，不要修改业务数据。
8. 所有点击、提交、删除、发布、支付、发消息操作前必须先让我确认。

最后输出：
- 问题现象
- 最可能原因
- 证据
- 建议修复方案
- 可复制的 selector 或 JS 诊断代码
```

---

## 22. 推荐自定义工具清单

如果你要把 `browser-use` 真正用于开发调试，建议给 Agent 增加一组确定性工具。自然语言让 AI 猜页面可以做探索，但调试问题需要稳定输出。

建议工具：

```text
get_page_summary()
list_interactive_elements()
find_element_candidates(text_or_role)
inspect_element(selector)
check_clickability(selector)
get_computed_style(selector)
get_bounding_box(selector)
highlight_selector(selector)
inject_debug_css()
inject_debug_overlay()
capture_console_errors()
capture_window_errors()
capture_network_failures()
run_js_readonly(code)
run_js_debug_injection(code)
diff_dom_before_after(action)
```

工具设计原则：

- 只读工具默认允许
- 注入工具只用于调试
- 点击/输入工具需要明确目标
- 提交/发布/删除/支付/私信/关注/点赞类动作必须人工确认
- 返回结构化 JSON，方便 Claude Code 继续分析

---

## 23. Playwright / CDP 结合 browser-use 的建议

`browser-use` 适合让 AI 做探索和自然语言操作；Playwright / CDP 适合做确定性调试。

推荐组合：

```text
browser-use：理解任务、观察页面、规划动作
Playwright：精确 selector、执行 JS、监听 console、监听 network
CDP：更底层的浏览器调试、性能、DOM、Runtime、Network 信息
```

官方文档也提供了 browser-use 和 Playwright 共用 Chrome 实例的方向：<https://docs.browser-use.com/open-source/examples/templates/playwright-integration>

开发调试时，建议让 Claude Code 优先生成 Playwright 诊断脚本，而不是只依赖自然语言点击。

示例提示词：

```text
使用 browser-use 打开并观察页面，然后用 Playwright 写一个确定性诊断脚本。脚本需要：
1. 打开当前 URL
2. 监听 console error
3. 监听 pageerror
4. 监听 requestfailed
5. 列出主要交互元素
6. 检查目标 selector 是否可见、可点击、是否被遮挡
7. 输出 JSON 报告

不要修改业务数据，不要提交表单。
```

---

## 24. 开发者场景最小验收清单

在开发调试方向，建议至少验证以下能力：

- [ ] 能列出当前页面所有主要交互元素
- [ ] 能为目标元素生成多个 selector 候选
- [ ] 能判断 selector 是否稳定
- [ ] 能识别 iframe
- [ ] 能识别 shadow DOM
- [ ] 能读取 computed style
- [ ] 能判断元素是否被遮挡
- [ ] 能注入 CSS 调试描边
- [ ] 能注入 JS 调试浮层
- [ ] 能监听新产生的 console error
- [ ] 能监听 window error / unhandledrejection
- [ ] 能捕获刷新后的 4xx / 5xx 请求
- [ ] 能捕获 JS / CSS 资源加载失败
- [ ] 能在点击前输出将要点击的 selector 并等待确认
- [ ] 能输出“现象、证据、原因、修复建议”
