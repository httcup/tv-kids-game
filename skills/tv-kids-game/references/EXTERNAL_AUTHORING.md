# External Authoring Reference — Islands, Packs, 3D Clay Images & Flexible Companion Audio

Complete copy-paste JSON templates, all **148 built-in 3D clay vector tokens**, custom `PNG`/`WebP` artwork specifications, and **multi-source companion audio preparation** (on-device zero-MP3 fallback, cloud TTS APIs / `edge-tts`, user-recorded or downloaded audio import, and local `Qwen3-TTS` / system TTS) for `com.example.tvgame`.

## 1. External Directory Tree & Target Device Locations

Stage external content locally under `generated_content/` mirroring `/sdcard/Android/data/com.example.tvgame/files/content/`:

```text
generated_content/                           -> /sdcard/Android/data/com.example.tvgame/files/content/
├── islands/   <id>_island.json              -> content/islands/   (10th+ whole-island definitions)
├── images/    *.png | *.webp | *.jpg        -> content/images/    (custom 3D clay transparent art)
├── packs/     ext_<name>_manifest.json      -> content/packs/     (new level cards)
└── audio/     <lang>_<audioKey>.mp3         -> content/audio/     (O(1) top-priority voice files; also supports .ogg/.wav/.m4a)
```

- **Built-in override mode:** Placing an exact built-in manifest filename (from `GameContentIds.ALL_BUILTIN_MANIFESTS`, e.g. `color_match_level1_manifest.json` or `number_sheep_count_manifest.json`) at `generated_content/<filename>` replaces that built-in level's questions instead of adding a new card.

## 2. External Whole-Island Template (`generated_content/islands/<id>_island.json`)

When 1 or more external islands exist (bringing total islands above 9), the Home screen automatically enables `◀ Islands 1/2 ▶` D-pad `3×3` cross-page navigation.

```json
{
  "version": 1,
  "id": "space",
  "order": 10,
  "accentColor": "#4F5BD5",
  "depthColor": "#2E358F",
  "icon": "space_astronaut_bear.png",
  "title": {
    "zh": "太空岛",
    "en": "Space Island"
  },
  "subtitle": {
    "zh": "火箭与星空",
    "en": "Rockets & Stars"
  },
  "voicePrompt": {
    "zh": "太空岛，坐上太空火箭，探索闪亮星空和太阳系空间站吧！",
    "en": "Space Island! Hop aboard the Space Rocket to explore starry space and the Solar Sky Station!"
  },
  "voiceAudioKey": "ext_island_space",
  "hubWelcomeVoice": {
    "zh": "欢迎来到太空岛！选一个星际探险任务，按确认键点火出发吧！",
    "en": "Welcome to Space Island! Pick a starry space mission and press OK to blast off!"
  },
  "hubWelcomeAudioKey": "ext_space_hub_welcome"
}
```

- `icon`: Either a filename in `content/images/` (e.g. `"space_astronaut_bear.png"`) OR any built-in vector art token from Section 5 (e.g. `"ROCKET"`, `"WHALE"`, `"SPINOSAURUS"`).
- You may also embed `"island": { ... }` directly inside a `packs/*_manifest.json` for single-file distribution.

## 3. Course Pack Templates by `gameType` (`generated_content/packs/ext_<topic>_manifest.json`)

Every new card requires a `plugin` block with a unique `id` starting with `ext_` and `categoryId` matching one of the **9 built-in islands** (`color`, `number`, `logic`, `animal`, `vehicle`, `dino`, `garden`, `weather`, `music`) or your **external island `id`** (e.g. `space`).

### 3A. 3-Act Montessori Discovery Pack with Custom `PNG`/`WebP` Images

Works with `gameType`: `"animal_world"`, `"vehicle_town"`, `"dino_world"`, `"veggie_garden"`, or `"weather_seasons"`. Place custom artworks in `generated_content/images/`.

