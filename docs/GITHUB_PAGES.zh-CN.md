# 启用 GitHub Pages

**[English](GITHUB_PAGES.md)**

静态页面位于本目录（`/docs`）。

## 步骤

1. 将仓库推到 GitHub。
2. **Settings → Pages** → **Deploy from a branch**。
3. 分支选 `main`，文件夹选 **`/docs`**。
4. 访问已绑定 [`CNAME`](CNAME) 自定义域名的在线站点：**https://forest.sliiu.app/**（若 fork 仓库未使用自定义域名，请删除 `docs/CNAME` 并访问 `https://<user>.github.io/<repo>/`）。

## 仓库链接

[index.html](index.html) 中 `meta name="github-repo"` 已指向 `https://github.com/sliiu/tv-kids-game`。fork 或改名后请同步修改。

## 本地预览

```bash
python3 -m http.server 8765 --directory docs
```

打开 <http://localhost:8765>。站点默认语言为英文；未翻译的文案会回退到 `locales.js` 中的 `en`。
