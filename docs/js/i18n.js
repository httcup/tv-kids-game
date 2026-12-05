(function () {
  const STORAGE_KEY = "tvgame-site-lang";
  const { LANGUAGES, langNames, meta, ui } = window.TVGAME_LOCALES;

  function detectLang() {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved && LANGUAGES.includes(saved)) return saved;
    const nav = (navigator.language || "en").toLowerCase();
    if (nav.startsWith("zh")) return nav.includes("tw") ? "zh" : "zh";
    if (nav.startsWith("ja")) return "ja";
    if (nav.startsWith("ko")) return "ko";
    if (nav.startsWith("es")) return "es";
    if (nav.startsWith("fr")) return "fr";
    return "en";
  }

  function t(lang, key) {
    const pack = ui[lang] || ui.en;
    return pack[key] ?? ui.en[key] ?? key;
  }

  function applyLang(lang) {
    if (!LANGUAGES.includes(lang)) lang = "en";
    document.documentElement.lang = lang === "zh" ? "zh-Hans" : lang;
    localStorage.setItem(STORAGE_KEY, lang);

    const m = meta[lang] || meta.en;
    document.title = m.title;
    const desc = document.querySelector('meta[name="description"]');
    if (desc) desc.setAttribute("content", m.description);

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      const value = t(lang, key);
      if (key === "brandName" && value.includes("|")) {
        const parts = value.split("|");
        el.innerHTML = parts[0] + "<span>" + parts[1] + "</span>";
      } else {
        el.textContent = value;
      }
    });

    document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
      const key = el.getAttribute("data-i18n-placeholder");
      el.setAttribute("placeholder", t(lang, key));
    });

    document.querySelectorAll("[data-i18n-aria-label]").forEach((el) => {
      const key = el.getAttribute("data-i18n-aria-label");
      el.setAttribute("aria-label", t(lang, key));
    });

    const langSwitch = document.getElementById("lang-switch");
    if (langSwitch) langSwitch.setAttribute("aria-label", t(lang, "langLabel"));

    document.querySelectorAll(".lang-btn").forEach((btn) => {
      const isActive = btn.dataset.lang === lang;
      btn.setAttribute("aria-pressed", isActive ? "true" : "false");
      btn.classList.toggle("is-active", isActive);
    });

    document.dispatchEvent(
      new CustomEvent("tvgame:lang", { detail: { lang } })
    );
  }

  function buildLangSwitcher() {
    const host = document.getElementById("lang-switch");
    if (!host) return;
    LANGUAGES.forEach((code) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "lang-btn";
      btn.dataset.lang = code;
      btn.textContent = langNames[code];
      btn.addEventListener("click", () => applyLang(code));
      host.appendChild(btn);
    });
  }

  let promptCache = null;

  async function loadPrompt() {
    if (promptCache) return promptCache;
    const res = await fetch("agent-prompt.md");
    if (!res.ok) throw new Error("prompt fetch failed");
    promptCache = await res.text();
    return promptCache;
  }

  async function initPromptPreview() {
    const pre = document.getElementById("prompt-preview");
    if (!pre) return;
    try {
      const text = await loadPrompt();
      const lines = text.trim().split("\n").slice(0, 8);
      pre.textContent = lines.join("\n") + "\n…";
    } catch {
      pre.textContent =
        "(Could not load agent-prompt.md — see docs/ in the repo.)";
    }
  }

  function toast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(toast._t);
    toast._t = setTimeout(() => el.classList.remove("show"), 2600);
  }

  async function copyPrompt(lang) {
    const btn = document.getElementById("copy-prompt-btn");
    try {
      const text = await loadPrompt();
      await navigator.clipboard.writeText(text.trim());
      toast(t(lang, "copyOk"));
      if (btn) {
        btn.textContent = t(lang, "copyBtnAgain");
        setTimeout(() => {
          btn.textContent = t(lang, "copyBtn");
        }, 4000);
      }
    } catch {
      toast(t(lang, "copyFail"));
      const pre = document.getElementById("prompt-preview");
      if (pre) pre.focus();
    }
  }

  function repoLinks() {
    const metaEl = document.querySelector('meta[name="github-repo"]');
    const repo = metaEl?.content?.trim();
    if (!repo || repo.includes("YOUR_USERNAME")) return;
    document.querySelectorAll("[data-github]").forEach((a) => {
      const kind = a.getAttribute("data-github");
      if (kind === "root") a.href = repo;
      if (kind === "external") a.href = repo + "/blob/main/EXTERNAL_CONTENT.md";
      if (kind === "agent-doc")
        a.href = repo + "/blob/main/docs/AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md";
    });
  }

  document.addEventListener("DOMContentLoaded", () => {
    buildLangSwitcher();
    repoLinks();
    const lang = detectLang();
    applyLang(lang);
    initPromptPreview();

    document.getElementById("copy-prompt-btn")?.addEventListener("click", () => {
      copyPrompt(localStorage.getItem(STORAGE_KEY) || lang);
    });
    document.getElementById("hero-copy")?.addEventListener("click", (e) => {
      e.preventDefault();
      document
        .getElementById("tutorial")
        ?.scrollIntoView({ behavior: "smooth" });
      copyPrompt(localStorage.getItem(STORAGE_KEY) || lang);
    });

    document.addEventListener("tvgame:lang", (e) => {
      const l = e.detail.lang;
      const btn = document.getElementById("copy-prompt-btn");
      if (btn) btn.textContent = t(l, "copyBtn");
    });
  });
})();
//（注：内容由AI生成）