```json
{
  "version": 1,
  "packId": "ext_space_planet_explorer_v1",
  "gameType": "vehicle_town",
  "plugin": {
    "id": "ext_space_planet_explorer",
    "categoryId": "space",
    "icon": "space_saturn_rings.webp",
    "rewardSticker": "RESCUE_FIRETRUCK",
    "ageMin": 3,
    "ageMax": 6,
    "title": { "zh": "星际宇航员探秘", "en": "Astronaut Planet Safari" },
    "subtitle": { "zh": "1引导+4闯关 · 太空探索", "en": "1 Guide + 4 Quizzes" },
    "levelTitle": { "zh": "太空岛 · 星际宇航员探秘", "en": "Space Island · Astronaut Safari" }
  },
  "intro": {
    "showcaseImage": "space_astronaut_bear.png",
    "companionImage": "space_saturn_rings.webp",
    "inviteVoice": {
      "zh": "欢迎来到星际基地！按一下确认键，请宇航员小熊登场吧！",
      "en": "Welcome to Space Base! Press OK to meet Astronaut Bear!"
    },
    "inviteAudioKey": "ext_space_explorer_intro",
    "revealVoice": {
      "zh": "你好呀宇航员小熊！再按确认键开始星际探秘吧！",
      "en": "Hello Astronaut Bear! Press OK to start exploring!"
    },
    "revealAudioKey": "ext_space_explorer_reveal"
  },
  "rounds": [
    {
      "id": "ext_space_exp_g1",
      "isGuided": true,
      "badgeImage": "space_saturn_rings.webp",
      "correctId": "saturn_rings",
      "promptAudioKey": "ext_space_exp_g1_prompt",
      "promptTitle": {
        "zh": "跟着选：哪颗星球腰间围着金色大光环？",
        "en": "Follow: Which planet wears golden rings?"
      },
      "spokenPrompt": {
        "zh": "跟着小箭头，找出腰间围着漂亮金色光环的土星吧！",
        "en": "Follow the arrow and pick golden Saturn wearing bright rings!"
      },
      "options": [
        {
          "id": "saturn_rings",
          "image": "space_saturn_rings.webp",
          "label": { "zh": "光环土星", "en": "Ringed Saturn" },
          "spokenName": { "zh": "戴金色光环的土星", "en": "Golden Ringed Saturn" },
          "audioKey": "ext_opt_space_saturn_rings"
        },
        {
          "id": "moon_rover",
          "image": "space_moon_rover.webp",
          "label": { "zh": "月球探测车", "en": "Moon Rover" },
          "spokenName": { "zh": "张开太阳能板的月球探测车", "en": "Solar Moon Rover" },
          "audioKey": "ext_opt_space_moon_rover"
        }
      ]
    },
    {
      "id": "ext_space_exp_q1",
      "isGuided": false,
      "badgeImage": "space_moon_rover.webp",
      "correctId": "moon_rover",
      "promptAudioKey": "ext_space_exp_q1_prompt",
      "promptTitle": {
        "zh": "谁张开蓝色太阳能板在月球表面行驶？",
        "en": "Who rolls on the Moon with blue solar wings?"
      },
      "spokenPrompt": {
        "zh": "飞船降落月球啦！派哪辆装有蓝色太阳能板的月球探测车出发？",
        "en": "We landed on the Moon! Send the wheeled Moon Rover with blue solar wings!"
      },
      "options": [
        {
          "id": "moon_rover",
          "image": "space_moon_rover.webp",
          "label": { "zh": "月球探测车", "en": "Moon Rover" },
          "spokenName": { "zh": "张开太阳能板的月球探测车", "en": "Solar Moon Rover" },
          "audioKey": "ext_opt_space_moon_rover"
        },
        {
          "id": "saturn_rings",
          "image": "space_saturn_rings.webp",
          "label": { "zh": "光环土星", "en": "Ringed Saturn" },
          "spokenName": { "zh": "戴金色光环的土星", "en": "Golden Ringed Saturn" },
          "audioKey": "ext_opt_space_saturn_rings"
        },
        {
          "id": "astronaut_bear",
          "image": "space_astronaut_bear.png",
          "label": { "zh": "宇航员小熊", "en": "Astronaut Bear" },
          "spokenName": { "zh": "戴透明头盔的宇航员小熊", "en": "Astronaut Bear" },
          "audioKey": "ext_opt_space_astronaut_bear"
        }
      ]
    }
  ]
}
```

### 3B. 3-Act Montessori Discovery Pack with Built-In 3D Vector Tokens (Zero Images Needed)

When using built-in tokens from Section 5, option labels and option focus voices are already built into the APK — you only define `intro.*` and `rounds[].prompt*`:

