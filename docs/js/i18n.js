(function () {
  const STORAGE_KEY = "tvgame-site-lang";
  const TV_IP_KEY = "tvgame-tv-ip";
  const { LANGUAGES, langNames, meta, ui } = window.TVGAME_LOCALES;

  let releaseCache = null;
  let releasePromise = null;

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

  function normalizeTvIp(raw) {
    const v = (raw || "").trim();
    if (!v) return "";
    if (/^\d{1,3}(\.\d{1,3}){3}$/.test(v)) return v;
    if (/^\d{1,3}(\.\d{1,3}){3}:\d+$/.test(v)) return v;
    return v;
  }

  function pickReleaseApkAsset(release) {
    if (!release?.assets?.length) return null;
    const preferred = release.assets.find(
      (a) =>
        /tv-kids-game-v.*\.apk$/i.test(a.name) &&
        !/debug/i.test(a.name)
    );
    return preferred || release.assets.find((a) => /\.apk$/i.test(a.name));
  }

  function fillBrandPanel(lang) {
    const active = document.querySelector(".brand-tab.is-active");
    const panel = document.getElementById("brand-panel");
    if (!active || !panel) return;
    const key = active.getAttribute("data-brand-steps");
    panel.setAttribute("data-i18n", key);
    panel.innerHTML = t(lang, key);
  }

  async function fetchLatestRelease() {
    if (!window.TVGAME_PROMPT) {
      releaseCache = {
        tag_name: "latest",
        html_url: "https://github.com/sliiu/tv-kids-game/releases/latest",
        apkUrl: null,
      };
      return releaseCache;
    }
    if (releaseCache) return releaseCache;
    if (releasePromise) return releasePromise;
    releasePromise = (async () => {
      try {
        const res = await fetch(window.TVGAME_PROMPT.GITHUB_API_LATEST, {
          headers: { Accept: "application/vnd.github+json" },
        });
        if (!res.ok) throw new Error("release api");
        const data = await res.json();
        const asset = pickReleaseApkAsset(data);
        releaseCache = {
          tag_name: data.tag_name || "latest",
          html_url: data.html_url || window.TVGAME_PROMPT.GITHUB_REPO + "/releases/latest",
          apkUrl: asset?.browser_download_url || null,
        };
      } catch {
        releaseCache = {
          tag_name: "latest",
          html_url: window.TVGAME_PROMPT.GITHUB_REPO + "/releases/latest",
          apkUrl: null,
        };
      }
      return releaseCache;
    })();
    return releasePromise;
  }

  function buildPromptText(lang) {
    const P = window.TVGAME_PROMPT;
    const input = document.getElementById("tv-ip");
    const tvIp = normalizeTvIp(input?.value || localStorage.getItem(TV_IP_KEY) || "");
    const fn = lang === "zh" ? P.zh.bind(P) : P.en.bind(P);
    return fn(tvIp, releaseCache);
  }

  async function ensurePromptReady() {
    await fetchLatestRelease();
    return buildPromptText(localStorage.getItem(STORAGE_KEY) || detectLang());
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
      } else if (
        key === "tvBrandsIp" ||
        (key.startsWith("brand") && key.endsWith("Steps"))
      ) {
        el.innerHTML = value;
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

    updateReleaseBadge();
    fillBrandPanel(lang);
    refreshPromptPreview(lang);

    document.dispatchEvent(
      new CustomEvent("tvgame:lang", { detail: { lang } })
    );
  }

  function updateReleaseBadge() {
    const el = document.getElementById("release-badge");
    if (!el || !releaseCache) return;
    const lang = localStorage.getItem(STORAGE_KEY) || detectLang();
    el.textContent = t(lang, "releaseBadge").replace("{{TAG}}", releaseCache.tag_name);
  }

  function refreshPromptPreview(lang) {
    const pre = document.getElementById("prompt-preview");
    if (!pre || !window.TVGAME_PROMPT) return;
    const text = buildPromptText(lang);
    const lines = text.split("\n").slice(0, 14);
    pre.textContent = lines.join("\n") + "\n…";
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
    const ipInput = document.getElementById("tv-ip");
    const ip = normalizeTvIp(ipInput?.value || "");
    if (!ip) {
      toast(t(lang, "tvIpRequired"));
      ipInput?.focus();
      return;
    }
    localStorage.setItem(TV_IP_KEY, ip);
    try {
      const text = await ensurePromptReady();
      await navigator.clipboard.writeText(text);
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
      if (kind === "releases") a.href = repo + "/releases/latest";
      if (kind === "agent-doc")
        a.href = repo + "/blob/main/docs/AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md";
    });
  }

  function initImageFallbacks() {
    const fallback = "assets/magic-forest-logo.png";
    document.querySelectorAll("img.brand-mark, .tv-float-icon img, .footer-brand img").forEach((img) => {
      img.addEventListener("error", () => {
        if (img.src.endsWith(fallback)) return;
        img.src = fallback;
      }, { once: true });
    });
  }

  document.addEventListener("DOMContentLoaded", () => {
    buildLangSwitcher();
    repoLinks();
    initImageFallbacks();

    const ipInput = document.getElementById("tv-ip");
    const savedIp = localStorage.getItem(TV_IP_KEY);
    if (ipInput && savedIp) ipInput.value = savedIp;
    ipInput?.addEventListener("input", () => {
      const lang = localStorage.getItem(STORAGE_KEY) || detectLang();
      refreshPromptPreview(lang);
    });

    const lang = detectLang();
    document.querySelectorAll(".brand-tab").forEach((btn) => {
      btn.addEventListener("click", () => {
        document.querySelectorAll(".brand-tab").forEach((b) => {
          b.classList.remove("is-active");
          b.setAttribute("aria-selected", "false");
        });
        btn.classList.add("is-active");
        btn.setAttribute("aria-selected", "true");
        fillBrandPanel(localStorage.getItem(STORAGE_KEY) || detectLang());
      });
    });
    fetchLatestRelease().then(() => applyLang(lang));

    document.getElementById("copy-prompt-btn")?.addEventListener("click", () => {
      copyPrompt(localStorage.getItem(STORAGE_KEY) || lang);
    });
    document.getElementById("hero-copy")?.addEventListener("click", (e) => {
      e.preventDefault();
      document.getElementById("tutorial")?.scrollIntoView({ behavior: "smooth" });
      setTimeout(() => ipInput?.focus(), 400);
    });

    document.addEventListener("tvgame:lang", (e) => {
      const l = e.detail.lang;
      const btn = document.getElementById("copy-prompt-btn");
      if (btn) btn.textContent = t(l, "copyBtn");
    });
  });
})();
