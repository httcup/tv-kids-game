# GitHub Pages setup

**[简体中文](GITHUB_PAGES.zh-CN.md)**

The marketing site is a static site in this folder (`/docs`).

## Steps

1. Push the repo to GitHub.
2. Open **Settings → Pages**.
3. Under **Build and deployment → Source**, choose **Deploy from a branch**.
4. Set **Branch** to `main` (or your default branch) and folder to **`/docs`**, then save.
5. After a minute or two, visit:  
   `https://sliiu.github.io/tv-kids-game/`  
   (For org repos: `https://<org>.github.io/<repo>/`.)

## Repo link in the site

[index.html](index.html) sets the GitHub link via:

```html
<meta name="github-repo" content="https://github.com/sliiu/tv-kids-game" />

```

If you fork or rename the repo, update this meta tag so the header **GitHub** link and doc URLs stay correct.

## Local preview

From the repository root:

```bash
python3 -m http.server 8765 --directory docs
```

Open <http://localhost:8765> in a browser.

## Files

| File | Role |
|------|------|
| `index.html` | Multilingual landing page |
| `css/site.css` | Picture-book styling |
| `js/locales.js` / `js/i18n.js` | Six languages + language switcher |
| `agent-prompt.md` | Full agent instructions for the “Copy prompt” button |
| `AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md` | Source doc with tutorial notes |
