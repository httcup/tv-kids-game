package com.example.tvgame.data

import android.content.Context
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ProfileAvatar(val displayName: LocalizedText) {
    BEAR(LocalizedText("小熊", "Bear", "くま", "곰돌이", "Osito", "Ourson")),
    SHEEP(LocalizedText("小羊", "Sheep", "ひつじ", "양", "Oveja", "Mouton")),
    APPLE(LocalizedText("苹果", "Apple", "りんご", "사과", "Manzana", "Pomme")),
    DRUM(LocalizedText("鼓手", "Drummer", "たいこ", "북", "Tambor", "Tambour"))
}

data class ChildProfile(
    val id: String,
    val name: String,
    val age: Int,
    val avatar: ProfileAvatar
)

enum class StickerId(
    val voiceRawKey: String,
    private val titleText: LocalizedText,
    private val islandNameText: LocalizedText,
    private val unlockHintText: LocalizedText,
    private val lockedVoiceText: LocalizedText,
    private val voiceLineText: LocalizedText
) {
    RAINBOW_BASKET(
        voiceRawKey = "sticker_rainbow_basket",
        titleText = LocalizedText("彩虹小果篮", "Rainbow Basket", "にじのバスケット", "무지개 과일바구니", "Cesta Arcoíris", "Panier Arc-en-ciel", "彩虹小果籃", "Giỏ Quả Cầu Vồng", "Cesta Arco-Íris"),
        islandNameText = LocalizedText("颜色岛", "Color Island", "いろの島", "색깔 섬", "Isla Color", "Île Couleurs", "顏色島", "Đảo Màu Sắc", "Ilha das Cores"),
        unlockHintText = LocalizedText("果园认颜色解锁", "Play Color Orchard", "いろの島で解放", "색깔 섬 완료", "Completa Isla Color", "Finis Île Couleurs", "果園認顏色解鎖", "Hoàn thành Đảo Màu Sắc", "Complete a Ilha das Cores"),
        lockedVoiceText = LocalizedText(
            "去颜色岛摘果子，打开百宝箱就能获得彩虹小果篮贴纸啦！",
            "Pick colorful fruits on Color Island and open the treasure chest to unlock Rainbow Basket!"
        ),
        voiceLineText = LocalizedText(
            "哇！获得彩虹小果篮贴纸啦！红黄蓝绿紫，水果真香甜！",
            "Yay! You got the Rainbow Basket sticker! Colorful fruits are so yummy!",
            "やったね！にじのバスケットシールだよ！くだものはおいしいね！",
            "와! 무지개 과일바구니 스티커예요! 알록달록 과일이 정말 맛있어요!",
            "¡Bien! ¡Ganaste la pegatina Cesta Arcoíris!",
            "Super ! Tu as gagné l'autocollant Panier Arc-en-ciel !",
            "哇！獲得彩虹小果籃貼紙啦！紅黃藍綠紫，水果真香甜！",
            "Hoan hô! Bé nhận được nhãn dán Giỏ Quả Cầu Vồng rồi!",
            "Eba! Você ganhou a figurinha Cesta Arco-Íris!"
        )
    ),
    MAGIC_CAULDRON(
        voiceRawKey = "sticker_magic_cauldron",
        titleText = LocalizedText("魔法颜料锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique", "魔法顏料鍋", "Nồi Pha Màu", "Caldeirão Mágico"),
        islandNameText = LocalizedText("颜料魔法锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique", "顏料魔法鍋", "Nồi Pha Màu", "Caldeirão Mágico"),
        unlockHintText = LocalizedText("混色实验解锁", "Mix Magic Colors", "まほうのなべで解放", "마법 물감 솥 완료", "Completa Caldero", "Finis le Chaudron", "混色實驗解鎖", "Hoàn thành Nồi Pha Màu", "Complete o Caldeirão"),
        lockedVoiceText = LocalizedText(
            "去颜色岛玩颜料魔法锅，打开百宝箱就能获得魔法颜料锅贴纸啦！",
            "Mix colors in the Magic Color Pot and open the chest to unlock this sticker!"
        ),
        voiceLineText = LocalizedText(
            "咕嘟咕嘟！获得魔法颜料锅贴纸啦！混色魔法真神奇！",
            "Bubble bubble! You unlocked the Magic Color Pot sticker!",
            "ぐつぐつ！まほうのなべシールをゲットしたよ！",
            "보글보글! 마법 물감 솥 스티커를 받았어요!",
            "¡Glup glup! ¡Ganaste la pegatina Caldero Mágico!",
            "Glouglou ! Tu as gagné l'autocollant Chaudron Magique !",
            "咕嘟咕嘟！獲得魔法顏料鍋貼紙啦！混色魔法真神奇！",
            "Ùng ục! Bé nhận được nhãn dán Nồi Pha Màu kỳ diệu rồi!",
            "Borbulhando! Você ganhou a figurinha Caldeirão Mágico!"
        )
    ),
    FLUFFY_SHEEP(
        voiceRawKey = "sticker_fluffy_sheep",
        titleText = LocalizedText("咩咩小绵羊", "Fluffy Sheep", "ふわふわひつじ", "복슬복슬 양", "Oveja Esponjosa", "Mouton Doux", "咩咩小綿羊", "Cừu Bông Xù", "Ovelhinha Fofa"),
        islandNameText = LocalizedText("数字岛", "Number Island", "かずの島", "숫자 섬", "Isla Números", "Île Nombres", "數字島", "Đảo Số Đếm", "Ilha dos Números"),
        unlockHintText = LocalizedText("数小羊与比多少解锁", "Count Fluffy Sheep", "かずの島で解放", "숫자 섬 완료", "Completa Números", "Finis Île Nombres", "數小羊與比多少解鎖", "Hoàn thành Đảo Số Đếm", "Complete a Ilha dos Números"),
        lockedVoiceText = LocalizedText(
            "去数字岛和小绵羊一起学数数，打开百宝箱就能获得咩咩小绵羊贴纸啦！",
            "Count sheep on Number Island and open the chest to unlock Fluffy Sheep!"
        ),
        voiceLineText = LocalizedText(
            "咩咩咩！获得小绵羊贴纸啦！一二三四五，数数真开心！",
            "Baa baa! You got the Fluffy Sheep sticker! Counting is so much fun!",
            "メェメェ！ふわふわひつじシールだよ！かぞえるのたのしいね！",
            "메에! 복슬복슬 양 스티커를 받았어요! 숫자 세기 정말 재밌어요!",
            "¡Beee! ¡Ganaste la pegatina Oveja Esponjosa!",
            "Bêê ! Tu as gagné l'autocollant Mouton Doux !",
            "咩咩咩！獲得小綿羊貼紙啦！一二三四五，數數真開心！",
            "Be be! Bé nhận được nhãn dán Cừu Bông Xù đáng yêu rồi!",
            "Méé! Você ganhou a figurinha Ovelhinha Fofa!"
        )
    ),
    BEAR_TRIO(
        voiceRawKey = "sticker_bear_trio",
        titleText = LocalizedText("套娃熊宝宝", "Bear Trio", "くまさんトリオ", "곰돌이 삼형제", "Trío de Osos", "Trio d'Ours", "套娃熊寶寶", "Ba Anh Em Gấu", "Trio de Ursinhos"),
        islandNameText = LocalizedText("逻辑岛", "Logic Island", "パズルの島", "논리 섬", "Isla Lógica", "Île Logique", "邏輯島", "Đảo Tư Duy", "Ilha da Lógica"),
        unlockHintText = LocalizedText("比大小与分类箱解锁", "Sort Sizes & Boxes", "パズルの島で解放", "논리 섬 완료", "Completa Lógica", "Finis Île Logique", "比大小與分類箱解鎖", "Hoàn thành Đảo Tư Duy", "Complete a Ilha da Lógica"),
        lockedVoiceText = LocalizedText(
            "去逻辑岛帮三只小熊排排坐，打开百宝箱就能获得套娃熊宝宝贴纸啦！",
            "Help the three bears sort by size on Logic Island to unlock Bear Trio!"
        ),
        voiceLineText = LocalizedText(
            "哇！获得套娃熊宝宝贴纸啦！大中小排好队，你真聪明！",
            "Hooray! You got the Bear Trio sticker! Big, medium, and small!",
            "やった！くまさんトリオのシールだよ！じょうずにならんだね！",
            "우와! 곰돌이 삼형제 스티커예요! 크기대로 정말 잘 줄 세웠어요!",
            "¡Genial! ¡Ganaste la pegatina Trío de Osos!",
            "Bravo ! Tu as gagné l'autocollant Trio d'Ours !",
            "哇！獲得套娃熊寶寶貼紙啦！大中小排好隊，你真聰明！",
            "Tuyệt quá! Bé nhận được nhãn dán Ba Anh Em Gấu rồi!",
            "Viva! Você ganhou a figurinha Trio de Ursinhos!"
        )
    ),
    MUSIC_DRUM(
        voiceRawKey = "sticker_music_drum",
        titleText = LocalizedText("叮咚小鼓手", "Happy Drum", "たのしい太鼓", "신나는 북", "Tambor Feliz", "Tambour Joyeux", "叮咚小鼓手", "Trống Nhỏ Vui Nhộn", "Tambor Feliz"),
        islandNameText = LocalizedText("音乐岛", "Music Island", "おんがくの島", "음악 섬", "Isla Música", "Île Musique", "音樂島", "Đảo Âm Nhạc", "Ilha da Música"),
        unlockHintText = LocalizedText("木窗听音与节奏解锁", "Play Sound Window", "おんがくの島で解放", "음악 섬 완료", "Completa Música", "Finis Île Musique", "木窗聽音與節奏解鎖", "Hoàn thành Đảo Âm Nhạc", "Complete a Ilha da Música"),
        lockedVoiceText = LocalizedText(
            "去音乐岛推开奇妙声音木窗，打开百宝箱就能获得叮咚小鼓手贴纸啦！",
            "Listen closely on Music Island and open the chest to unlock Happy Drum!"
        ),
        voiceLineText = LocalizedText(
            "咚咚咚！获得叮咚小鼓手贴纸啦！你的小耳朵真灵敏！",
            "Boom boom! You unlocked the Happy Drum sticker! Great listening!",
            "ドンドンドン！たのしい太鼓シールだよ！よくきけたね！",
            "둥둥둥! 신나는 북 스티커를 받았어요! 귀가 정말 밝아요!",
            "¡Pom pom! ¡Ganaste la pegatina Tambor Feliz!",
            "Boum boum ! Tu as gagné l'autocollant Tambour Joyeux !",
            "咚咚咚！獲得叮咚小鼓手貼紙啦！你的小耳朵真靈敏！",
            "Tùng tùng! Bé nhận được nhãn dán Trống Nhỏ Vui Nhộn rồi!",
            "Tum tum! Você ganhou a figurinha Tambor Feliz!"
        )
    ),
    PEEK_BUNNY(
        voiceRawKey = "sticker_peek_bunny",
        titleText = LocalizedText("躲猫猫小兔", "Peek-a-Boo Bunny", "いないいないうさぎ", "까꿍 아기토끼", "Conejito Cucú", "Lapin Coucou", "躲貓貓小兔", "Thỏ Con Ú Òa", "Coelhinho Achou"),
        islandNameText = LocalizedText("躲猫猫草丛", "Peek-a-Boo Bush", "かくれんぼの森", "까꿍 풀숲", "Bosque Cucú", "Buisson Coucou", "躲貓貓草叢", "Bụi Cây Ú Òa", "Arbusto Achou"),
        unlockHintText = LocalizedText("拨草躲猫猫配对解锁", "Play Peek-a-Boo", "かくれんぼで解放", "까꿍 놀이 완료", "Juega al Cucú", "Joue à Coucou", "撥草躲貓貓配對解鎖", "Chơi Ú Òa", "Brinque de Achou"),
        lockedVoiceText = LocalizedText(
            "去逻辑岛玩长耳朵躲猫猫与喂胡萝卜，打开百宝箱就能获得躲猫猫小兔贴纸啦！",
            "Play Peek a Boo and feed Little Bunny on Logic Island to unlock Peek a Boo Bunny!"
        ),
        voiceLineText = LocalizedText(
            "蹦蹦跳！获得躲猫猫小兔贴纸啦！长耳朵藏不住，一下就被你找到咯！",
            "Hop hop! You got the Peek-a-Boo Bunny sticker! Those long ears couldn't hide from you!",
            "ぴょんぴょん！いないいないうさぎシールだよ！みつけたね！",
            "깡충깡충! 까꿍 아기토끼 스티커를 받았어요! 긴 귀를 바로 찾았네요!",
            "¡Salta salta! ¡Ganaste la pegatina Conejito Cucú!",
            "Hop hop ! Tu as gagné l'autocollant Lapin Coucou !",
            "蹦蹦跳！獲得躲貓貓小兔貼紙啦！長耳朵藏不住，一下就被你找到咯！",
            "Nhảy nhảy! Bé nhận được nhãn dán Thỏ Con Ú Òa rồi!",
            "Pula pula! Você ganhou a figurinha Coelhinho Achou!"
        )
    ),
    SHAPE_CARPENTER(
        voiceRawKey = "sticker_shape_carpenter",
        titleText = LocalizedText("巧手小木匠", "Shape Builder", "かたち大工さん", "모양 꼬마목수", "Constructor de Formas", "Petit Charpentier", "巧手小木匠", "Thợ Mộc Hình Học", "Construtor de Formas"),
        islandNameText = LocalizedText("森林修理铺", "Shape Workshop", "かたち工房", "모양 수리점", "Taller de Formas", "Atelier des Formes", "森林修理鋪", "Xưởng Hình Học", "Oficina das Formas"),
        unlockHintText = LocalizedText("圆方三角修补拼图解锁", "Fix Shapes & Wings", "かたち修理で解放", "모양 수리 완료", "Repara Formas", "Répare les Formes", "圓方三角修補拼圖解鎖", "Ghép Hình Học", "Monte as Formas"),
        lockedVoiceText = LocalizedText(
            "去逻辑岛修好圆轮子、方窗户和对称翅膀，打开百宝箱就能获得巧手小木匠贴纸啦！",
            "Fix round wheels, square windows, and mirror wings to unlock Shape Builder!"
        ),
        voiceLineText = LocalizedText(
            "叮叮当！获得巧手小木匠贴纸啦！圆轮子、方窗户、尖屋顶，全都修好咯！",
            "Tap tap! You unlocked the Shape Builder sticker! Circles, squares, and triangles fit right in!",
            "トントン！かたち大工さんシールだよ！まる・しかく・さんかくバッチリ！",
            "뚝딱뚝딱! 모양 꼬마목수 스티커예요! 동그라미 네모 세모 척척 고쳤어요!",
            "¡Toc toc! ¡Ganaste la pegatina Constructor de Formas!",
            "Toc toc ! Tu as gagné l'autocollant Petit Charpentier !",
            "叮叮噹！獲得巧手小木匠貼紙啦！圓輪子、方窗戶、尖屋頂，全都修好咯！",
            "Cốc cốc! Bé nhận được nhãn dán Thợ Mộc Hình Học khéo tay rồi!",
            "Toc toc! Você ganhou a figurinha Construtor de Formas!"
        )
    ),
    BERRY_HEDGEHOG(
        voiceRawKey = "sticker_berry_hedgehog",
        titleText = LocalizedText("果果小刺猬", "Berry Hedgehog", "きのみハリネズミ", "열매 고슴도치", "Erizo de Bayas", "Hérisson aux Baies", "果果小刺蝟", "Nhím Con Hái Quả", "Ouriço das Frutinhas"),
        islandNameText = LocalizedText("刺猬果子林", "Berry Woods", "きのみの森", "열매 숲", "Bosque de Bayas", "Bois des Baies", "刺蝟果子林", "Rừng Quả Mọng", "Bosque das Frutinhas"),
        unlockHintText = LocalizedText("刺猬背果与松果阵解锁", "Count Berries & Cones", "ハリネズミで解放", "고슴도치 수세기", "Cuenta Bayas", "Compte les Baies", "刺蝟背果與松果陣解鎖", "Đếm Quả Cùng Nhím", "Conte Frutinhas"),
        lockedVoiceText = LocalizedText(
            "去数字岛帮小刺猬按数背果子、数松果，打开百宝箱就能获得果果小刺猬贴纸啦！",
            "Help Hedgehog count berries and pinecones on Number Island to unlock Berry Hedgehog!"
        ),
        voiceLineText = LocalizedText(
            "沙沙沙！获得果果小刺猬贴纸啦！不多不少背满红果子，数感真棒！",
            "Rustle rustle! You got the Berry Hedgehog sticker! You counted every berry just right!",
            "カサカサ！きのみハリネズミシールだよ！ぴったりかぞえられたね！",
            "사각사각! 열매 고슴도치 스티커를 받았어요! 열매 수를 딱 맞게 세었어요!",
            "¡Bien! ¡Ganaste la pegatina Erizo de Bayas!",
            "Super ! Tu as gagné l'autocollant Hérisson aux Baies !",
            "沙沙沙！獲得果果小刺蝟貼紙啦！不多不少背滿紅果子，數感真棒！",
            "Sột soạt! Bé nhận được nhãn dán Nhím Con Hái Quả giỏi toán rồi!",
            "Eba! Você ganhou a figurinha Ouriço das Frutinhas!"
        )
    ),
    PATTERN_CAPTAIN(
        voiceRawKey = "sticker_pattern_captain",
        titleText = LocalizedText("规律小火车长", "Pattern Captain", "きまり列車長", "규칙 꼬마기관사", "Capitán del Tren", "Chef du Train", "規律小火車長", "Trưởng Tàu Quy Luật", "Capitão do Trem"),
        islandNameText = LocalizedText("规律小火车", "Pattern Train", "きまり列車", "규칙 기차", "Tren de Patrones", "Train des Suites", "規律小火車", "Đoàn Tàu Quy Luật", "Trem dos Padrões"),
        unlockHintText = LocalizedText("开规律小火车接龙解锁", "Drive Pattern Train", "きまり列車で解放", "규칙 기차 완료", "Guía el Tren", "Conduis le Train", "開規律小火車接龍解鎖", "Lái Tàu Quy Luật", "Guie o Trem"),
        lockedVoiceText = LocalizedText(
            "去逻辑岛开嘟嘟规律小火车接好车厢，打开百宝箱就能获得规律小火车长贴纸啦！",
            "Connect the cars on the Pattern Train and open the chest to unlock Pattern Captain!"
        ),
        voiceLineText = LocalizedText(
            "呜呜咔嚓！获得规律小火车长贴纸啦！车厢按规律排得整整齐齐，出发咯！",
            "Choo choo! You unlocked the Pattern Captain sticker! All aboard the rainbow pattern train!",
            "ポッポー！きまり列車長シールだよ！じゅんばん通りにしゅっぱつ進行！",
            "칙칙폭폭! 규칙 꼬마기관사 스티커예요! 규칙대로 기차가 출발해요!",
            "¡Chu chu! ¡Ganaste la pegatina Capitán del Tren!",
            "Tchou tchou ! Tu as gagné l'autocollant Chef du Train !",
            "嗚嗚咔嚓！獲得規律小火車長貼紙啦！車廂按規律排得整整齊齊，出發咯！",
            "Xình xịch! Bé nhận được nhãn dán Trưởng Tàu Quy Luật rồi!",
            "Piui! Você ganhou a figurinha Capitão do Trem!"
        )
    ),
    FOREST_DETECTIVE(
        voiceRawKey = "sticker_forest_detective",
        titleText = LocalizedText("森林小侦探", "Forest Detective", "もりの名探偵", "숲속 꼬마탐정", "Detective del Bosque", "Détective Forêt", "森林小偵探", "Thám Tử Rừng Xanh", "Detetive da Floresta"),
        islandNameText = LocalizedText("侦探树屋", "Detective Treehouse", "たんていツリーハウス", "탐정 나무집", "Casa Detective", "Cabane Détective", "偵探樹屋", "Nhà Cây Thám Tử", "Casa do Detetive"),
        unlockHintText = LocalizedText("影子侦探与树屋数独解锁", "Solve Clues & Sudoku", "影と数独で解放", "그림자·스도쿠 추리", "Resuelve Pistas", "Résous les Indices", "影子偵探與樹屋數獨解鎖", "Giải Đố Bóng & Sudoku", "Resolva Pistas"),
        lockedVoiceText = LocalizedText(
            "去逻辑岛找影子线索、闯树屋数独，打开百宝箱就能获得森林小侦探贴纸啦！",
            "Solve shadow mysteries and Treehouse Sudoku to unlock Forest Detective!"
        ),
        voiceLineText = LocalizedText(
            "咔嚓发现线索！获得森林小侦探贴纸啦！火眼金睛，什么秘密都难不倒你！",
            "Case solved! You got the Forest Detective sticker! Nothing escapes your sharp eyes!",
            "きらり推理成功！もりの名探偵シールだよ！どんなヒントも見逃さないね！",
            "반짝 추리 성공! 숲속 꼬마탐정 스티커예요! 숨은 단서를 척척 찾아냈어요!",
            "¡Caso resuelto! ¡Ganaste la pegatina Detective del Bosque!",
            "Mystère résolu ! Tu as gagné l'autocollant Détective Forêt !",
            "咔嚓發現線索！獲得森林小偵探貼紙啦！火眼金睛，什麼秘密都難不倒你！",
            "Tìm ra manh mối rồi! Bé nhận được nhãn dán Thám Tử Rừng Xanh tài ba!",
            "Mistério resolvido! Você ganhou a figurinha Detetive da Floresta!"
        )
    ),
    RIVER_CAPTAIN(
        voiceRawKey = "sticker_river_captain",
        titleText = LocalizedText("渡河小船长", "River Boat Captain", "かわの船長さん", "강물 꼬마선장", "Capitán del Río", "Capitaine Rivière", "渡河小船長", "Thuyền Trưởng Nhí", "Capitão do Barquinho"),
        islandNameText = LocalizedText("渡河小木船", "River Number Boat", "かずのボート", "숫자 통나무배", "Barco del Río", "Bateau des Nombres", "渡河小木船", "Thuyền Gỗ Qua Sông", "Barquinho do Rio"),
        unlockHintText = LocalizedText("木船凑五凑十渡河解锁", "Sail Make-5 & Make-10", "ボートで解放", "통나무배 모으기 완료", "Navega el Barco", "Navigue le Bateau", "木船湊五湊十渡河解鎖", "Chèo Thuyền Gộp Số", "Navegue o Barquinho"),
        lockedVoiceText = LocalizedText(
            "去数字岛开渡河小木船凑满五和十，打开百宝箱就能获得渡河小船长贴纸啦！",
            "Fill the Make Five and Make Ten river boats on Number Island to unlock River Boat Captain!"
        ),
        voiceLineText = LocalizedText(
            "扬帆起航！获得渡河小船长贴纸啦！凑五凑十算得又快又准，开船咯！",
            "Anchors aweigh! You unlocked the River Boat Captain sticker! Make five, make ten, full speed ahead!",
            "しゅっこう！かわの船長さんシールだよ！5と10のけいさんバッチリだね！",
            "출항이다! 강물 꼬마선장 스티커를 받았어요! 가르기와 모으기 박사님이에요!",
            "¡A navegar! ¡Ganaste la pegatina Capitán del Río!",
            "À l'abordage ! Tu as gagné l'autocollant Capitaine Rivière !",
            "揚帆起航！獲得渡河小船長貼紙啦！湊五湊十算得又快又準，開船咯！",
            "Căng buồm ra khơi! Bé nhận được nhãn dán Thuyền Trưởng Nhí rồi!",
            "Zarpar! Você ganhou a figurinha Capitão do Barquinho!"
        )
    ),
    MAZE_EXPLORER(
        voiceRawKey = "sticker_maze_explorer",
        titleText = LocalizedText("迷宫小探险家", "Maze Explorer", "めいろ探検家", "미로 꼬마탐험가", "Explorador Laberinto", "Explorateur Labyrinthe", "迷宮小探險家", "Nhà Thám Hiểm Mê Cung", "Explorador do Labirinto"),
        islandNameText = LocalizedText("森林寻宝迷宫", "Honey Maze", "もりのめいろ", "숲속 보물 미로", "Laberinto Miel", "Labyrinthe Miel", "森林尋寶迷宮", "Mê Cung Mật Ong", "Labirinto do Mel"),
        unlockHintText = LocalizedText("方向键迷宫与记订单解锁", "Clear Maze & Memory", "めいろで解放", "미로·기억 완료", "Cruza el Laberinto", "Traverse le Labyrinthe", "方向鍵迷宮與記訂單解鎖", "Vượt Mê Cung & Nhớ Đơn", "Vença o Labirinto"),
        lockedVoiceText = LocalizedText(
            "去逻辑岛闯方向键迷宫和松鼠小超市，打开百宝箱就能获得迷宫小探险家贴纸啦！",
            "Guide Bear through the forest maze and Squirrel Shop to unlock Maze Explorer!"
        ),
        voiceLineText = LocalizedText(
            "叮咚寻宝成功！获得迷宫小探险家贴纸啦！记得牢、走得准，金蜂蜜归你咯！",
            "Treasure found! You unlocked the Maze Explorer sticker! Smart memory and super navigation!",
            "たからもの発見！めいろ探検家シールだよ！道順もおぼえるのも大成功！",
            "보물 발견! 미로 꼬마탐험가 스티커예요! 길 찾기와 기억력 모두 최고예요!",
            "¡Tesoro hallado! ¡Ganaste la pegatina Explorador Laberinto!",
            "Trésor trouvé ! Tu as gagné l'autocollant Explorateur Labyrinthe !",
            "叮咚尋寶成功！獲得迷宮小探險家貼紙啦！記得牢、走得準，金蜂蜜歸你咯！",
            "Tìm thấy kho báu! Bé nhận được nhãn dán Nhà Thám Hiểm Mê Cung rồi!",
            "Tesouro encontrado! Você ganhou a figurinha Explorador do Labirinto!"
        )
    ),
    SAFARI_LION(
        voiceRawKey = "sticker_safari_lion",
        titleText = LocalizedText("动物小博士", "Animal Ranger", "どうぶつ博士", "동물 꼬마박사", "Explorador Animal", "Ami des Animaux", "動物小博士", "Bác Sĩ Thú Nhỏ", "Amigo dos Animais"),
        islandNameText = LocalizedText("动物岛", "Animal Island", "どうぶつの島", "동물 섬", "Isla Animal", "Île Animaux", "動物島", "Đảo Động Vật", "Ilha dos Animais"),
        unlockHintText = LocalizedText("动物岛认识小动物解锁", "Explore Animal Island", "どうぶつの島で解放", "동물 섬 완료", "Explora Isla Animal", "Finis Île Animaux", "動物島認識小動物解鎖", "Khám phá Đảo Động Vật", "Complete a Ilha dos Animais"),
        lockedVoiceText = LocalizedText(
            "去动物岛认识可爱的小动物、找妈妈和动物家园，打开百宝箱就能获得动物小博士贴纸啦！",
            "Meet cute animals, find animal moms, and explore homes on Animal Island to unlock Animal Ranger!"
        ),
        voiceLineText = LocalizedText(
            "嗷呜真神气！获得动物小博士贴纸啦！农场森林和大海的动物好朋友全都认识你咯！",
            "Roar hooray! You unlocked the Animal Ranger sticker! Every farm, forest, and ocean friend loves you!",
            "ガオー！どうぶつ博士シールだよ！いろんな動物となかよしになれたね！",
            "어흥 멋져요! 동물 꼬마박사 스티커예요! 농장과 숲속 동물 친구들을 모두 알게 됐어요!",
            "¡Grrr genial! ¡Ganaste la pegatina Explorador Animal!",
            "Bravo ! Tu as gagné l'autocollant Ami des Animaux !",
            "嗷嗚真神氣！獲得動物小博士貼紙啦！農場森林和大海的動物好朋友全都認識你咯！",
            "Gào vui quá! Bé nhận được nhãn dán Bác Sĩ Thú Nhỏ rồi!",
            "Uau! Você ganhou a figurinha Amigo dos Animais!"
        )
    ),
    RESCUE_FIRETRUCK(
        voiceRawKey = "sticker_rescue_firetruck",
        titleText = LocalizedText("救援小车长", "Rescue Captain", "レスキュー隊長", "출동 꼬마대장", "Capitán Rescate", "Capitaine Secours", "救援小車長", "Đội Trưởng Xe Cứu Hộ", "Capitão Resgate"),
        islandNameText = LocalizedText("交通岛", "Vehicle Island", "のりものの島", "탈것 섬", "Isla Vehículos", "Île Véhicules", "交通島", "Đảo Xe Cộ", "Ilha dos Veículos"),
        unlockHintText = LocalizedText("交通岛认识车船飞机解锁", "Explore Vehicle Island", "のりものの島で解放", "탈것 섬 완료", "Explora Vehículos", "Finis Île Véhicules", "交通島認識車船飛機解鎖", "Khám phá Đảo Xe Cộ", "Complete a Ilha dos Veículos"),
        lockedVoiceText = LocalizedText(
            "去交通岛认识消防车、工程车、轮船和大飞机，打开百宝箱就能获得救援小车长贴纸啦！",
            "Drive fire trucks, diggers, boats, and airplanes on Vehicle Island to unlock Rescue Captain!"
        ),
        voiceLineText = LocalizedText(
            "哔呜哔呜出发啦！获得救援小车长贴纸啦！陆海空车队随时听候你的指挥！",
            "Wee-oo wee-oo! You unlocked the Rescue Captain sticker! Land, sea, and sky vehicles are ready to roll!",
            "ウーカンカン！レスキュー隊長シールだよ！のりもの大集合、しゅっぱつ進行！",
            "삐뽀삐뽀 출동! 출동 꼬마대장 스티커를 받았어요! 육해공 탈것들이 모두 모였어요!",
            "¡Uii-uuu! ¡Ganaste la pegatina Capitán Rescate!",
            "Pin-pon ! Tu as gagné l'autocollant Capitaine Secours !",
            "嗶嗚嗶嗚出發啦！獲得救援小車長貼紙啦！陸海空車隊隨時聽候你的指揮！",
            "Bíp bíp xuất phát! Bé nhận được nhãn dán Đội Trưởng Xe Cứu Hộ rồi!",
            "Bi-bi! Você ganhou a figurinha Capitão Resgate!"
        )
    ),
    DINO_EXPLORER(
        voiceRawKey = "sticker_dino_explorer",
        titleText = LocalizedText("恐龙小专家", "Dino Explorer", "きょうりゅう博士", "공룡 꼬마박사", "Explorador Dino", "Explorateur Dino", "恐龍小專家", "Nhà Thám Hiểm Khủng Long", "Explorador de Dinos"),
        islandNameText = LocalizedText("恐龙岛", "Dinosaur Island", "きょうりゅうの島", "공룡 섬", "Isla Dinosaurio", "Île Dinosaures", "恐龍島", "Đảo Khủng Long", "Ilha dos Dinossauros"),
        unlockHintText = LocalizedText("恐龙岛认识恐龙与化石解锁", "Explore Dinosaur Island", "きょうりゅうの島で解放", "공룡 섬 완료", "Explora Dinosaurios", "Finis Île Dinosaures", "恐龍島認識恐龍與化石解鎖", "Khám phá Đảo Khủng Long", "Complete a Ilha dos Dinossauros"),
        lockedVoiceText = LocalizedText(
            "去恐龙岛孵化恐龙蛋、认识霸王龙三角龙和恐龙化石，打开百宝箱就能获得恐龙小专家贴纸啦！",
            "Hatch dino eggs, meet T-Rex and Triceratops, and dig fossils on Dinosaur Island to unlock Dino Explorer!"
        ),
        voiceLineText = LocalizedText(
            "咔嚓破壳啦！获得恐龙小专家贴纸啦！长脖子腕龙、三角龙和霸王龙都和你做好朋友咯！",
            "Crack roar! You unlocked the Dino Explorer sticker! Brachiosaurus, Triceratops, and T-Rex are your dino buddies!",
            "パカッガオー！きょうりゅう博士シールだよ！恐竜たちとなかよしになれたね！",
            "우드득 어흥! 공룡 꼬마박사 스티커예요! 멋진 공룡 친구들을 모두 알게 됐어요!",
            "¡Grrr genial! ¡Ganaste la pegatina Explorador Dino!",
            "Bravo ! Tu as gagné l'autocollant Explorateur Dino !",
            "咔嚓破殼啦！獲得恐龍小專家貼紙啦！長脖子腕龍、三角龍和霸王龍都和你做好朋友咯！",
            "Rắc gào! Bé nhận được nhãn dán Nhà Thám Hiểm Khủng Long rồi!",
            "Uau! Você ganhou a figurinha Explorador de Dinos!"
        )
    ),
    VEGGIE_GARDENER(
        voiceRawKey = "sticker_veggie_gardener",
        titleText = LocalizedText("蔬果小园丁", "Garden Chef", "やさい畑の名人", "채소과일 꼬마농부", "Chef de la Huerta", "Petit Jardinier", "蔬果小園丁", "Nông Dân Rau Quả", "Pequeno Jardineiro"),
        islandNameText = LocalizedText("蔬果岛", "Garden Island", "やさいと果物の島", "채소과일 섬", "Isla Huerta", "Île Potager", "蔬果島", "Đảo Rau Quả", "Ilha da Horta"),
        unlockHintText = LocalizedText("蔬果岛采摘蔬菜水果解锁", "Explore Garden Island", "やさいの島で解放", "채소과일 섬 완료", "Explora la Huerta", "Finis Île Potager", "蔬果島採摘蔬菜水果解鎖", "Khám phá Đảo Rau Quả", "Complete a Ilha da Horta"),
        lockedVoiceText = LocalizedText(
            "去蔬果岛认识新鲜蔬菜、香甜水果和植物生长的秘密，打开百宝箱就能获得蔬果小园丁贴纸啦！",
            "Harvest crunchy veggies and sweet fruits on Garden Island to unlock Garden Chef!"
        ),
        voiceLineText = LocalizedText(
            "大丰收啦！获得蔬果小园丁贴纸啦！红番茄、甜玉米、脆西兰花，不挑食身体棒！",
            "Harvest hooray! You unlocked the Garden Chef sticker! Fresh veggies and sweet fruits help you grow strong!",
            "大豊作！やさい畑の名人シールだよ！やさいもくだものも大好きだね！",
            "풍년이다! 채소과일 꼬마농부 스티커를 받았어요! 골고루 먹으면 튼튼해져요!",
            "¡Qué rica cosecha! ¡Ganaste la pegatina Chef de la Huerta!",
            "Super récolte ! Tu as gagné l'autocollant Petit Jardinier !",
            "大豐收啦！獲得蔬果小園丁貼紙啦！紅番茄、甜玉米、脆西蘭花，不挑食身體棒！",
            "Mùa màng bội thu! Bé nhận được nhãn dán Nông Dân Rau Quả rồi!",
            "Colheita feliz! Você ganhou a figurinha Pequeno Jardineiro!"
        )
    ),
    WEATHER_WIZARD(
        voiceRawKey = "sticker_weather_wizard",
        titleText = LocalizedText("气象小博士", "Weather Wizard", "おてんき博士", "날씨 꼬마박사", "Mago del Clima", "Expert Météo", "氣象小博士", "Tiến Sĩ Thời Tiết", "Mago do Clima"),
        islandNameText = LocalizedText("天气岛", "Weather Island", "おてんきの島", "날씨계절 섬", "Isla del Clima", "Île Météo", "天氣島", "Đảo Thời Tiết", "Ilha do Clima"),
        unlockHintText = LocalizedText("天气岛探索四季与彩虹解锁", "Explore Weather Island", "おてんきの島で解放", "날씨계절 섬 완료", "Explora el Clima", "Finis Île Météo", "天氣島探索四季與彩虹解鎖", "Khám phá Đảo Thời Tiết", "Complete a Ilha do Clima"),
        lockedVoiceText = LocalizedText(
            "去天气岛观察晴雨风雪、春夏秋冬和彩虹科学，打开百宝箱就能获得气象小博士贴纸啦！",
            "Discover sunny skies, raindrops, rainbows, and the four seasons on Weather Island to unlock Weather Wizard!"
        ),
        voiceLineText = LocalizedText(
            "阳光彩虹出现啦！获得气象小博士贴纸啦！春夏秋冬晴雨风雪，大自然的秘密你都懂咯！",
            "Sunshine and rainbows! You unlocked the Weather Wizard sticker! Sun, rain, snow, and four seasons are your playground!",
            "きらきら虹だ！おてんき博士シールだよ！春夏秋冬のおてんきバッチリだね！",
            "반짝 무지개다! 날씨 꼬마박사 스티커예요! 사계절과 날씨 비밀을 척척 알아요!",
            "¡Sol y arcoíris! ¡Ganaste la pegatina Mago del Clima!",
            "Soleil et arc-en-ciel ! Tu as gagné l'autocollant Expert Météo !",
            "陽光彩虹出現啦！獲得氣象小博士貼紙啦！春夏秋冬晴雨風雪，大自然的秘密你都懂咯！",
            "Cầu vồng rực rỡ! Bé nhận được nhãn dán Tiến Sĩ Thời Tiết rồi!",
            "Sol e arco-íris! Você ganhou a figurinha Mago do Clima!"
        )
    );

    private val slug: String
        get() = voiceRawKey.removePrefix("sticker_")

    val titleRawKey: String
        get() = "sticker_title_$slug"

    val hintRawKey: String
        get() = "sticker_hint_$slug"

    val lockedRawKey: String
        get() = "sticker_locked_$slug"

    fun title(lang: AppLanguage): String = titleText.get(lang)
    fun islandName(lang: AppLanguage): String = islandNameText.get(lang)
    fun unlockHint(lang: AppLanguage): String = unlockHintText.get(lang)
    fun lockedVoice(lang: AppLanguage): String = lockedVoiceText.get(lang)
    fun voiceLine(lang: AppLanguage): String = voiceLineText.get(lang)
}

