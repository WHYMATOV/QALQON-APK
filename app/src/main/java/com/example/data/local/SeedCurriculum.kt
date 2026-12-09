package com.example.data.local

import com.example.data.model.DialogueLine
import com.example.data.model.Lesson
import com.example.data.model.LessonContent
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestion
import com.example.data.model.VocabularyItem
import com.example.data.model.WordPair

object SeedCurriculum {

    fun buildInitialLessons(): List<Lesson> {
        val now = 1700000000000L
        return listOf(
            Lesson(
                id = "lesson_01_greetings",
                orderIndex = 1,
                titleUz = "Salomlashish va Xushmuomalalik",
                titleRu = "Приветствие и вежливость",
                level = "A0",
                category = "Kundalik nutq",
                durationMinutes = 2,
                xpReward = 50,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 1,
                content = LessonContent(
                    grammarTipTitle = "Rus tilida 2 xil salomlashish: Rasmiy va Do'stona",
                    grammarTipBody = "Kattalar va notanishlar bilan har doim 'Здравствуйте' (Zdravstvuyte) deng. Do'stlar va tengdoshlar bilan esa qisqacha 'Привет!' (Privet!) deyish kifoya. Suhbat boshida 'Извините' (Kechirasiz) so'zi eshiklarni ochadi.",
                    dialogue = listOf(
                        DialogueLine("Ali", "Здравствуйте! Как ваши дела?", "Zdravstvuyte! Kak vashi dela?", "Assalomu alaykum! Ishlaringiz qalay?"),
                        DialogueLine("Marina", "Добрый день! Спасибо, хорошо. А у вас?", "Dobriy den! Spasibo, xorosho. A u vas?", "Xayrli kun! Rahmat, yaxshi. O'zingizda-chi?"),
                        DialogueLine("Ali", "Тоже отлично, спасибо!", "Toje otlichno, spasibo!", "Menda ham a'lo, rahmat!")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Здравствуйте", "Zdravstvuyte", "Assalomu alaykum (rasmiy)", "Здравствуйте, рад вас видеть!", "Assalomu alaykum, sizni ko'rganimdan xursandman!"),
                        VocabularyItem("Привет", "Privet", "Salom (do'stona)", "Привет, как ты?", "Salom, qalaysan?"),
                        VocabularyItem("Спасибо", "Spasibo", "Rahmat", "Большое спасибо за помощь!", "Yordam uchun katta rahmat!"),
                        VocabularyItem("Пожалуйста", "Pojaluysta", "Iltimos / Marhamat", "Скажите, пожалуйста...", "Iltimos, aytib bering..."),
                        VocabularyItem("До свидания", "Do svidaniya", "Xayr (rasmiy)", "До свидания, до завтра!", "Xayr, ertagacha!")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Notanish inson bilan hurmat bilan salomlashish qaysi?",
                            promptRu = "Здравствуйте",
                            options = listOf("Здравствуйте", "Привет", "Пока", "Спасибо"),
                            correctIndex = 0,
                            explanationUz = "'Здравствуйте' — rasmiy va hurmat ma'nosidagi salomlashish."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Rahmat, yaxshi'",
                            targetWords = listOf("Спасибо,", "хорошо"),
                            distractorWords = listOf("пока", "привет"),
                            explanationUz = "'Спасибо, хорошо' — Rahmat, yaxshi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Ruscha so'zlarni o'zbekcha ma'nosi bilan juftlang",
                            pairs = listOf(
                                WordPair("Привет", "Salom"),
                                WordPair("Спасибо", "Rahmat"),
                                WordPair("Пожалуйста", "Iltimos"),
                                WordPair("До свидания", "Xayr")
                            ),
                            explanationUz = "Bu 4 ta so'z har kungi suhbatning 40% ini tashkil qiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Xayrli kun' rus tilida qanday aytiladi?",
                            promptRu = "Добрый день",
                            options = listOf("Доброе утро", "Добрый день", "Добрый вечер", "Спокойной ночи"),
                            correctIndex = 1,
                            explanationUz = "Утро = tong, День = kun, Вечер = kech."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_02_intro",
                orderIndex = 2,
                titleUz = "O'zini Tanishtirish va Kasblar",
                titleRu = "Знакомство и профессии",
                level = "A0",
                category = "Kundalik nutq",
                durationMinutes = 2,
                xpReward = 55,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 2,
                content = LessonContent(
                    grammarTipTitle = "'Меня зовут...' — Ismimni aytish formulasi",
                    grammarTipBody = "Rus tilida 'Mening ismim...' deyish uchun 'Меня зовут [Ism]' (Menya zovut...) ishlatiladi. Qayerdan ekaningizni aytish uchun esa 'Я из Узбекистана' (Men O'zbekistondanman) deng.",
                    dialogue = listOf(
                        DialogueLine("Timur", "Привет! Меня зовут Тимур. А как тебя зовут?", "Privet! Menya zovut Timur. A kak tebya zovut?", "Salom! Mening ismim Timur. Sening isming nima?"),
                        DialogueLine("Anna", "Очень приятно! Я Анна. Откуда ты?", "Ochen priyatno! Ya Anna. Otkuda ti?", "Tanishganimdan xursandman! Men Annaman. Qayerdansan?"),
                        DialogueLine("Timur", "Я из Ташкента. Я программист.", "Ya iz Tashkenta. Ya programmist.", "Men Toshkentdanman. Men dasturchiman.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Меня зовут...", "Menya zovut...", "Mening ismim...", "Меня зовут Сардор.", "Mening ismim Sardor."),
                        VocabularyItem("Очень приятно", "Ochen priyatno", "Tanishganimdan xursandman", "Очень приятно с вами познакомиться.", "Siz bilan tanishganimdan xursandman."),
                        VocabularyItem("Я из...", "Ya iz...", "Men ...danman", "Я из Узбекистана.", "Men O'zbekistondanman."),
                        VocabularyItem("Откуда вы?", "Otkuda vi?", "Qayerdansiz?", "Скажите, откуда вы приехали?", "Ayting-chi, qayerdan kelgansiz?"),
                        VocabularyItem("Работаю", "Rabotayu", "Ishlayman", "Я работаю в офисе.", "Men ofisda ishlayman.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Mening ismim Aziz' qanday aytiladi?",
                            promptRu = "Меня зовут Азиз",
                            options = listOf("Я зовут Азиз", "Меня зовут Азиз", "Мой зовут Азиз", "Тебя зовут Азиз"),
                            correctIndex = 1,
                            explanationUz = "Har doim 'Меня зовут...' (meni ... deb chaqirishadi) shaklini ishlating."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Men Toshkentdanman'",
                            targetWords = listOf("Я", "из", "Ташкента"),
                            distractorWords = listOf("в", "меня", "работаю"),
                            explanationUz = "'из' predlogidan keyin shahar nomi oxiri o'zgaradi: Ташкент -> Ташкента."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Iboralarni moslashtiring",
                            pairs = listOf(
                                WordPair("Очень приятно", "Xursandman"),
                                WordPair("Откуда вы?", "Qayerdansiz?"),
                                WordPair("Я работаю", "Men ishlayman"),
                                WordPair("Меня зовут", "Mening ismim")
                            ),
                            explanationUz = "Tanishuv iboralari yangi odamlar bilan tez til topishishga yordam beradi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Men tushunmayapman' rus tilida qanday?",
                            promptRu = "Я не понимаю",
                            options = listOf("Я не знаю", "Я не понимаю", "Я не хочу", "Я не могу"),
                            correctIndex = 1,
                            explanationUz = "Понимаю = tushunaman, Знаю = bilaman, Хочу = xohlayman."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_03_numbers_shop",
                orderIndex = 3,
                titleUz = "Do'kon, Raqamlar va Narx So'rash",
                titleRu = "Магазин, числа и цены",
                level = "A0",
                category = "Bozor va Do'kon",
                durationMinutes = 2,
                xpReward = 60,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 3,
                content = LessonContent(
                    grammarTipTitle = "'Сколько стоит?' — Eng kerakli savol",
                    grammarTipBody = "Bitta narsaning narxini so'rashda 'Сколько это стоит?' (Skolko eto stoit?), ko'p narsalarni so'rashda 'Сколько стоят?' deng. Karta bilan to'lash uchun 'Можно картой?' iborasini ishlating.",
                    dialogue = listOf(
                        DialogueLine("Xaridor", "Извините, сколько стоит эта вода?", "Izvinite, skolko stoit eta voda?", "Kechirasiz, bu suv qancha turadi?"),
                        DialogueLine("Sotuvchi", "Вода стоит пятьдесят рублей.", "Voda stoit pyatdesyat rubley.", "Suv ellik rubl turadi."),
                        DialogueLine("Xaridor", "Хорошо, дайте две, пожалуйста. Можно картой?", "Xorosho, dayte dve, pojaluysta. Mojno kartoy?", "Yaxshi, ikkita bering, iltimos. Karta bilan bo'ladimi?")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Сколько стоит?", "Skolko stoit?", "Qancha turadi?", "Сколько стоит хлеб?", "Non qancha turadi?"),
                        VocabularyItem("Дорого", "Dorogo", "Qimmat", "Это слишком дорого.", "Bu juda qimmat."),
                        VocabularyItem("Дёшево", "Dyoshevo", "Arzon", "Здесь всё дёшево.", "Bu yerda hamma narsa arzon."),
                        VocabularyItem("Можно картой?", "Mojno kartoy?", "Karta bilan to'lasam bo'ladimi?", "Можно оплатить картой?", "Karta orqali to'lasam bo'ladimi?"),
                        VocabularyItem("Чек, пожалуйста", "Chek, pojaluysta", "Chek bering, iltimos", "Дайте, пожалуйста, пакет и чек.", "Iltimos, paket va chek bering.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Bu qancha turadi?' ruschada qaysi?",
                            promptRu = "Сколько это стоит?",
                            options = listOf("Где это находится?", "Сколько это стоит?", "Что это такое?", "Как это работает?"),
                            correctIndex = 1,
                            explanationUz = "'Сколько' = qancha, 'стоит' = turadi (narx)."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Karta bilan to'lash mumkinmi?'",
                            targetWords = listOf("Можно", "оплатить", "картой?"),
                            distractorWords = listOf("дорого", "вода", "сколько"),
                            explanationUz = "'Можно + fe'l' = ... mumkinmi? Juda foydali konstruksiya!"
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Do'kon so'zlarini juftlang",
                            pairs = listOf(
                                WordPair("Дорого", "Qimmat"),
                                WordPair("Дёшево", "Arzon"),
                                WordPair("Вода", "Suv"),
                                WordPair("Хлеб", "Non")
                            ),
                            explanationUz = "Bozorda va supermarketda bu so'zlar har kuni kerak bo'ladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Sotuvchiga 'Menga ikkita bering, iltimos' qanday aytiladi?",
                            promptRu = "Дайте две, пожалуйста",
                            options = listOf("Возьмите две", "Дайте две, пожалуйста", "Сколько две", "Покажите чек"),
                            correctIndex = 1,
                            explanationUz = "'Дайте...' = Menga bering..."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_04_cafe",
                orderIndex = 4,
                titleUz = "Kafe va Restoranda Buyurtma",
                titleRu = "В кафе и ресторане",
                level = "A1",
                category = "Ovqatlanish",
                durationMinutes = 2,
                xpReward = 60,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 4,
                content = LessonContent(
                    grammarTipTitle = "'Мне, пожалуйста...' — Buyurtma berishning oltin qoidasi",
                    grammarTipBody = "Ofitsiantga buyurtma berishda 'Я хочу' (Men xohlayman) dan ko'ra 'Мне, пожалуйста...' (Menga, iltimos...) yoki 'Будьте добры...' deyish ancha madaniyatli eshitiladi.",
                    dialogue = listOf(
                        DialogueLine("Ofitsiant", "Здравствуйте! Что будете заказывать?", "Zdravstvuyte! Chto budete zakazivat?", "Assalomu alaykum! Nima buyurtma qilasiz?"),
                        DialogueLine("Mehmon", "Мне, пожалуйста, зелёный чай и плов.", "Mne, pojaluysta, zelyoniy chay i plov.", "Menga, iltimos, ko'k choy va osh."),
                        DialogueLine("Mehmon", "И принесите, пожалуйста, счёт.", "I prinesite, pojaluysta, schyot.", "Va iltimos, hisobni olib keling.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Меню", "Menyu", "Menyu", "Принесите, пожалуйста, меню.", "Iltimos, menyuni olib keling."),
                        VocabularyItem("Вкусно", "Vkusno", "Mazali", "Плов очень вкусный!", "Osh juda mazali!"),
                        VocabularyItem("Счёт", "Schyot", "Hisob (chek)", "Можно счёт, пожалуйста?", "Hisobni bersangiz, iltimos?"),
                        VocabularyItem("Без сахара", "Bez saxara", "Shakarsiz", "Чай без сахара, пожалуйста.", "Shakarsiz choy, iltimos."),
                        VocabularyItem("С собой", "S soboy", "O'zim bilan (olib ketishga)", "Кофе с собой, пожалуйста.", "Kofeni olib ketishga, iltimos.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Kafeda ofitsiantdan hisobni so'rash uchun nima deysiz?",
                            promptRu = "Принесите, пожалуйста, счёт",
                            options = listOf("Принесите меню", "Принесите, пожалуйста, счёт", "Без сахара", "Очень вкусно"),
                            correctIndex = 1,
                            explanationUz = "'Счёт' — restorandagi to'lov hisobi."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Shakarsiz choy, iltimos'",
                            targetWords = listOf("Чай", "без", "сахара,", "пожалуйста"),
                            distractorWords = listOf("с", "вкусный", "меню"),
                            explanationUz = "'без' (siz) predlogi doim narsaning yo'qligini bildiradi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Kafe so'zlarini moslang",
                            pairs = listOf(
                                WordPair("Вкусно", "Mazali"),
                                WordPair("Счёт", "Hisob"),
                                WordPair("С собой", "Olib ketishga"),
                                WordPair("Чай", "Choy")
                            ),
                            explanationUz = "Endi rus tilida bemalol buyurtma bera olasiz."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Kofeni o'zingiz bilan olib ketmoqchi bo'lsangiz qaysi so'zni qo'shasiz?",
                            promptRu = "Кофе с собой",
                            options = listOf("без сахара", "с собой", "на месте", "очень вкусно"),
                            correctIndex = 1,
                            explanationUz = "'С собой' — olib ketishga (takeaway)."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_05_directions",
                orderIndex = 5,
                titleUz = "Yo'l So'rash va Transport",
                titleRu = "Как пройти и транспорт",
                level = "A1",
                category = "Sayohat",
                durationMinutes = 3,
                xpReward = 65,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 5,
                content = LessonContent(
                    grammarTipTitle = "Yo'nalish ko'rsatkichlari: Прямо, Направо, Налево",
                    grammarTipBody = "Manzilni so'rashda 'Извините, как пройти до метро?' (Kechirasiz, metrogacha qanday borsam bo'ladi?) deng. Javobda 3 ta kalit so'zni eslab qoling: прямо (to'g'riga), направо (o'ngga), налево (chapga).",
                    dialogue = listOf(
                        DialogueLine("Yo'lovchi", "Извините, где здесь ближайшая станция метро?", "Izvinite, gde zdes blijayshaya stansiya metro?", "Kechirasiz, bu yerda eng yaqin metro bekati qayerda?"),
                        DialogueLine("Mahalliy", "Идите прямо, потом поверните направо.", "Idite pryamo, potom povernite napravo.", "To'g'riga yuring, keyin o'ngga buriling."),
                        DialogueLine("Yo'lovchi", "Это далеко отсюда?", "Eto daleko otsyuda?", "Bu yerdan uzoqmi?"),
                        DialogueLine("Mahalliy", "Нет, пять минут пешком.", "Net, pyat minut peshkom.", "Yo'q, piyoda besh daqiqa.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Прямо", "Pryamo", "To'g'riga", "Идите прямо до светофора.", "Svetoforgacha to'g'riga yuring."),
                        VocabularyItem("Направо", "Napravo", "O'ngga", "Поверните направо.", "O'ngga buriling."),
                        VocabularyItem("Налево", "Nalevo", "Chapga", "Аптека находится налево.", "Dorixona chap tomonda."),
                        VocabularyItem("Остановка", "Ostanovka", "Bekat", "Где автобусная остановка?", "Avtobus bekati qayerda?"),
                        VocabularyItem("Далеко / Близко", "Daleko / Blizko", "Uzoq / Yaqin", "Метро очень близко.", "Metro juda yaqin.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'To'g'riga yuring, keyin chapga buriling' qaysi?",
                            promptRu = "Идите прямо, потом налево",
                            options = listOf("Идите назад, потом направо", "Идите прямо, потом налево", "Остановка близко", "Метро далеко"),
                            correctIndex = 1,
                            explanationUz = "'Прямо' = to'g'riga, 'Налево' = chapga."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Metro qayerda joylashgan?'",
                            targetWords = listOf("Где", "находится", "метро?"),
                            distractorWords = listOf("прямо", "далеко", "пешком"),
                            explanationUz = "'Где находится...' — har qanday joyni topish uchun universal savol."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Yo'nalish so'zlarini juftlang",
                            pairs = listOf(
                                WordPair("Прямо", "To'g'riga"),
                                WordPair("Направо", "O'ngga"),
                                WordPair("Налево", "Chapga"),
                                WordPair("Близко", "Yaqin")
                            ),
                            explanationUz = "Bu so'zlar taksida ham, piyoda yurganda ham asqotadi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Piyoda besh daqiqa' deganda qaysi so'z 'piyoda' ni bildiradi?",
                            promptRu = "Пять минут пешком",
                            options = listOf("минут", "остановка", "пешком", "направо"),
                            correctIndex = 2,
                            explanationUz = "'Пешком' — piyoda yurish."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_06_possession",
                orderIndex = 6,
                titleUz = "'Menda Bor' va 'Menda Yo'q'",
                titleRu = "У меня есть и у меня нет",
                level = "A1",
                category = "Grammatika siri",
                durationMinutes = 3,
                xpReward = 65,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 6,
                content = LessonContent(
                    grammarTipTitle = "Eng kuchli qolip: У меня есть / У меня нет",
                    grammarTipBody = "Rus tilida 'I have' deyish uchun 'У меня есть...' ishlatiladi. Savol berishda esa 'У вас есть...?' (Sizda bormi?) deyiladi. Yo'q deyish uchun 'У меня нет времени' (Mening vaqtim yo'q) deng!",
                    dialogue = listOf(
                        DialogueLine("Jasur", "Привет! У тебя есть свободное время сегодня?", "Privet! U tebya yest svobodnoye vremya segodnya?", "Salom! Bugun bo'sh vaqting bormi?"),
                        DialogueLine("Oleg", "Сегодня у меня много работы, нет времени.", "Segodnya u menya mnogo raboti, net vremeni.", "Bugun ishim ko'p, vaqtim yo'q."),
                        DialogueLine("Jasur", "Понятно. А завтра?", "Ponyatno. A zavtra?", "Tushunarli. Ertaga-chi?"),
                        DialogueLine("Oleg", "Завтра у меня есть время вечером!", "Zavtra u menya yest vremya vecherom!", "Ertaga kechqurun vaqtim bor!")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("У меня есть", "U menya yest", "Menda bor", "У меня есть хороший план.", "Menda yaxshi reja bor."),
                        VocabularyItem("У меня нет", "U menya net", "Menda yo'q", "У меня нет вопросов.", "Menda savollar yo'q."),
                        VocabularyItem("Время", "Vremya", "Vaqt", "Время идёт быстро.", "Vaqt tez o'tmoqda."),
                        VocabularyItem("Сегодня / Завтра", "Segodnya / Zavtra", "Bugun / Ertaga", "До завтра!", "Ertagacha!"),
                        VocabularyItem("Свободен", "Svoboden", "Bo'shman", "Я сегодня свободен.", "Men bugun bo'shman.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Menda savol bor' rus tilida qanday bo'ladi?",
                            promptRu = "У меня есть вопрос",
                            options = listOf("Я есть вопрос", "У меня есть вопрос", "Мне есть вопрос", "У меня нет вопрос"),
                            correctIndex = 1,
                            explanationUz = "'Menda bor' har doim 'У меня есть' bilan aytiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Bugun menda bo'sh vaqt bor'",
                            targetWords = listOf("Сегодня", "у", "меня", "есть", "время"),
                            distractorWords = listOf("нет", "завтра", "работа"),
                            explanationUz = "So'z tartibi erkin bo'lsa ham, vaqtni boshida aytish chiroyli eshitiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Vaqt va egalik so'zlarini juftlang",
                            pairs = listOf(
                                WordPair("Сегодня", "Bugun"),
                                WordPair("Завтра", "Ertaga"),
                                WordPair("Время", "Vaqt"),
                                WordPair("У меня нет", "Menda yo'q")
                            ),
                            explanationUz = "Har kungi rejalashtirishda juda kerakli so'zlar."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Do'stingizdan 'Senda naqd pul bormi?' deb so'rang:",
                            promptRu = "У тебя есть наличные?",
                            options = listOf("У тебя есть наличные?", "Ты есть деньги?", "Где твои деньги?", "У меня нет денег"),
                            correctIndex = 0,
                            explanationUz = "'У тебя есть...?' — senda bormi?"
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_07_time_schedule",
                orderIndex = 7,
                titleUz = "Soat, Kun Tartibi va Uchrashuv",
                titleRu = "Время и расписание",
                level = "A1",
                category = "Vaqt va Reja",
                durationMinutes = 3,
                xpReward = 70,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 7,
                content = LessonContent(
                    grammarTipTitle = "Uchrashuv belgilash: 'В три часа' (Soat uchda)",
                    grammarTipBody = "Soat nechada ekanini aytish uchun 'в + son + час/часа/часов' ishlatiladi: в 1 час, в 2/3/4 часа, в 5–12 часов. 'Во сколько?' — Soat nechada?",
                    dialogue = listOf(
                        DialogueLine("Madina", "Во сколько начинается встреча?", "Vo skolko nachinayetsya vstrecha?", "Uchrashuv soat nechada boshlanadi?"),
                        DialogueLine("Dmitriy", "В десять часов утра. Не опаздывайте!", "V desyat chasov utra. Ne opazdivayte!", "Ertalab soat o'nda. Kechikmang!"),
                        DialogueLine("Madina", "Я буду ровно в десять.", "Ya budu rovno v desyat.", "Men roppa-rosa o'nda bo'laman.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Во сколько?", "Vo skolko?", "Soat nechada?", "Во сколько вы приходите?", "Soat nechada kelasiz?"),
                        VocabularyItem("Который час?", "Kotoriy chas?", "Soat necha bo'ldi?", "Извините, который час?", "Kechirasiz, soat necha bo'ldi?"),
                        VocabularyItem("Рано / Поздно", "Rano / Pozdno", "Erta / Kech", "Ещё не поздно начать!", "Boshlashga hali kech emas!"),
                        VocabularyItem("Успеть", "Uspet", "Ulgurmoq", "Надеюсь, я успею.", "Umid qilamanki, ulguraman."),
                        VocabularyItem("Опоздать", "Opozdat", "Kechikmoq", "Извините, я опоздал.", "Kechirasiz, kechikib qoldim.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Soat nechada?' rus tilida qanday so'raladi?",
                            promptRu = "Во сколько?",
                            options = listOf("Сколько стоит?", "Во сколько?", "Как долго?", "Где время?"),
                            correctIndex = 1,
                            explanationUz = "'Во сколько?' — aniq vaqtni so'rash."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Kechirasiz, men kechikdim'",
                            targetWords = listOf("Извините,", "я", "опоздал"),
                            distractorWords = listOf("успел", "рано", "встреча"),
                            explanationUz = "Ayollar uchun 'опоздала' deyiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Vaqt so'zlarini moslashtiring",
                            pairs = listOf(
                                WordPair("Рано", "Erta"),
                                WordPair("Поздно", "Kech"),
                                WordPair("Встреча", "Uchrashuv"),
                                WordPair("Успеть", "Ulgurmoq")
                            ),
                            explanationUz = "Vaqtni boshqarish intizomning asosidir."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Boshlashga hali kech emas' qaysi?",
                            promptRu = "Ещё не поздно начать",
                            options = listOf("Уже поздно", "Ещё не поздно начать", "Слишком рано", "Нет времени"),
                            correctIndex = 1,
                            explanationUz = "Dangasalikni yengish shiori: Ещё не поздно начать!"
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_08_past_tense",
                orderIndex = 8,
                titleUz = "O'tgan Zamon: 10 Soniyada O'rganing!",
                titleRu = "Прошедшее время глаголов",
                level = "A1",
                category = "Grammatika siri",
                durationMinutes = 3,
                xpReward = 70,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 8,
                content = LessonContent(
                    grammarTipTitle = "O'tgan zamon juda oson: -ть o'rniga -л qo'ying!",
                    grammarTipBody = "Fe'l oxiridagi '-ть' ni olib tashlab: erkak kishi '-л' (делал), ayol kishi '-ла' (делала), ko'plik '-ли' (делали) qo'shadi! Masalan: читать -> читал (o'qidi), работать -> работал (ishladi).",
                    dialogue = listOf(
                        DialogueLine("Lola", "Что ты делал вчера вечером?", "Chto ti delal vchera vecherom?", "Kecha kechqurun nima qilding?"),
                        DialogueLine("Ruslan", "Я учил русский язык и читал книгу.", "Ya uchil russkiy yazik i chital knigu.", "Men rus tilini o'rgandim va kitob o'qidim."),
                        DialogueLine("Lola", "Молодец! А я смотрела фильм и готовила ужин.", "Molodets! A ya smotrela film i gotovila ujin.", "Barakalla! Men esa kino ko'rdim va kechki ovqat tayyorladim.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Вчера", "Vchera", "Kecha", "Вчера был отличный день.", "Kecha ajoyib kun bo'ldi."),
                        VocabularyItem("Делал / Делала", "Delal / Delala", "Qildim / Qildi", "Я сделал домашнее задание.", "Men uy vazifasini bajardim."),
                        VocabularyItem("Учил", "Uchil", "O'rgandim (erkak)", "Я учил новые слова.", "Men yangi so'zlarni o'rgandim."),
                        VocabularyItem("Смотрел", "Smotrel", "Ko'rdim / Tomosha qildim", "Мы смотрели видео.", "Biz video tomosha qildik."),
                        VocabularyItem("Молодец!", "Molodets!", "Barakalla! / Ofarin!", "Ты большой молодец!", "Sen zo'rsan, barakalla!")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'работать' (ishlamoq) fe'lining o'tgan zamon shakli (ayol kishi uchun) qaysi?",
                            promptRu = "Она работала",
                            options = listOf("работал", "работала", "работали", "работает"),
                            correctIndex = 1,
                            explanationUz = "Ayol kishi uchun har doim '-ла' qo'shiladi: работала."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Kecha men rus tilini o'rgandim'",
                            targetWords = listOf("Вчера", "я", "учил", "русский", "язык"),
                            distractorWords = listOf("завтра", "читаю", "фильм"),
                            explanationUz = "'Учил' — o'tgan zamondagi harakat."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "O'tgan zamon fe'llarini juftlang",
                            pairs = listOf(
                                WordPair("Читал", "O'qidi"),
                                WordPair("Смотрел", "Ko'rdi"),
                                WordPair("Учил", "O'rgandi"),
                                WordPair("Готовила", "Tayyorladi")
                            ),
                            explanationUz = "Bu qoida rus tilidagi 95% fe'llarga ishlaydi!"
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Kimnidir maqtash uchun qaysi so'zni aytasiz?",
                            promptRu = "Молодец!",
                            options = listOf("Извините!", "Молодец!", "Пожалуйста!", "Поздно!"),
                            correctIndex = 1,
                            explanationUz = "'Молодец!' — erkak va ayollarga birdek ishlatiladigan maqtov."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_09_phone_messages",
                orderIndex = 9,
                titleUz = "Telefon Qo'ng'irog'i va Xabarlar",
                titleRu = "Звонки и сообщения",
                level = "A2",
                category = "Aloqa",
                durationMinutes = 3,
                xpReward = 75,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 9,
                content = LessonContent(
                    grammarTipTitle = "Telefonda gaplashish va yozishish iboralari",
                    grammarTipBody = "Qo'ng'iroqda 'Алло, плохо слышно' (Alo, yomon eshitilyapti) yoki 'Я перезвоню через пять минут' (5 daqiqadan keyin qayta qo'ng'iroq qilaman) deyish juda tabiiy eshitiladi.",
                    dialogue = listOf(
                        DialogueLine("Farruh", "Алло, привет! Тебе удобно сейчас говорить?", "Allo, privet! Tebe udobno seychas govorit?", "Alo, salom! Hozir gaplashish qulaymi?"),
                        DialogueLine("Sergey", "Привет! Сейчас я на встрече, давай я перезвоню позже.", "Privet! Seychas ya na vstreche, davay ya perezvonyu pozje.", "Salom! Hozir uchrashuvdaman, keyinroq qayta qo'ng'iroq qilaman."),
                        DialogueLine("Farruh", "Хорошо, напиши мне сообщение в Телеграм.", "Xorosho, napishi mne soobsheniye v Telegram.", "Yaxshi, menga Telegramga xabar yozib yubor.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Перезвонить", "Perezvonit", "Qayta qo'ng'iroq qilmoq", "Я перезвоню вам вечером.", "Sizga kechqurun qayta qo'ng'iroq qilaman."),
                        VocabularyItem("Плохо слышно", "Ploxo slishno", "Yomon eshitilyapti", "Алло, вас очень плохо слышно.", "Alo, ovozingiz juda yomon eshitilyapti."),
                        VocabularyItem("Сообщение", "Soobsheniye", "Xabar", "Отправь мне сообщение.", "Menga xabar jo'nat."),
                        VocabularyItem("Удобно", "Udobno", "Qulay", "Вам удобно говорить?", "Gaplashish sizga qulaymi?"),
                        VocabularyItem("Занят", "Zanyat", "Bandman", "Простите, я сейчас занят.", "Kechirasiz, hozir bandman.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Men hozir bandman' qanday aytiladi?",
                            promptRu = "Я сейчас занят",
                            options = listOf("Я сейчас свободен", "Я сейчас занят", "Я плохо слышу", "Я перезвоню"),
                            correctIndex = 1,
                            explanationUz = "'Занят' — band (ayol kishi 'занята')."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Menga xabar yubor'",
                            targetWords = listOf("Отправь", "мне", "сообщение"),
                            distractorWords = listOf("слышно", "занят", "встреча"),
                            explanationUz = "'Отправь' — jo'nat / yubor."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Telefon iboralarini juftlang",
                            pairs = listOf(
                                WordPair("Перезвоню", "Qayta qo'ng'iroq qilaman"),
                                WordPair("Сообщение", "Xabar"),
                                WordPair("Занят", "Band"),
                                WordPair("Удобно", "Qulay")
                            ),
                            explanationUz = "Ish va shaxsiy qo'ng'iroqlarda darhol qo'llang."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Aloqa yomon bo'lganda nima deysiz?",
                            promptRu = "Плохо слышно",
                            options = listOf("Хорошо видно", "Плохо слышно", "Очень удобно", "Напиши мне"),
                            correctIndex = 1,
                            explanationUz = "'Слышно' — eshitilyapti."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_10_work_goals",
                orderIndex = 10,
                titleUz = "Ish, Maqsad va Intizom",
                titleRu = "Работа, цели и дисциплина",
                level = "A2",
                category = "Karyera va O'sish",
                durationMinutes = 3,
                xpReward = 80,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 10,
                content = LessonContent(
                    grammarTipTitle = "'Мне нужно...' — Zarurat va Harakat fe'llari",
                    grammarTipBody = "Dangasalikka qarshi eng kuchli ruscha ibora: 'Мне нужно сделать это сейчас' (Men buni hozir qilishim kerak). 'Надо' va 'Нужно' so'zlari 'kerak/zarur' degan ma'noni beradi.",
                    dialogue = listOf(
                        DialogueLine("Aziza", "Какая у тебя главная цель на этот месяц?", "Kakaya u tebya glavnaya tsel na etot mesyats?", "Bu oy uchun asosiy maqsading nima?"),
                        DialogueLine("Bekzod", "Мне нужно выучить двести новых слов на русском.", "Mne nujno viuchit dvesti novix slov na russkom.", "Men rus tilida ikki yuzta yangi so'z o'rganishim kerak."),
                        DialogueLine("Aziza", "Отличный план! Главное — не откладывать на потом.", "Otlichniy plan! Glavnoye — ne otkladivat na potom.", "Ajoyib reja! Asosiysi — keyinga qoldirmaslik.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Цель", "Tsel", "Maqsad", "У меня есть чёткая цель.", "Menda aniq maqsad bor."),
                        VocabularyItem("Мне нужно", "Mne nujno", "Menga kerak / ...ishim kerak", "Мне нужно закончить проект.", "Loyihani tugatishim kerak."),
                        VocabularyItem("Не откладывать", "Ne otkladivat", "Keyinga qoldirmaslik", "Не откладывай на завтра!", "Ertaga qoldirma!"),
                        VocabularyItem("Привычка", "Privichka", "Odat", "Хорошая привычка меняет жизнь.", "Yaxshi odat hayotni o'zgartiradi."),
                        VocabularyItem("Результат", "Rezultat", "Natija", "Результат зависит от тебя.", "Natija senga bog'liq.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Keyinga qoldirma!' rus tilida qanday aytiladi?",
                            promptRu = "Не откладывай на потом",
                            options = listOf("Не забывай", "Не откладывай на потом", "Не опаздывай", "Не начинай"),
                            correctIndex = 1,
                            explanationUz = "'Откладывать на потом' — keyinga surish (prokrastinatsiya)."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Menga natija kerak'",
                            targetWords = listOf("Мне", "нужен", "результат"),
                            distractorWords = listOf("потом", "привычка", "вчера"),
                            explanationUz = "Muzakkara (erkak jins) otlar bilan 'нужен' ishlatiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Maqsad so'zlarini juftlang",
                            pairs = listOf(
                                WordPair("Цель", "Maqsad"),
                                WordPair("Привычка", "Odat"),
                                WordPair("Результат", "Natija"),
                                WordPair("Сейчас", "Hozir")
                            ),
                            explanationUz = "Har bir kichik odat katta natijaga olib keladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Natija senga bog'liq' qaysi?",
                            promptRu = "Результат зависит от тебя",
                            options = listOf("Результат зависит от тебя", "Цель очень близко", "У меня есть план", "Начни сегодня"),
                            correctIndex = 0,
                            explanationUz = "'Зависит от...' — ...ga bog'liq."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_11_health_pharmacy",
                orderIndex = 11,
                titleUz = "Sog'liq va Dorixonada Yordam",
                titleRu = "Здоровье и аптека",
                level = "A2",
                category = "Sog'liq",
                durationMinutes = 3,
                xpReward = 75,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 11,
                content = LessonContent(
                    grammarTipTitle = "Og'riqni aytish: 'У меня болит...' (Menda ... og'riyapti)",
                    grammarTipBody = "Qayeringiz og'riyotganini aytish uchun 'У меня болит голова' (Boshim og'riyapti) yoki 'болит горло' (tomog'im og'riyapti) deng. Harorat uchun 'температура' so'zi ishlatiladi.",
                    dialogue = listOf(
                        DialogueLine("Mijoz", "Здравствуйте! У меня болит голова и есть температура.", "Zdravstvuyte! U menya bolit golova i yest temperatura.", "Assalomu alaykum! Boshim og'riyapti va isitmam bor."),
                        DialogueLine("Farmatsevt", "Вот эффективное лекарство. Принимайте после еды.", "Vot effektivnoye lekarstvo. Prinimayte posle yedi.", "Mana samarali dori. Ovqatdan keyin iching."),
                        DialogueLine("Mijoz", "Спасибо! Сколько раз в день?", "Spasibo! Skolko raz v den?", "Rahmat! Kuniga necha marta?")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Болит голова", "Bolit golova", "Bosh og'riyapti", "У меня сильно болит голова.", "Boshim qattiq og'riyapti."),
                        VocabularyItem("Лекарство", "Lekarstvo", "Dori", "Нужно купить лекарство.", "Dori sotib olish kerak."),
                        VocabularyItem("После еды", "Posle yedi", "Ovqatdan keyin", "Пейте воду после еды.", "Ovqatdan keyin suv iching."),
                        VocabularyItem("Здоровье", "Zdorovye", "Sog'liq", "Желаю вам крепкого здоровья!", "Sizga mustahkam sog'liq tilayman!"),
                        VocabularyItem("Помогите", "Pomogite", "Yordam bering", "Пожалуйста, помогите мне.", "Iltimos, menga yordam bering.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Ovqatdan keyin' rus tilida qanday bo'ladi?",
                            promptRu = "После еды",
                            options = listOf("До еды", "После еды", "Во время еды", "Без еды"),
                            correctIndex = 1,
                            explanationUz = "'До' = oldin, 'После' = keyin."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Mening boshim og'riyapti'",
                            targetWords = listOf("У", "меня", "болит", "голова"),
                            distractorWords = listOf("лекарство", "нет", "после"),
                            explanationUz = "Og'riqni ifodalashda 'У меня болит + tana a'zosi' ishlatiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Sog'liq so'zlarini juftlang",
                            pairs = listOf(
                                WordPair("Лекарство", "Dori"),
                                WordPair("Здоровье", "Sog'liq"),
                                WordPair("Голова", "Bosh"),
                                WordPair("Помогите", "Yordam bering")
                            ),
                            explanationUz = "Favqulodda holatlarda ham o'zingizni erkin tushuntira olasiz."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Kuniga necha marta?' qaysi?",
                            promptRu = "Сколько раз в день?",
                            options = listOf("Когда пить?", "Сколько раз в день?", "Сколько стоит?", "Где аптека?"),
                            correctIndex = 1,
                            explanationUz = "'Раз в день' — kuniga marta."
                        )
                    )
                )
            ),
            Lesson(
                id = "lesson_12_fluent_phrases",
                orderIndex = 12,
                titleUz = "Tezkor Suhbat: Tabiiy Eshitilish Sirlari",
                titleRu = "Живой разговорный русский",
                level = "B1",
                category = "Erkin muloqot",
                durationMinutes = 3,
                xpReward = 90,
                isAiGenerated = false,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = now + 12,
                content = LessonContent(
                    grammarTipTitle = "Ona tilidek gapirish uchun 4 bog'lovchi ibora",
                    grammarTipBody = "Suhbatda pauza paytida 'Кстати' (Aytgancha), 'Дело в том, что...' (Gap shundaki...), 'Договорились!' (Kelishdik!), 'Конечно' (Albatta) so'zlarini ishlatsangiz, rus tilingiz darhol B1 darajadek eshitiladi.",
                    dialogue = listOf(
                        DialogueLine("Dilshod", "Кстати, я уже свободно общаюсь на русском!", "Kstati, ya uje svobodno obshayus na russkom!", "Aytgancha, men allaqachon rus tilida erkin gaplashyapman!"),
                        DialogueLine("Elena", "Правда? Это впечатляет! В чём твой секрет?", "Pravda? Eto vpechatlyayet! V chyom tvoy sekret?", "Rostdanmi? Bu hayratlanarli! Siring nimada?"),
                        DialogueLine("Dilshod", "Дело в том, что я занимаюсь каждый день по пять минут.", "Delo v tom, chto ya zanimayus kajdiy den po pyat minut.", "Gap shundaki, men har kuni besh daqiqadan shug'ullanaman.")
                    ),
                    vocabulary = listOf(
                        VocabularyItem("Кстати", "Kstati", "Aytgancha", "Кстати, у меня есть идея.", "Aytgancha, menda bir fikr bor."),
                        VocabularyItem("Конечно", "Konechno", "Albatta", "Конечно, я помогу!", "Albatta, yordam beraman!"),
                        VocabularyItem("Договорились", "Dogovorilis", "Kelishdik", "Встречаемся в пять. Договорились!", "Beshda uchrashamiz. Kelishdik!"),
                        VocabularyItem("Дело в том, что", "Delo v tom, chto", "Gap shundaki...", "Дело в том, что я учусь.", "Gap shundaki, men o'rganyapman."),
                        VocabularyItem("Каждый день", "Kajdiy den", "Har kuni", "Я учусь каждый день.", "Men har kuni o'rganaman.")
                    ),
                    questions = listOf(
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "Mavzuni o'zgartirishda 'Aytgancha...' so'zi qaysi?",
                            promptRu = "Кстати",
                            options = listOf("Конечно", "Кстати", "Правда", "Поздно"),
                            correctIndex = 1,
                            explanationUz = "'Кстати' suhbatni tabiiy davom ettirish uchun ishlatiladi."
                        ),
                        QuizQuestion(
                            type = QuestionType.WORD_BUILDER,
                            promptUz = "Gap tuzing: 'Men har kuni shug'ullanaman'",
                            targetWords = listOf("Я", "занимаюсь", "каждый", "день"),
                            distractorWords = listOf("кстати", "вчера", "потом"),
                            explanationUz = "Muntazamlik har qanday tilni tez egallash kalitidir!"
                        ),
                        QuizQuestion(
                            type = QuestionType.MATCH_PAIRS,
                            promptUz = "Jonli suhbat iboralarini juftlang",
                            pairs = listOf(
                                WordPair("Кстати", "Aytgancha"),
                                WordPair("Конечно", "Albatta"),
                                WordPair("Договорились", "Kelishdik"),
                                WordPair("Правда?", "Rostdanmi?")
                            ),
                            explanationUz = "Tabriklaymiz! Siz rus tilida erkin muloqot bosqichidasiz."
                        ),
                        QuizQuestion(
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptUz = "'Kelishdik!' deyish uchun qaysi so'zni tanlaysiz?",
                            promptRu = "Договорились!",
                            options = listOf("До свидания!", "Договорились!", "Дело в том!", "Спасибо!"),
                            correctIndex = 1,
                            explanationUz = "'Договорились!' — barcha uchrashuv va rejalarni tasdiqlaydi."
                        )
                    )
                )
            )
        )
    }
}
