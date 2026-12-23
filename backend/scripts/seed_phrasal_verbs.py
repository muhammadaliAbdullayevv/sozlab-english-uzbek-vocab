#!/usr/bin/env python3
"""Seed 46 high-frequency Phrasal Verbs & Idioms into PostgreSQL (Deck #8 & #9)."""

from __future__ import annotations

import os
from pathlib import Path
import psycopg

PHRASAL_ITEMS = [
    ("break down", "buzilmoq, ishdan chiqmoq", "/breɪk daʊn/", "PHRASAL_VERB", "B1", "Stop functioning due to mechanical failure or emotional collapse.", "Mashina yoki texnikaning buzilishi, ruhiy tushkunlikka tushish.", "Our car broke down on the highway.", "Mashinamiz katta yo'lda buzilib qoldi."),
    ("bring up", "tarbiyalamoq; mavzuni ko'tarmoq", "/brɪŋ ʌp/", "PHRASAL_VERB", "B1", "Raise a child or introduce a topic in conversation.", "Bola tarbiyalamoq yoki suhbatda mavzu ochmoq.", "She brought up an interesting point at the meeting.", "U yig'ilishda qiziqarli fikrni o'rtaga tashladi."),
    ("call off", "bekor qilmoq", "/kɔːl ɔːf/", "PHRASAL_VERB", "B1", "Cancel a planned event or arrangement.", "Rejalashtirilgan tadbirni bekor qilmoq.", "They called off the match because of heavy rain.", "Kuchli yomg'ir sababli o'yinni bekor qilishdi."),
    ("catch up", "yetib olmoq, xabarlashmoq", "/kætʃ ʌp/", "PHRASAL_VERB", "B1", "Reach the same level or talk about recent news.", "Bir xil darajaga yetmoq yoki yangiliklardan xabarlashmoq.", "Let's grab coffee and catch up soon.", "Keling, tez orada kofe ichib gaplashamiz."),
    ("check in", "ro'yxatdan o'tmoq", "/tʃek ɪn/", "PHRASAL_VERB", "A2", "Register at a hotel or airport desk.", "Mehmonxona yoki aeroportda ro'yxatdan o'tmoq.", "You should check in two hours before your flight.", "Parvozdan ikki soat oldin ro'yxatdan o'tishingiz kerak."),
    ("check out", "tekshirmoq; mehmonxonadan chiqmoq", "/tʃek aʊt/", "PHRASAL_VERB", "A2", "Examine something or leave a hotel after paying.", "Biror narsani ko'zdan kechirmoq yoki mehmonxonani tark etmoq.", "Check out this new feature in the app.", "Ilovadagi ushbu yangi funksiyani ko'rib chiqing."),
    ("cut down on", "kamaytirmoq", "/kʌt daʊn ɒn/", "PHRASAL_VERB", "B1", "Reduce the amount of something consumed or spent.", "Biror narsa iste'moli yoki sarfini kamaytirmoq.", "I am trying to cut down on sugar.", "Men shakar iste'molini kamaytirishga harakat qilyapman."),
    ("drop off", "tashlab ketmoq; uxlab qolmoq", "/drɒp ɒf/", "PHRASAL_VERB", "B1", "Take someone to a place by car, or fall asleep.", "Kimnidir mashinada manziliga tashlab qo'ymoq.", "I can drop you off near the station.", "Sizni bekat yaqinida tushirib qoldira olaman."),
    ("end up", "oxir-oqibat bir holatga kelmoq", "/end ʌp/", "PHRASAL_VERB", "B1", "Finally reach a particular place, state, or situation.", "Oxir-oqibat biror natija yoki joyga borib qolmoq.", "We ended up staying home all weekend.", "Dam olish kunlari oxiri uyda qoldik."),
    ("find out", "bilib olmoq, aniqlamoq", "/faɪnd aʊt/", "PHRASAL_VERB", "A2", "Discover a piece of information or fact.", "Yangi ma'lumot yoki haqiqatni aniqlamoq.", "Let me find out when the train arrives.", "Poyezd qachon kelishini bilib olay."),
    ("get along", "til topishmoq, chiqishmoq", "/ɡet əˈlɒŋ/", "PHRASAL_VERB", "B1", "Have a friendly relationship with someone.", "Kim bilandir yaxshi munosabatda bo'lmoq.", "The new teammates get along really well.", "Yangi jamoadoshlar juda yaxshi chiqishib ketishdi."),
    ("get over", "yengib o'tmoq, sog'aymoq", "/ɡet ˈəʊvər/", "PHRASAL_VERB", "B1", "Recover from an illness, shock, or disappointment.", "Kasallik yoki qiyinchilikdan o'ziga kelmoq.", "It took him weeks to get over the flu.", "Gripdan tuzalishi uchun bir necha hafta ketdi."),
    ("give in", "taslim bo'lmoq, ko'nmoq", "/ɡɪv ɪn/", "PHRASAL_VERB", "B2", "Stop resisting and agree to something.", "Qarshilikni to'xtatib, ko'nmoq.", "After hours of debate, he finally gave in.", "Bir necha soatlik bahsdan keyin u oxiri ko'ndi."),
    ("go through", "boshdan kechirmoq; ko'rib chiqmoq", "/ɡəʊ θruː/", "PHRASAL_VERB", "B1", "Experience a difficult time or examine carefully.", "Qiyinchilikni boshdan kechirmoq yoki batafsil tekshirmoq.", "She went through a lot of preparation for IELTS.", "U IELTSga juda ko'p tayyorgarlik ko'rdi."),
    ("grow up", "ulg'aymoq, katta bo'lmoq", "/ɡrəʊ ʌp/", "PHRASAL_VERB", "A2", "Become an adult; spend childhood in a place.", "Voyaga yetmoq, ulg'aymoq.", "I grew up in a small town.", "Men kichik shaharchada ulg'ayganman."),
    ("hand in", "topshirmoq", "/hænd ɪn/", "PHRASAL_VERB", "B1", "Submit homework, a report, or a document.", "Vazifa yoki hujjatni topshirmoq.", "Please hand in your essays by Friday.", "Iltimos, insholaringizni jumagacha topshiring."),
    ("hang out", "vaqt o'tkazmoq, sayr qilmoq", "/hæŋ aʊt/", "PHRASAL_VERB", "A2", "Spend relaxed social time with friends.", "Do'stlar bilan bo'sh vaqt o'tkazmoq.", "We used to hang out at the park after class.", "Darsdan keyin bog'da sayr qilar edik."),
    ("hold on", "kutib turmoq, mahkam ushlamoq", "/həʊld ɒn/", "PHRASAL_VERB", "A2", "Wait for a short time or grip tightly.", "Biroz kutib turmoq.", "Hold on a second, I will check my notes.", "Bir soniya kutib turing, qaydlarimni ko'ray."),
    ("keep on", "davom ettirmoq", "/kiːp ɒn/", "PHRASAL_VERB", "B1", "Continue doing something repeatedly or persistently.", "Biror ishni tinmay davom ettirmoq.", "If you keep on practicing, you will improve fast.", "Mashq qilishda davom etsangiz, tez rivojlanasiz."),
    ("look after", "g'amxo'rlik qilmoq, qaramoq", "/lʊk ˈɑːftər/", "PHRASAL_VERB", "A2", "Take care of someone or something.", "Kimdir yoki biror narsaga g'amxo'rlik qilmoq.", "Could you look after my plants while I travel?", "Safarda bo'lganimda gullarimga qarab tura olasizmi?"),
    ("look forward to", "intizorlik bilan kutmoq", "/lʊk ˈfɔːrwərd tuː/", "PHRASAL_VERB", "B1", "Feel excited about a future event.", "Kelajakdagi voqeani sabrsizlik bilan kutmoq.", "I look forward to hearing from you soon.", "Tez orada sizdan xabar kutib qolaman."),
    ("make up", "o'ylab topmoq; yarashmoq", "/meɪk ʌp/", "PHRASAL_VERB", "B1", "Invent a story or become friends again after arguing.", "Bahona to'qimoq yoki janjaldan keyin yarashmoq.", "Don't make up excuses; tell the truth.", "Bahona o'ylab topmang, to'g'risini ayting."),
    ("pass away", "vafot etmoq", "/pɑːs əˈweɪ/", "PHRASAL_VERB", "B2", "Polite way to say someone died.", "Vafot etmoq (muloyim shaklda).", "Her grandfather passed away peacefully.", "Uning bobosi tinch holatda vafot etdi."),
    ("point out", "ta'kidlab o'tmoq, ko'rsatmoq", "/pɔɪnt aʊt/", "PHRASAL_VERB", "B1", "Direct attention toward an important fact.", "Muhim jihatga e'tibor qaratmoq.", "The teacher pointed out two grammar mistakes.", "O'qituvchi ikkita grammatik xatoni ko'rsatib o'tdi."),
    ("put on", "kiymoq; qo'ymoq", "/pʊt ɒn/", "PHRASAL_VERB", "A2", "Place clothes on your body or play media.", "Kiyim kiymoq.", "Put on your coat; it's freezing outside.", "Paltongizni kiying, tashqarida sovuq."),
    ("put up with", "chidamoq, sabr qilmoq", "/pʊt ʌp wɪð/", "PHRASAL_VERB", "B2", "Tolerate something annoying without complaining.", "Noqulay vaziyat yoki shovqinga chidamoq.", "I can't put up with that noise anymore.", "Bu shovqinga boshqa chiday olmayman."),
    ("run out of", "tugab qolmoq", "/rʌn aʊt əv/", "PHRASAL_VERB", "B1", "Use all of something until none remains.", "Biror narsa zaxirasi tugab qolmoq.", "We ran out of milk this morning.", "Bugun ertalab sutimiz tugab qoldi."),
    ("set up", "tashkil qilmoq, o'rnatmoq", "/set ʌp/", "PHRASAL_VERB", "B1", "Establish a business, system, or arrange equipment.", "Biznes boshlamoq yoki uskunani sozlamoq.", "He set up an online store last year.", "U o'tgan yili onlayn do'kon ochdi."),
    ("show up", "kelmoq, paydo bo'lmoq", "/ʃəʊ ʌp/", "PHRASAL_VERB", "B1", "Arrive at a place or event, often unexpectedly.", "Uchrashuvga yetib kelmoq yoki ko'rinish bermoq.", "Only ten guests showed up on time.", "Faqat o'nta mehmon o'z vaqtida yetib keldi."),
    ("sort out", "hal qilmoq, tartibga solmoq", "/sɔːrt aʊt/", "PHRASAL_VERB", "B1", "Organize things or resolve a problem.", "Muammoni hal qilmoq yoki tartiblamoq.", "We need to sort out the schedule before Monday.", "Dushanbadan oldin jadvalni hal qilishimiz kerak."),
    ("stand out", "ajralib turmoq", "/stænd aʊt/", "PHRASAL_VERB", "B1", "Be noticeably better or different from others.", "Boshqalardan yaqqol ajralib turmoq.", "Her clear writing style really stands out.", "Uning ravon yozish uslubi ajralib turadi."),
    ("take off", "uchib ketmoq; yechmoq", "/teɪk ɒf/", "PHRASAL_VERB", "A2", "Plane leaves ground, or remove clothing.", "Samolyot havoga ko'tarilmoq yoki kiyim yechmoq.", "The plane took off ten minutes late.", "Samolyot o'n daqiqa kechikib uchdi."),
    ("take over", "boshqaruvni qo'lga olmoq", "/teɪk ˈəʊvər/", "PHRASAL_VERB", "B2", "Assume control or responsibility for something.", "Rahbarlik yoki nazoratni egallamoq.", "A new manager will take over next month.", "Kelasi oy yangi menejer boshqaruvni oladi."),
    ("turn down", "rad etmoq; ovozini pasaytirmoq", "/tɜːrn daʊn/", "PHRASAL_VERB", "B1", "Refuse an offer or lower the volume.", "Taklifni rad qilmoq yoki tovushni pasaytirmoq.", "She turned down the job offer.", "U ish taklifini rad etdi."),
    ("turn up", "kuchaytirmoq; kelib qolmoq", "/tɜːrn ʌp/", "PHRASAL_VERB", "B1", "Increase volume or appear unexpectedly.", "Ovozni balandlatmoq yoki to'satdan paydo bo'lmoq.", "Don't worry, the lost keys will turn up.", "Xavotir olmang, yo'qolgan kalit topilib qoladi."),
    ("work out", "mashq qilmoq; yechim topmoq", "/wɜːrk aʊt/", "PHRASAL_VERB", "B1", "Exercise physically or calculate/solve a problem.", "Sport bilan shug'ullanmoq yoki muammoni yechmoq.", "Everything worked out better than expected.", "Hammasi kutilganidan ham yaxshi hal bo'ldi."),
    ("a piece of cake", "juda oson ish", "/ə piːs əv keɪk/", "IDIOM", "B1", "Something extremely easy to accomplish.", "Xamir uchidan patir, juda oson vazifa.", "After practicing for a month, the exam was a piece of cake.", "Bir oy tayyorlangach, imtihon juda oson bo'ldi."),
    ("under the weather", "biroz tobi yo'q", "/ˈʌndər ðə ˈweðər/", "IDIOM", "B2", "Feeling slightly sick or unwell.", "O'zini biroz yomon his qilmoq.", "I am feeling a bit under the weather today.", "Bugun biroz tobim qochib turibdi."),
    ("once in a while", "ba'zan, onda-sonda", "/wʌns ɪn ə waɪl/", "IDIOM", "B1", "Occasionally, from time to time.", "Ba'zi-ba'zida, har zamonda.", "We eat out together once in a while.", "Biz onda-sonda birga tashqarida ovqatlanamiz."),
    ("on purpose", "ataylab, qasddan", "/ɒn ˈpɜːrpəs/", "IDIOM", "B1", "Intentionally rather than by accident.", "Tasodifan emas, atayin qilmoq.", "He didn't break the cup on purpose.", "U piyolani ataylab sindirmadi."),
    ("out of the blue", "kutilmaganda", "/aʊt əv ðə bluː/", "IDIOM", "B2", "Completely unexpectedly without warning.", "To'satdan, kutilmagan paytda.", "An old classmate called me out of the blue.", "Eski sinfdoshim kutilmaganda qo'ng'iroq qilib qoldi."),
    ("get the hang of", "qo'li kelishmoq, o'rganib olmoq", "/ɡet ðə hæŋ əv/", "IDIOM", "B2", "Learn how to do something smoothly.", "Biror ishning sir-asrorini tushunib olmoq.", "Once you practice daily, you'll get the hang of English.", "Har kuni mashq qilsangiz, ingliz tilini tez o'zlashtirasiz."),
    ("hit the books", "qattiq o'qimoq", "/hɪt ðə bʊks/", "IDIOM", "B1", "Study seriously and with focus.", "Kitoblarga sho'ng'ib qattiq dars qilmoq.", "Finals start Monday, so I need to hit the books.", "Imtihonlar dushanba boshlanadi, qattiq o'qishim kerak."),
    ("see eye to eye", "fikri bir joydan chiqmoq", "/siː aɪ tuː aɪ/", "IDIOM", "B2", "Agree completely with someone on an issue.", "Bir masalada yakdil fikrda bo'lmoq.", "We don't always see eye to eye on design.", "Biz har doim ham dizayn borasida bir fikrda bo'lavermaymiz."),
    ("time flies", "vaqt tez o'tmoqda", "/taɪm flaɪz/", "IDIOM", "A2", "Time seems to pass very quickly.", "Vaqt uchib ketayotgandek tez o'tishi.", "Time flies when you enjoy learning.", "O'rganishdan zavq olsangiz, vaqt tez o'tadi."),
    ("better late than never", "hechdan ko'ra kech yaxshi", "/ˈbetər leɪt ðæn ˈnevər/", "IDIOM", "B1", "It is better to arrive or act late than not at all.", "Hech qachon qilmagandan ko'ra kechroq bo'lsa ham qilgan ma'qul.", "You started studying at 30? Better late than never!", "30 yoshda o'rganishni boshladingizmi? Hechdan ko'ra kech!")
]