data class KidsProgress(
    val profiles: List<ChildProfile> = emptyList(),
    val activeProfile: ChildProfile = ChildProfile("child_1", "小熊宝宝", 4, ProfileAvatar.BEAR),
    val unlockedStickers: Set<StickerId> = emptySet(),
    val totalStars: Int = 0,
    val completedPlugins: Set<String> = emptySet(),
    val lastDailyDate: String? = null,
    val lastDailyPluginId: String? = null,
    val lastDailyStepsDone: Int = 0,
    val language: AppLanguage = AppLanguage.fromCode(null)
) {
    fun todayLessonPlan(todayDate: String = DailyCurriculum.currentDateKey()): TodayLessonPlan =
        DailyCurriculum.resolveTodayPlan(
            completedPlugins = completedPlugins,
            lastDailyDate = lastDailyDate,
            lastDailyPluginId = lastDailyPluginId,
            lastDailyStepsDone = lastDailyStepsDone,
            childAge = activeProfile.age,
            todayDate = todayDate
        )
}

/**
 * 家庭多孩子档案 + 独立星星/贴纸进度 + 每日 3 小节连播进度存储
 */
class KidsProgressStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _progress = MutableStateFlow(loadState())
    val progress: StateFlow<KidsProgress> = _progress.asStateFlow()

    private fun loadState(): KidsProgress {
        val profiles = loadProfiles()
        val activeId = prefs.getString(KEY_ACTIVE_PROFILE, null) ?: profiles.first().id
        val activeProfile = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
        val lang = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))
        return buildProgress(profiles, activeProfile, lang)
    }

    private fun buildProgress(
        profiles: List<ChildProfile>,
        active: ChildProfile,
        language: AppLanguage
    ): KidsProgress {
        val prefix = "p_${active.id}_"
        val stickerNames = prefs.getStringSet("${prefix}stickers", emptySet()).orEmpty()
        val stickers = stickerNames.mapNotNull { runCatching { StickerId.valueOf(it) }.getOrNull() }.toSet()
        val totalStars = prefs.getInt("${prefix}stars", 0)
        val completed = prefs.getStringSet("${prefix}plugins", emptySet()).orEmpty()
        val lastDailyDate = prefs.getString("${prefix}daily_date", null)
        val lastDailyPlugin = prefs.getString("${prefix}daily_plugin", null)
        val lastDailySteps = prefs.getInt("${prefix}daily_steps", 0)
        return KidsProgress(
            profiles = profiles,
            activeProfile = active,
            unlockedStickers = stickers,
            totalStars = totalStars,
            completedPlugins = completed,
            lastDailyDate = lastDailyDate,
            lastDailyPluginId = lastDailyPlugin,
            lastDailyStepsDone = lastDailySteps,
            language = language
        )
    }

    private fun loadProfiles(): List<ChildProfile> {
        val raw = prefs.getString(KEY_PROFILES_LIST, null)
        if (raw.isNullOrBlank()) {
            val defaultProfiles = listOf(
                ChildProfile("child_1", "小熊宝宝", 4, ProfileAvatar.BEAR)
            )
            saveProfiles(defaultProfiles)
            return defaultProfiles
        }
        val parsed = raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 4) {
                val avatar = runCatching { ProfileAvatar.valueOf(parts[3]) }.getOrDefault(ProfileAvatar.BEAR)
                val age = parts[2].toIntOrNull()?.coerceIn(2, 6) ?: 4
                ChildProfile(id = parts[0], name = parts[1], age = age, avatar = avatar)
            } else {
                null
            }
        }
        return parsed.ifEmpty { listOf(ChildProfile("child_1", "小熊宝宝", 4, ProfileAvatar.BEAR)) }
    }

    private fun saveProfiles(profiles: List<ChildProfile>) {
        val encoded = profiles.joinToString(";") { "${it.id}|${it.name}|${it.age}|${it.avatar.name}" }
        prefs.edit().putString(KEY_PROFILES_LIST, encoded).apply()
    }

    fun selectProfile(profileId: String) {
        val current = _progress.value
        val target = current.profiles.firstOrNull { it.id == profileId } ?: return
        prefs.edit().putString(KEY_ACTIVE_PROFILE, target.id).apply()
        _progress.value = buildProgress(current.profiles, target, current.language)
    }

    fun addProfile(avatar: ProfileAvatar, age: Int): ChildProfile {
        val current = _progress.value
        val nextIndex = current.profiles.size + 1
        val nickname = "${avatar.displayName.get(current.language)} #$nextIndex"
        val newProfile = ChildProfile(
            id = "child_${System.currentTimeMillis()}",
            name = nickname,
            age = age.coerceIn(2, 6),
            avatar = avatar
        )
        val updatedList = current.profiles + newProfile
        saveProfiles(updatedList)
        prefs.edit().putString(KEY_ACTIVE_PROFILE, newProfile.id).apply()
        _progress.value = buildProgress(updatedList, newProfile, current.language)
        return newProfile
    }

    fun updateProfileAge(profileId: String, newAge: Int) {
        val current = _progress.value
        val clampedAge = newAge.coerceIn(2, 6)
        val updatedList = current.profiles.map { profile ->
            if (profile.id == profileId) profile.copy(age = clampedAge) else profile
        }
        saveProfiles(updatedList)
        val updatedActive = updatedList.firstOrNull { it.id == current.activeProfile.id } ?: updatedList.first()
        _progress.value = buildProgress(updatedList, updatedActive, current.language)
    }

    fun deleteProfile(profileId: String): Boolean {
        val current = _progress.value
        if (current.profiles.size <= 1) return false
        val updatedList = current.profiles.filterNot { it.id == profileId }
        if (updatedList.size == current.profiles.size) return false

        val prefix = "p_${profileId}_"
        prefs.edit()
            .remove("${prefix}stickers")
            .remove("${prefix}plugins")
            .remove("${prefix}stars")
            .remove("${prefix}daily_date")
            .remove("${prefix}daily_plugin")
            .remove("${prefix}daily_steps")
            .apply()

        saveProfiles(updatedList)
        val nextActive = if (current.activeProfile.id == profileId) {
            updatedList.first()
        } else {
            updatedList.firstOrNull { it.id == current.activeProfile.id } ?: updatedList.first()
        }
        prefs.edit().putString(KEY_ACTIVE_PROFILE, nextActive.id).apply()
        _progress.value = buildProgress(updatedList, nextActive, current.language)
        return true
    }

    fun isOnboardingComplete(): Boolean =
        prefs.getBoolean(KEY_ONBOARDING_DONE, false)

    /**
     * First launch: language + child age (creates first profile). Marks onboarding done.
     */
    fun completeFirstLaunch(language: AppLanguage, age: Int, avatar: ProfileAvatar = ProfileAvatar.BEAR) {
        val clampedAge = age.coerceIn(2, 6)
        val name = avatar.displayName.get(language)
        val profile = ChildProfile(
            id = "child_1",
            name = name,
            age = clampedAge,
            avatar = avatar
        )
        saveProfiles(listOf(profile))
        prefs.edit()
            .putString(KEY_ACTIVE_PROFILE, profile.id)
            .putString(KEY_LANGUAGE, language.code)
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()
        _progress.value = buildProgress(listOf(profile), profile, language)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _progress.value = _progress.value.copy(language = language)
    }

    /**
     * 记录「每日 3 小节连播包」中的某一小节完成：
     * - 绑定当日 `daily_date` 与 `primaryPluginId`，并将当日已完成节数推进到 `max(existing, completedStepsCount)`；
     * - 同时累计星星、贴纸与小节关卡完成集合，中途退出回首页也可随时断点续学。
     */
    fun recordDailyStepComplete(
        primaryPluginId: String,
        completedStepsCount: Int,
        stepPluginId: String,
        stickersToUnlock: Set<StickerId>,
        starsEarned: Int,
        todayDate: String = DailyCurriculum.currentDateKey()
    ) {
        val current = _progress.value
        val prefix = "p_${current.activeProfile.id}_"
        val newStickers = current.unlockedStickers + stickersToUnlock
        val newCompleted = if (DailyCurriculum.recordsAsCompletedLesson(stepPluginId, primaryPluginId)) {
            current.completedPlugins + stepPluginId
        } else {
            current.completedPlugins
        }
        val newTotalStars = current.totalStars + starsEarned

        val prevStepsForToday = if (current.lastDailyDate == todayDate && current.lastDailyPluginId == primaryPluginId) {
            current.lastDailyStepsDone
        } else {
            0
        }
        val updatedSteps = maxOf(prevStepsForToday, completedStepsCount)

        prefs.edit()
            .putStringSet("${prefix}stickers", newStickers.map { it.name }.toSet())
            .putStringSet("${prefix}plugins", newCompleted)
            .putInt("${prefix}stars", newTotalStars)
            .putString("${prefix}daily_date", todayDate)
            .putString("${prefix}daily_plugin", primaryPluginId)
            .putInt("${prefix}daily_steps", updatedSteps)
            .apply()

        _progress.value = current.copy(
            unlockedStickers = newStickers,
            totalStars = newTotalStars,
            completedPlugins = newCompleted,
            lastDailyDate = todayDate,
            lastDailyPluginId = primaryPluginId,
            lastDailyStepsDone = updatedSteps
        )
    }

    /**
     * 自由选岛单关完成记录（若恰好在分岛完成了今日主课的第 1 节，也自动记入当日进度 1/3）
     */
    fun recordPluginComplete(
        pluginId: String,
        sticker: StickerId,
        starsEarned: Int,
        todayDate: String = DailyCurriculum.currentDateKey()
    ) {
        val current = _progress.value
        val planBefore = current.todayLessonPlan(todayDate)
        val prefix = "p_${current.activeProfile.id}_"
        val newStickers = current.unlockedStickers + sticker
        val newCompleted = current.completedPlugins + pluginId
        val newTotalStars = current.totalStars + starsEarned

        val matchesTodayPrimary =
            DailyCurriculum.canonicalId(pluginId) in DailyCurriculum.equivalentPluginIds(planBefore.todayPluginId)
        val updatedDailyDate: String?
        val updatedDailyPlugin: String?
        val updatedDailySteps: Int

        if (matchesTodayPrimary) {
            updatedDailyDate = todayDate
            updatedDailyPlugin = planBefore.todayPluginId
            val prev = if (current.lastDailyDate == todayDate) current.lastDailyStepsDone else 0
            updatedDailySteps = maxOf(prev, 1)
        } else {
            updatedDailyDate = current.lastDailyDate
            updatedDailyPlugin = current.lastDailyPluginId
            updatedDailySteps = current.lastDailyStepsDone
        }

        val editor = prefs.edit()
            .putStringSet("${prefix}stickers", newStickers.map { it.name }.toSet())
            .putStringSet("${prefix}plugins", newCompleted)
            .putInt("${prefix}stars", newTotalStars)
        if (updatedDailyDate != null && updatedDailyPlugin != null) {
            editor.putString("${prefix}daily_date", updatedDailyDate)
            editor.putString("${prefix}daily_plugin", updatedDailyPlugin)
            editor.putInt("${prefix}daily_steps", updatedDailySteps)
        }
        editor.apply()

        _progress.value = current.copy(
            unlockedStickers = newStickers,
            totalStars = newTotalStars,
            completedPlugins = newCompleted,
            lastDailyDate = updatedDailyDate,
            lastDailyPluginId = updatedDailyPlugin,
            lastDailyStepsDone = updatedDailySteps
        )
    }

    /**
     * 家长在「本阶段 12 天课程进度地图」中手动跳选第 [dayNumber]（1..12）天课程：
     * 将当日连播计划绑定到该日主课，并将当日小节进度重置为 0，返回可直接开播或展示的 [TodayLessonPlan]。
     */
    fun assignTodayCurriculumDay(
        dayNumber: Int,
        todayDate: String = DailyCurriculum.currentDateKey()
    ): TodayLessonPlan {
        val current = _progress.value
        val tier = DailyCurriculum.tierForAge(current.activeProfile.age)
        val syllabus = DailyCurriculum.syllabusForTier(tier)
        val targetBp = syllabus[(dayNumber - 1).coerceIn(0, syllabus.lastIndex)]
        val primaryPlayable = DailyCurriculum.resolvePlayablePluginId(
            targetBp.blueprintId,
            targetBp.fallbackPluginId
        )
        val prefix = "p_${current.activeProfile.id}_"
        prefs.edit()
            .putString("${prefix}daily_date", todayDate)
            .putString("${prefix}daily_plugin", primaryPlayable)
            .putInt("${prefix}daily_steps", 0)
            .apply()

        val updated = current.copy(
            lastDailyDate = todayDate,
            lastDailyPluginId = primaryPlayable,
            lastDailyStepsDone = 0
        )
        _progress.value = updated
        return updated.todayLessonPlan(todayDate)
    }

    companion object {
        private const val PREFS_NAME = "tv_kids_edu_progress_v2"
        private const val KEY_PROFILES_LIST = "family_profiles"
        private const val KEY_ACTIVE_PROFILE = "active_profile_id"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_ONBOARDING_DONE = "onboarding_complete"
    }
}
