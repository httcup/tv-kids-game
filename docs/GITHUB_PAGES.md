# 启用 GitHub Pages

本站为静态页面，位于本目录（`/docs`）。

## 步骤

1. 将仓库推到 GitHub。
2. 打开仓库 **Settings → Pages**。
3. **Build and deployment → Source** 选 **Deploy from a branch**。
4. **Branch** 选 `main`（或你的默认分支），文件夹选 **`/docs`**，保存。
5. 等待一两分钟，访问：  
   `https://<你的用户名>.github.io/<仓库名>/`  
   例如 `https://octocat.github.io/tvgame/`。

## 发布前请改一处配置

编辑 [index.html](index.html) 里的 meta：

```html
<meta name="github-repo" content="https://github.com/YOUR_USERNAME/tvgame" />
```

把 `YOUR_USERNAME` 和仓库名改成真实值，页头「GitHub」与文档链接才会指向正确地址。

## 本地预览

在仓库根目录：

```bash
python3 -m http.server 8765 --directory docs
```

浏览器打开 <http://localhost:8765>。

## 文件说明

| 文件 | 作用 |
|------|------|
| `index.html` | 多语言首页 |
| `css/site.css` | 绘本风样式 |
| `js/locales.js` / `js/i18n.js` | 六语文案与切换 |
| `agent-prompt.md` | 「复制提示词」按钮拉取的完整 Agent 指令 |
| `AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md` | 含教程说明的源文档 |
