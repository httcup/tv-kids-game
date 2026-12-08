# Level Chapters vs. Content Files

**[简体中文](LEVELS_BY_CHAPTER.zh-CN.md)**

## 1. 4-Tier 120-Day Spiral Curriculum (`DailyCurriculum.kt` · 30 Days/Tier · 330 Daily Session Steps · 9 Islands)

The spiral curriculum in [`DailyCurriculum.kt`](app/src/main/java/com/example/tvgame/data/DailyCurriculum.kt) spans **4 independent age tiers × 30 days = 120 daily blueprints (330 daily steps)** across **9 zero-scroll thematic islands** (`3 × 3` Home Grid, `9 × 2` 17-Sticker Home Wall, `3 × 10` 30-Day Parent Curriculum Map). Full syllabus: [`docs/AGE_CURRICULUM.md`](docs/AGE_CURRICULUM.md).

- **Age 2 Sensory Stage (30 days × 2 steps = 60 steps)**: Peek-a-boo, 5 fruit colors, feeding & dressing pairs, farm animals & tadpole-mom matching, road/sea/sky vehicles & fire trucks, gentle Brachiosaurus & hatching dino eggs, fresh veggies & sweet fruits, sunny/rainy skies & yellow rain umbrellas, and sound windows.
- **Age 3 Sorting & Subitizing Stage (30 days × 3 steps = 90 steps)**: Circle/square/triangle workshop, 7-color rainbow orchard, `1–5` sheep & hedgehog take-N counting, animal diets & cozy homes, rescue heroes & builder trucks, Triceratops armor & dino mom nests, soil/tree/vine botany & fruit cross-sections, and four seasons & outdoor fun.
- **Age 4 Pattern & Relation Stage (30 days × 3 steps = 90 steps)**: Dual-attribute patches, Master Paint Cauldron, `AB/AABB/ABC` pattern trains & life-cycle stories, `6–8` five-frame subitizing & Piaget conservation, animal coats/pawprints & skills, traffic-light safety, Pterosaur/sea reptiles & dino diets, rainbow healthy plates & corn-to-popcorn, and post-rain rainbow water science.
- **Ages 5–6 Logic & Readiness Stage (30 days × 3 steps = 90 steps)**: `1–10` ten-frame pasture, Make-10 & subtraction river boats, Treehouse Sudoku & mirror symmetry, D-pad forest mazes & 3-step coding, space rockets & deep-sea submarines, dinosaur fossil excavation & prehistoric ecology, farm-to-table nutrition & botany fruit slices, and water cycle & junior meteorologist forecasting.

## 2. Built-In Course & Engine Inventory (9 Islands · 197 Registered Plugins · 30 JSON Manifests · 15 Interactive Theater Engines)

| Island (`categoryId`) | Engine(s) | Built-In Courses & Highlights |
| :--- | :--- | :--- |
| **Color Island** (`color`) | `COLOR_LAB` + Multi-Attribute Visual Engines | **33 plugins**: 15 JSON manifests (`color_daily_*`, `color_rainbow_seven`, `color_mix_master`, etc.) + 5 color-shape/mirror stages |
| **Number Island** (`number`) | `COUNT_STOP` · `BOAT_SPLIT` | **31 plugins**: 12 JSON manifests (`1–10` double five-frame sheep meadow, pasture compare) + Hedgehog take-N, Pinecone conservation, Make-5/Make-10 & subtraction boats |
| **Logic Island** (`logic`) | `PEEK_PAIR` · `SHAPE_BUILDER` · `SORT_SPACE` · `PATTERN_TRAIN` · `GRID_SYMMETRY` · `MAZE_MEMORY` | **39 plugins**: Peek-a-boo, shape workshop, dual/triple-attribute detective, 3-bear size sorting, pattern trains, Treehouse Sudoku, mirror wings, D-pad mazes & 3-step coding |
| **Animal Island** (`animal`) | `ANIMAL_WORLD` (`AnimalWorldScreen.kt`) | **18 plugins** (6 hub modes + 12 daily blueprints, 35 3D clay vector artworks): Farm friends, baby & mom, favorite foods, habitats, coats & pawprints, super skills |
| **Vehicle Island** (`vehicle`) | `VEHICLE_TOWN` (`VehicleTownScreen.kt`) | **18 plugins** (6 hub modes + 12 daily blueprints, 29 3D clay vector artworks): Busy road wheels, land/sea/sky, rescue squad, builder trucks, traffic-light safety, rocket & sub fleet |
| **Dino Island** (`dino`) | `DINO_WORLD` (`DinoWorldScreen.kt`) | **14 plugins** (6 hub modes + 8 daily blueprints, 28 3D clay vector artworks): Gentle giants, horns & armor, sky & sea reptiles, dino eggs & babies, dino diets & T-Rex, fossil diggers |
| **Garden Island** (`garden`) | `VEGGIE_GARDEN` (`VeggieGardenScreen.kt`) | **14 plugins** (6 hub modes + 8 daily blueprints, 28 3D clay vector artworks): Crunchy veggies, sweet fruits, soil/vine/tree growth, fruit cross-section slices, rainbow nutrition, farm to table |
| **Weather Island** (`weather`) | `WEATHER_SEASONS` (`WeatherSeasonsScreen.kt`) | **14 plugins** (6 hub modes + 8 daily blueprints, 28 3D clay vector artworks): Sun/rain/wind/snow, four seasons wheel, weather outfits, rainbow & water cycle, season fun, little forecaster |
| **Music Island** (`music`) | `SOUND_WINDOW` + `MusicListen` | **16 plugins**: Animal/farm/weather/vehicle sound windows, fast/slow tempo, high/low pitch, rhythm echo, and 3-instrument listening concerts |

