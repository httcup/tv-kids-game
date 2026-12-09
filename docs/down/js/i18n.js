(function () {
  const STORAGE_KEY = "tvgame-site-lang";
  const TV_IP_KEY = "tvgame-tv-ip";
  const { LANGUAGES, langNames, meta, ui } = window.TVGAME_LOCALES;

  function detectPreferredPromoRatio() {
    const w = window.innerWidth || document.documentElement.clientWidth || 1280;
    const h = window.innerHeight || document.documentElement.clientHeight || 720;
    if (window.matchMedia && window.matchMedia("(max-width: 760px) and (orientation: portrait)").matches) {
      return "9x16";
    }
    return h > w * 1.05 ? "9x16" : "16x9";
  }

  let releaseCache = null;
  let releasePromise = null;
  let currentPromoRatio = detectPreferredPromoRatio();
  let manualPromoRatio = false;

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
    const apks = release.assets.filter(
      (a) => /\.apk$/i.test(a.name) && !/debug/i.test(a.name)
    );
    // Manual browser/USB download cannot detect TV CPU ABI; always prefer universal Lite APK
    // (supports armeabi-v7a + arm64-v8a + x86_64) over per-ABI splits that fail on mismatched TVs.
    const universalLite =
      apks.find(
        (a) =>
          /^tv-kids-game-v[^/]*\.apk$/i.test(a.name) &&
          !/(arm64-v8a|armeabi-v7a|x86_64|x86|-full-|-lite-)/i.test(a.name)
      ) ||
      apks.find((a) => /-lite-universal\.apk$/i.test(a.name)) ||
      apks.find((a) => /-universal\.apk$/i.test(a.name));
    return universalLite || apks[0] || release.assets.find((a) => /\.apk$/i.test(a.name));
  }

  function fillBrandPanel(lang) {
    const active = document.querySelector(".brand-tab.is-active");
    const panel = document.getElementById("brand-panel");
    if (!active || !panel) return;
    const key = active.getAttribute("data-brand-steps");
    panel.setAttribute("data-i18n", key);
    panel.innerHTML = t(lang, key);
  }

  const OSS_PROMO_BASE = "https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/promo/";
  let preferredPromoBase = "promo/";
  let promoProbeStarted = false;

  function probeFastestPromoBase(lang, ratio) {
    if (promoProbeStarted || typeof fetch !== "function" || typeof Promise.any !== "function") return;
    promoProbeStarted = true;
    const probeFile = "magic-forest-promo-en-16x9.mp4";
    const candidates = [
      { base: OSS_PROMO_BASE, url: OSS_PROMO_BASE + probeFile },
      { base: "promo/", url: "promo/" + probeFile },
    ];
    Promise.any(
      candidates.map((c) => {
        const ctrl = typeof AbortController !== "undefined" ? new AbortController() : null;
        const timer = ctrl ? setTimeout(() => ctrl.abort(), 3500) : null;
        return fetch(c.url, { method: "HEAD", signal: ctrl ? ctrl.signal : undefined })
          .then((res) => {
            if (!res.ok) throw new Error("HTTP " + res.status);
            return c.base;
          })
          .finally(() => {
            if (timer) clearTimeout(timer);
          });
      })
    )
      .then((winnerBase) => {
        if (winnerBase && winnerBase !== preferredPromoBase) {
          preferredPromoBase = winnerBase;
          const activeLang = localStorage.getItem(STORAGE_KEY) || lang;
          syncPromoVideoSource(activeLang, currentPromoRatio);
        }
      })
      .catch(() => {});
  }

  function syncPromoVideoSource(lang, ratio) {
    const video = document.getElementById("promo-video-main");
    const wrap = document.getElementById("promo-player-wrap");
    if (!video || !wrap) return;
    probeFastestPromoBase(lang, ratio);
    const videoLang = lang === "zh" ? "zh" : "en";
    const fileName = "magic-forest-promo-" + videoLang + "-" + ratio + ".mp4";
    const nextSrc = preferredPromoBase + fileName;
    wrap.setAttribute("data-ratio", ratio);
    document.querySelectorAll(".ratio-btn").forEach((btn) => {
      const active = btn.getAttribute("data-promo-ratio") === ratio;
      btn.classList.toggle("is-active", active);
      btn.setAttribute("aria-pressed", active ? "true" : "false");
    });
    if (!video.dataset.fallbackBound) {
      video.dataset.fallbackBound = "1";
      video.addEventListener("error", () => {
        const cur = video.getAttribute("src") || "";
        const curName = cur.split("/").pop();
        if (!curName) return;
        const altBase = cur.startsWith(OSS_PROMO_BASE) ? "promo/" : OSS_PROMO_BASE;
        const altSrc = altBase + curName;
        if (video.dataset.triedFallback === altSrc) return;
        video.dataset.triedFallback = altSrc;
        preferredPromoBase = altBase;
        video.setAttribute("src", altSrc);
        video.load();
      });
    }
    if (video.getAttribute("src") !== nextSrc) {
      const wasPlaying = !video.paused && !video.ended;
      const prevTime = video.currentTime || 0;
      delete video.dataset.triedFallback;
      video.setAttribute("src", nextSrc);
      video.load();
      if (prevTime > 0) {
        video.addEventListener(
          "loadedmetadata",
          () => {
            if (prevTime < video.duration) video.currentTime = prevTime;
            if (wasPlaying) video.play().catch(() => {});
          },
          { once: true }
        );
      }
    }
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
    const OSS_LATEST_JSON =
      "https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/releases/latest/latest.json";
    async function fetchEndpoint(endpoint) {
      const controller = typeof AbortController !== "undefined" ? new AbortController() : null;
      const timer = controller ? setTimeout(() => controller.abort(), 4500) : null;
      try {
        const res = await fetch(endpoint, {
          signal: controller ? controller.signal : undefined,
          headers: endpoint.includes("api.github.com")
            ? { Accept: "application/vnd.github+json" }
            : undefined,
        });
        if (!res.ok) throw new Error("HTTP " + res.status);
        return await res.json();
      } finally {
        if (timer) clearTimeout(timer);
      }
    }
    releasePromise = (async () => {
      try {
        // Race Aliyun OSS direct and GitHub direct so both domestic and overseas users get instant response
        const candidates = [OSS_LATEST_JSON, window.TVGAME_PROMPT.GITHUB_API_LATEST].filter(Boolean);
        const data = await Promise.any(candidates.map(fetchEndpoint));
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
    return P.build(tvIp, lang, langNames[lang] || lang);
  }

  async function ensurePromptReady() {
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

    const metaEl = document.querySelector('meta[name="github-repo"]');
    const repo = metaEl?.content?.trim();
    if (repo) {
      document.querySelectorAll('[data-github="external"]').forEach((a) => {
        a.href =
          lang === "zh"
            ? repo + "/blob/main/EXTERNAL_CONTENT.zh-CN.md"
            : repo + "/blob/main/EXTERNAL_CONTENT.md";
      });
      document.querySelectorAll('[data-github="voice-guide"]').forEach((a) => {
        a.href =
          lang === "zh"
            ? repo + "/blob/main/VOICE_ASSET_GUIDE.zh-CN.md"
            : repo + "/blob/main/VOICE_ASSET_GUIDE.md";
      });
      document.querySelectorAll('[data-github="tts-packs"]').forEach((a) => {
        a.href =
          lang === "zh"
            ? repo + "/blob/main/docs/TTS_VOICE_PACKS.zh-CN.md"
            : repo + "/blob/main/docs/TTS_VOICE_PACKS.md";
      });
    }

    syncPromoVideoSource(lang, currentPromoRatio);
    updateReleaseBadge();
    fillBrandPanel(lang);
    refreshPromptPreview(lang);

    document.dispatchEvent(
      new CustomEvent("tvgame:lang", { detail: { lang } })
    );
  }

  function updateReleaseBadge() {
    if (!releaseCache) return;
    const el = document.getElementById("release-badge");
    if (el) {
      const lang = localStorage.getItem(STORAGE_KEY) || detectLang();
      el.textContent = t(lang, "releaseBadge").replace("{{TAG}}", releaseCache.tag_name);
    }
    const directUrl = releaseCache.apkUrl || releaseCache.html_url;
    if (directUrl) {
      document.querySelectorAll("[data-apk-download]").forEach((a) => {
        a.href = directUrl;
      });
    }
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
      if (kind === "voice-guide") a.href = repo + "/blob/main/VOICE_ASSET_GUIDE.md";
      if (kind === "tts-packs") a.href = repo + "/blob/main/docs/TTS_VOICE_PACKS.md";
      if (kind === "releases") a.href = repo + "/releases/latest";
      if (kind === "agent-doc")
        a.href = repo + "/blob/main/skills/tv-kids-game/SKILL.md";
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

    document.querySelectorAll(".ratio-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        manualPromoRatio = true;
        currentPromoRatio = btn.getAttribute("data-promo-ratio") || "16x9";
        const activeLang = localStorage.getItem(STORAGE_KEY) || detectLang();
        syncPromoVideoSource(activeLang, currentPromoRatio);
      });
    });

    function autoSyncPromoRatio(forceFollowViewport) {
      if (forceFollowViewport) manualPromoRatio = false;
      if (manualPromoRatio) return;
      const preferred = detectPreferredPromoRatio();
      if (preferred !== currentPromoRatio) {
        currentPromoRatio = preferred;
        const activeLang = localStorage.getItem(STORAGE_KEY) || detectLang();
        syncPromoVideoSource(activeLang, currentPromoRatio);
      }
    }

    if (window.matchMedia) {
      const portraitMq = window.matchMedia("(orientation: portrait)");
      const onOrientationChange = () => autoSyncPromoRatio(true);
      if (typeof portraitMq.addEventListener === "function") {
        portraitMq.addEventListener("change", onOrientationChange);
      } else if (typeof portraitMq.addListener === "function") {
        portraitMq.addListener(onOrientationChange);
      }
    }
    let resizeTimer = null;
    window.addEventListener("resize", () => {
      clearTimeout(resizeTimer);
      resizeTimer = setTimeout(() => autoSyncPromoRatio(false), 180);
    });

    const lang = detectLang();
    applyLang(lang);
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
    fetchLatestRelease().then(() => updateReleaseBadge());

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