def main() -> None:
    env_file = Path("/home/administrator/sozlab-api/.env")
    dsn = os.environ.get("DATABASE_URL")
    if not dsn and env_file.exists():
        for line in env_file.read_text().splitlines():
            if line.startswith("DATABASE_URL="):
                dsn = line.split("=", 1)[1].strip().strip('"').strip("'")
                break
    if not dsn:
        raise RuntimeError("DATABASE_URL not found")

    inserted = 0
    with psycopg.connect(dsn) as conn:
        with conn.cursor() as cur:
            cur.execute("SELECT COALESCE(MAX(id), 0) FROM words WHERE id < 1000000")
            next_id = cur.fetchone()[0] + 1
            for (en, uz, ipa, pos, cefr, def_en, def_uz, ex_en, ex_uz) in PHRASAL_ITEMS:
                cur.execute("SELECT id FROM words WHERE LOWER(english) = LOWER(%s) LIMIT 1", (en,))
                row = cur.fetchone()
                if row:
                    word_id = row[0]
                else:
                    cur.execute(
                        """
                        INSERT INTO words (
                            id, english, uzbek_latin, uzbek_cyrillic, ipa_us, ipa_uk,
                            part_of_speech, cefr_level, frequency_rank,
                            definition_en, definition_uz, example_en, example_uz
                        )
                        VALUES (%s, %s, %s, '', %s, %s, %s, %s, %s, %s, %s, %s, %s)
                        RETURNING id
                        """,
                        (next_id, en, uz, ipa, ipa, pos, cefr, 420 + inserted, def_en, def_uz, ex_en, ex_uz),
                    )
                    word_id = cur.fetchone()[0]
                    next_id += 1
                    inserted += 1

                cur.execute(
                    "INSERT INTO deck_words (deck_id, word_id) VALUES (8, %s) ON CONFLICT DO NOTHING",
                    (word_id,),
                )
                cur.execute(
                    "INSERT INTO deck_words (deck_id, word_id) VALUES (9, %s) ON CONFLICT DO NOTHING",
                    (word_id,),
                )
        conn.commit()
    print(f"Seeded {inserted} new phrasal verbs & idioms into Deck #8 and #9.")


if __name__ == "__main__":
    main()