```json
{
  "version": 1,
  "packId": "ext_dino_amber_hunt",
  "gameType": "dino_world",
  "mode": "FOSSIL_DIGGERS",
  "plugin": {
    "id": "ext_dino_amber_hunt",
    "categoryId": "dino",
    "icon": "SPINOSAURUS",
    "rewardSticker": "DINO_EXPLORER",
    "ageMin": 3,
    "ageMax": 6,
    "title": { "zh": "琥珀恐龙探秘", "en": "Amber Dino Hunt" },
    "subtitle": { "zh": "1引导+3闯关", "en": "1 Guide + 3 Quizzes" },
    "levelTitle": { "zh": "恐龙岛 · 琥珀恐龙探秘", "en": "Dino Island · Amber Dino Hunt" }
  },
  "intro": {
    "showcaseArt": "SPINOSAURUS",
    "companionArt": "GOLDEN_AMBER",
    "inviteVoice": { "zh": "按一下确认键，敲开神秘巨型恐龙蛋吧！", "en": "Press OK to hatch the giant dino egg!" },
    "inviteAudioKey": "ext_dino_hunt_intro",
    "revealVoice": { "zh": "哇！背帆棘龙登场啦！再按确认键开始寻宝吧！", "en": "Wow, Spinosaurus is here! Press OK to explore!" },
    "revealAudioKey": "ext_dino_hunt_reveal"
  },
  "rounds": [
    {
      "id": "g1",
      "isGuided": true,
      "badgeArt": "PREHISTORIC_FISH",
      "promptTitle": { "zh": "跟着选：找出背上竖着高高彩帆的背帆棘龙", "en": "Follow: Pick Spinosaurus with a tall sail" },
      "spokenPrompt": { "zh": "跟着小箭头，找出背上竖着彩帆的背帆棘龙吧！", "en": "Follow the arrow and pick Spinosaurus!" },
      "promptAudioKey": "ext_dino_hunt_g1_prompt",
      "options": ["SPINOSAURUS", "TRICERATOPS"],
      "correctArt": "SPINOSAURUS"
    },
    {
      "id": "q1",
      "isGuided": false,
      "badgeArt": "GOLDEN_AMBER",
      "promptTitle": { "zh": "松树树脂变硬包裹小昆虫的是哪颗金色琥珀？", "en": "Which golden gem trapped an ancient bug?" },
      "spokenPrompt": { "zh": "找出把小虫子包在里面的亮晶晶金色琥珀吧！", "en": "Pick the glowing golden amber!" },
      "promptAudioKey": "ext_dino_hunt_q1_prompt",
      "options": ["GOLDEN_AMBER", "FOSSIL_SKULL", "VOLCANO_ISLAND"],
      "correctArt": "GOLDEN_AMBER"
    }
  ]
}
```

- Keep built-in tokens within the matching `gameType`'s art enum (`animal_world` -> `AnimalArtKind`, `vehicle_town` -> `VehicleArtKind`, `dino_world` -> `DinoArtKind`, `veggie_garden` -> `GardenArtKind`, `weather_seasons` -> `WeatherArtKind`), OR use custom image filenames (`"image": "my_art.png"`).

### 3C. Classic 6 Engine Schemas