All **1,482** bilingual voice cues (`2,964` `zh_*.mp3` & `en_*.mp3` + `3` modeled instrument files = **`2,967`** `res/raw/` entries) are pre-generated offline using local `llama.cpp` + `Qwen3-TTS-12Hz-1.7B` with the gentle **Serena (`苏瑶`)** storybook voice (`scripts/voices/serena_suyao_ref.wav`).

## 3. External Island, Custom Images & Content Pack Examples (`content_pack_example/` · 1 External "Space Island" + 6 Custom `PNG`/`WebP` Images + 13 Packs + 64 External MP3s)

Push to an Android TV device or emulator via `./scripts/push_example_content_pack.sh --restart` (or `./scripts/push_example_content_pack.sh --space --restart` to sideload the 10th island **Space Island** with custom `PNG`/`WebP` clay illustrations and direct external MP3 audio):

1. `islands/space_island.json` + `images/*.{png,webp}` + `packs/space_{rocket_voyage,sky_station,planet_explorer}_pack_manifest.json` + `audio/*.mp3` (**External 10th Island: Space Island `space`** · 6 custom `256×256` 3D clay `.png`/`.webp` artworks + *Starship Launchpad*, *Solar Sky Station*, and 100%-custom-image *Astronaut Planet Safari* + 64 direct external Serena MP3 cues in `content/audio/`, activating `3 × 3` D-pad Home pagination)
2. `packs/logic_bear_camp_pack_manifest.json` (**Logic Island · Bear Cabin Tea Party** · `logic_bear_sort`, custom 3-beat Honey Bear chair-trial Act 1 + 1 guided + 5 colorful bear-family rounds)
3. `packs/animal_safari_pack_manifest.json` (**Animal Island · Animal Ranger Camp** · `animal_world`, custom Tall Giraffe reveal Act 1 + 1 guided + 5 quiz rounds)
4. `packs/vehicle_mission_pack_manifest.json` (**Vehicle Island · Fleet Dispatch Station** · `vehicle_town`, custom Helicopter rotor launch Act 1 + 1 guided + 5 quiz rounds)
5. `packs/dino_expedition_pack_manifest.json` (**Dino Island · Amber Volcano Dino Camp** · `dino_world`, custom Spinosaurus hatch Act 1 + 1 guided + 5 quiz rounds)
6. `packs/garden_harvest_pack_manifest.json` (**Garden Island · Garden Harvest Food Fest** · `veggie_garden`, custom Pineapple harvest Act 1 + 1 guided + 5 quiz rounds)
7. `packs/weather_observatory_pack_manifest.json` (**Weather Island · Rainbow Sky Observatory** · `weather_seasons`, custom Rainbow reveal Act 1 + 1 guided + 5 quiz rounds)
8. `summer_pack_manifest.json` (Color Island · Summer sample pack)
9. `packs/orchard_feast_pack_manifest.json` (Color Island · 7-fruit harvest pack)
10. `packs/pasture_party_pack_manifest.json` (Number Island · `4–10` double five-frame sheep pack)
11. `packs/forest_symphony_pack_manifest.json` (Music Island · 8-round forest symphony pack)
