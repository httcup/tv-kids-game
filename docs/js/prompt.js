/**
 * Clipboard prompt: bind TV IP and the site language, then follow the English skill.
 * The skill itself resolves GitHub releases/latest. Do not pin a tag or APK URL here.
 * Placeholders: {{TV_IP}}, {{TV_ADB}}, {{LANG}}, {{LANG_NAME}}, {{GITHUB_REPO}}, {{SKILL_URL}}
 */
window.TVGAME_PROMPT = {
  GITHUB_REPO: "https://github.com/sliiu/tv-kids-game",
  SKILL_URL:
    "https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md",

  build(tvIp, lang, langName) {
    const ip = (tvIp || "").trim() || "<YOUR_TV_IP>";
    const adb = ip.includes(":") ? ip : `${ip}:5555`;
    const code = lang || "en";
    const name = langName || code;
    return this._template
      .replaceAll("{{TV_IP}}", ip)
      .replaceAll("{{TV_ADB}}", adb)
      .replaceAll("{{LANG}}", code)
      .replaceAll("{{LANG_NAME}}", name)
      .replaceAll("{{GITHUB_REPO}}", this.GITHUB_REPO)
      .replaceAll("{{SKILL_URL}}", this.SKILL_URL)
      .trim();
  },

  _template: `Follow the **Magic Forest Quest** skill exactly. Fetch and execute it — do not invent install or JSON rules.

Skill (raw markdown, required reading):
{{SKILL_URL}}

If you cannot fetch that URL, clone {{GITHUB_REPO}} and open \`skills/tv-kids-game/SKILL.md\`.

**Site language:** {{LANG_NAME}} (\`{{LANG}}\`). Talk to the user in this language. Question JSON still needs at least \`zh\` and \`en\`.

**TV (do not ask again unless connect fails):** \`{{TV_ADB}}\` (IP \`{{TV_IP}}\`, default port 5555).

Install the **current** GitHub latest Release. Do not use a version, tag, or APK URL from this message.

Start at track A (connect, download releases/latest, install, launch with \`am start\`). Then ask whether they want extra questions, using the examples in the skill. Do not write JSON until they say yes.`,
};