- **`color_match`**: Manifest points to `"itemsAsset": "color_match/items_fruits.json"` (or a custom external items JSON under `generated_content/color_match/`, where each item can also set `"image": "custom_fruit.png"` and `"audioKey": "ext_item_..."`) plus `"chapters": [{ "id": "ch01", "title": {...}, "questionsAsset": "color_match/packs/<pack>/ch01.json" }]`. Each question has `"mode": "intro" | "practice" | "quiz"`, `"targetItemId"`, `"optionIds"` (2–3 IDs including `targetItemId`), `"showGuideHint"` (`true` on practice), `"promptText"`, `"spokenPrompt"`, `"promptAudioKey"`.
- **`color_mix`**: `"rounds": [{ "id": 1, "leftId": "red", "rightId": "yellow", "resultId": "orange", "optionIds": ["orange", "green", "purple"], "spokenPrompt": {...}, "promptAudioKey": "..." }]`.
- **`number_count`**: `"chapters": [{ "id": "ch1", "title": {...}, "questions": [{ "id": 1, "sheepCount": 3, "options": [2, 3, 4], "spokenPrompt": {...}, "promptAudioKey": "..." }] }]` (`sheepCount` `1..10`, 3 distinct options including `sheepCount`).
- **`number_compare`**: `"rounds": [{ "left": 5, "right": 3, "spokenPrompt": {...}, "promptAudioKey": "..." }]`.
- **`logic_bear_sort`**: Optional `"intro"` (`bodyColor`, `bellyColor`, `inviteVoice`/`inviteAudioKey`, `step1Voice`/`step1AudioKey`, `step2Voice`/`step2AudioKey`) + `"rounds": [{ "id": 1, "bodyColor": "#C97A40", "bellyColor": "#FFF3DF", "initialOrder": ["MEDIUM", "LARGE", "SMALL"], "promptTitle": {...}, "spokenPrompt": {...}, "promptAudioKey": "..." }]`.
- **`music_listen`**: `"rounds": [{ "instrument": "DRUM", "options": ["DRUM", "PIANO", "BELL"], "spokenPrompt": {...}, "promptAudioKey": "..." }]`.

## 4. Custom 3D Clay Transparent Artworks (`generated_content/images/`)

When authoring a theme outside the 148 built-in tokens (e.g. Space, Ocean, Insects, Jobs, Bakery), generate `.png` or `.webp` illustrations under `generated_content/images/<slug>.png`:

1. **Resolution & Format**: `256×256` or `512×512` **RGBA transparent PNG or WebP** (`<= 512px` is decoded at 1:1 into the app's `16 MB LruCache`).
2. **Visual Style Guidelines**:
   - Matte 3D clay / soft vinyl picture-book toy aesthetic with chunky rounded silhouettes for ages 2–6.
   - Key light from upper-left (~10:30), warm highlights, soft shading toward lower-right.
   - Single isolated subject centered with ~10% safe padding, transparent RGBA background (`alpha == 0` in corners), zero baked-in text or frames.

## 5. Complete Catalog of Built-In Vector Tokens & Reward Stickers

- **`StickerId` (`plugin.rewardSticker`, 17 total)**:
  `RAINBOW_BASKET` `MAGIC_CAULDRON` `FLUFFY_SHEEP` `BEAR_TRIO` `MUSIC_DRUM` `PEEK_BUNNY` `SHAPE_CARPENTER` `BERRY_HEDGEHOG` `PATTERN_CAPTAIN` `FOREST_DETECTIVE` `RIVER_CAPTAIN` `MAZE_EXPLORER` `SAFARI_LION` `RESCUE_FIRETRUCK` `DINO_EXPLORER` `VEGGIE_GARDENER` `WEATHER_WIZARD`
- **`AnimalArtKind` (`gameType: "animal_world"`, 35 tokens)**:
  `COW` `PIGGY` `DUCK` `SHEEP` `KITTY` `PUPPY` `HEN` `CHICK` `FROG` `TADPOLE` `LAMB` `PANDA` `BUNNY` `MONKEY` `WHALE` `BEE` `BIRD` `OWL` `ZEBRA` `GIRAFFE` `LADYBUG` `FOOD_BAMBOO` `FOOD_FISH` `FOOD_CARROT` `FOOD_BANANA` `FOOD_BONE` `HOME_OCEAN` `HOME_HIVE` `HOME_NEST` `HOME_POND` `CLUE_ZEBRA_STRIPES` `CLUE_GIRAFFE_SPOTS` `CLUE_LADYBUG_DOTS` `CLUE_DUCK_FOOTPRINT` `CLUE_CAT_PAW`
- **`VehicleArtKind` (`gameType: "vehicle_town"`, 29 tokens)**:
  `CAR` `SCHOOL_BUS` `BICYCLE` `BULLET_TRAIN` `DELIVERY_TRUCK` `AIRPLANE` `HELICOPTER` `SAILBOAT` `STEAM_SHIP` `SUBMARINE` `ROCKET` `FIRE_TRUCK` `AMBULANCE` `POLICE_CAR` `SWEEPER_TRUCK` `EXCAVATOR` `DUMP_TRUCK` `CRANE_TRUCK` `ROAD_ROLLER` `MIXER_TRUCK` `LIGHT_RED_STOP` `LIGHT_YELLOW_WAIT` `LIGHT_GREEN_GO` `ZEBRA_CROSSWALK` `SAFETY_HELMET` `SCENE_SKY_CLOUDS` `SCENE_BLUE_SEA` `SCENE_ASPHALT_ROAD` `SCENE_OUTER_SPACE`
- **`DinoArtKind` (`gameType: "dino_world"`, 28 tokens)**:
  `BRACHIOSAURUS` `TREX` `TRICERATOPS` `STEGOSAURUS` `ANKYLOSAURUS` `PTEROSAUR` `PLESIOSAUR` `SPINOSAURUS` `PARASAUROLOPHUS` `PACHYCEPHALOSAURUS` `MOSASAURUS` `MAIA_MOM` `BABY_DINO_EGG` `SPOTTED_EGG_NEST` `BABY_TRICERATOPS` `BABY_BRACHIO` `FERN_TREE` `TENDER_GRASS` `PREHISTORIC_FISH` `MEAT_DRUMSTICK` `VOLCANO_ISLAND` `BLUE_PREHISTORIC_SEA` `HIGH_CLIFF_SKY` `FOSSIL_SKULL` `FOSSIL_FOOTPRINT` `FOSSIL_SKELETON` `DIG_BRUSH` `GOLDEN_AMBER`
- **`GardenArtKind` (`gameType: "veggie_garden"`, 28 tokens)**:
  `TOMATO` `CARROT` `BROCCOLI` `CORN` `EGGPLANT` `CUCUMBER` `POTATO` `PUMPKIN` `PEA_POD` `WHITE_RADISH` `STRAWBERRY` `WATERMELON` `APPLE` `BANANA` `GRAPES` `ORANGE` `PINEAPPLE` `KIWI` `SLICE_WATERMELON` `SLICE_APPLE_STAR` `SLICE_KIWI` `SLICE_ORANGE` `GROW_UNDERGROUND` `GROW_ORCHARD_TREE` `GROW_GARDEN_VINE` `FOOD_POPCORN` `FOOD_TOMATO_SAUCE` `FOOD_FRUIT_JUICE`
- **`WeatherArtKind` (`gameType: "weather_seasons"`, 28 tokens)**:
  `SUNNY_SUN` `RAINY_CLOUD` `SNOWFLAKE` `WINDY_BREEZE` `FLUFFY_CLOUD` `THUNDER_CLOUD` `RAINBOW_BRIDGE` `FOGGY_MIST` `SPRING_BLOSSOM` `SUMMER_LOTUS` `AUTUMN_MAPLE` `WINTER_PINE` `YELLOW_UMBRELLA` `RAIN_BOOTS` `SUN_STRAW_HAT` `SUNGLASSES` `WINTER_MITTENS` `WOOL_SCARF_HAT` `SPRING_KITE` `SNOWMAN` `HARVEST_BASKET` `SUMMER_ICE_POP` `WATER_VAPOR_SEA` `ICE_CRYSTAL` `THERMOMETER_WARM` `THERMOMETER_COLD` `WIND_VANE` `COZY_SAFE_HOUSE`
- **Built-In `color_match` Fruit Item IDs (`items_fruits.json`)**:
  `red_apple` `yellow_banana` `blue_berry` `green_pear` `orange_fruit` `purple_grape` `pink_strawberry`

## 6. Flexible Companion Audio Workflows (Always Consult the User First!)

**Do NOT assume the user has or wants local `Qwen3-TTS` weights.** First ask which of the 4 audio methods they prefer, then execute the matching workflow below so every file lands in `generated_content/audio/<lang>_<audioKey>.mp3` (which deploys to `/sdcard/Android/data/com.example.tvgame/files/content/audio/<lang>_<audioKey>.mp3`).

> **Supported audio formats & normalization:** `ExternalContentStorage` indexes `.mp3` (preferred), `.ogg`, `.wav`, and `.m4a` by stem (`zh_<audioKey>`, `en_<audioKey>`). When `ffmpeg` is available, normalize all generated/downloaded/recorded clips to `24 kHz` mono `48 kbps` MP3 with `-af "loudnorm=I=-16:TP=-1.5:LRA=11,apad=pad_dur=0.07"`.

### Step 0 — Export the Exact Audio Checklist (`--export-plan`)

After writing the JSON files under `generated_content/`, inspect or export the exact list of required audio keys, spoken texts, and target paths:

```bash
python3 scripts/generate_external_audio.py generated_content --dry-run --export-plan /tmp/audio_plan.json
```

### Method 1 — Zero-MP3 Mode (Instant On-Device Piper ONNX / System TTS)

- **When user chooses**: "Skip custom audio / push immediately."
- **What to do**: Do not generate files under `generated_content/audio/`. Ensure every JSON object has clear localized text (`voicePrompt`, `hubWelcomeVoice`, `inviteVoice`, `revealVoice`, `spokenPrompt`, `spokenName`, `spokenLabel`). Push `generated_content/` directly; the TV speaks via offline Piper ONNX (`zh_CN-huayan-medium` / `en_US-lessac-medium`) or system `TextToSpeech`.

### Method 2 — Cloud / Online TTS Service (Edge-TTS, OpenAI, ElevenLabs, DashScope, Azure, Volcengine)

- **2A. Zero-Key Free Cloud Neural Voice (`edge-tts`)**:
  ```bash
  pip install edge-tts
  python3 scripts/generate_external_audio.py generated_content --backend edge \
    --zh-voice zh-CN-XiaoxiaoNeural --en-voice en-US-AnaNeural
  ```
- **2B. Any User-Preferred Cloud TTS API / CLI (`--backend cmd`)**:
  Ask for their preferred provider / voice (or use the API/CLI already configured in their environment). Pass a shell command reading `$TVGAME_TTS_LANG`, `$TVGAME_TTS_KEY`, `$TVGAME_TTS_TEXT` and writing `$TVGAME_TTS_OUT` (the script automatically runs `ffmpeg` loudnorm + `70 ms` tail pad and writes `generated_content/audio/<lang>_<audioKey>.mp3`):
  ```bash
  # Example hook calling any user cloud TTS script or SDK:
  python3 scripts/generate_external_audio.py generated_content --backend cmd \
    --cmd-template 'python3 my_cloud_tts.py --lang "$TVGAME_TTS_LANG" --text "$TVGAME_TTS_TEXT" --out "$TVGAME_TTS_OUT"'
  ```
  Or download/generate each item from `/tmp/audio_plan.json` directly into `generated_content/audio/<filename>`.

### Method 3 — User-Provided Recordings or Downloaded Audio Files / URLs (Parent / Child Voice)

- **When user chooses**: "I have recorded voice clips / downloaded audio files / URLs."
- **What to do**:
  1. If the user provides URLs, download them to a staging folder (e.g. `/tmp/user_raw_audio/<lang>_<audioKey>.mp3`), or build a JSON mapping `{ "zh_ext_space_hub_welcome": "/path/to/mom_welcome.m4a", ... }`.
  2. Import, normalize (`-16 LUFS` + `70 ms` tail pad), and place them into `generated_content/audio/<lang>_<audioKey>.mp3`:
     ```bash
     python3 scripts/generate_external_audio.py generated_content \
       --backend import --import-src /tmp/user_raw_audio
     ```

### Method 4 — Local Offline Synthesis (`Qwen3-TTS-12Hz-1.7B` Serena Voice or macOS `say`)

- **4A. Built-in `Serena` (`苏瑶`) Voice via Local `llama.cpp` + `Qwen3-TTS-12Hz-1.7B`**:
  ```bash
  brew install llama.cpp ffmpeg
  python3 scripts/generate_external_audio.py generated_content --backend qwen3
  ```
- **4B. Zero-Weight Local macOS `say` System Voice**:
  ```bash
  python3 scripts/generate_external_audio.py generated_content --backend say
  ```

### Final Step — Push to Designated Device Path & Relaunch

```bash
export ANDROID_SERIAL={{TV_ADB}}
./scripts/push_content_dir.sh generated_content
# Equivalent direct adb push for audio only:
# adb -s {{TV_ADB}} shell mkdir -p /sdcard/Android/data/com.example.tvgame/files/content/audio
# adb -s {{TV_ADB}} push generated_content/audio/. /sdcard/Android/data/com.example.tvgame/files/content/audio/
adb -s {{TV_ADB}} shell am force-stop com.example.tvgame
adb -s {{TV_ADB}} shell am start -n com.example.tvgame/.MainActivity
```
