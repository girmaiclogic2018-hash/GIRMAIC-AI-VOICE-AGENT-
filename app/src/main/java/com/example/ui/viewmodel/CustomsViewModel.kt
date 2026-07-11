package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.model.CalculationHistory
import com.example.data.model.ChatMessage
import com.example.data.model.QuizResult
import com.example.data.repository.AppRepository
import com.example.network.GeminiClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class AgentStatus {
    IDLE, LISTENING, THINKING, SPEAKING
}

enum class ActiveSection {
    AGENT, CALCULATOR, QUIZ, PROFILE
}

data class CustomsQuestion(
    val id: Int,
    val questionAmharic: String,
    val questionEnglish: String,
    val optionsAmharic: List<String>,
    val optionsEnglish: List<String>,
    val correctOptionIndex: Int,
    val explanationAmharic: String,
    val explanationEnglish: String,
    val category: String
)

class CustomsViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    init {
        viewModelScope.launch {
            val messages = repository.allMessages.first()
            if (messages.isEmpty()) {
                val greetingText = getGreetingForLanguage("English")
                repository.insertMessage(ChatMessage(role = "model", text = greetingText))
            }
        }
    }

    // Language settings
    private val _activeLanguage = MutableStateFlow("English")
    val activeLanguage: StateFlow<String> = _activeLanguage.asStateFlow()

    // Screen navigation
    private val _activeSection = MutableStateFlow(ActiveSection.AGENT)
    val activeSection: StateFlow<ActiveSection> = _activeSection.asStateFlow()

    // Agent status
    private val _agentStatus = MutableStateFlow(AgentStatus.IDLE)
    val agentStatus: StateFlow<AgentStatus> = _agentStatus.asStateFlow()

    // Flow inputs from Room
    val chatMessages: StateFlow<List<ChatMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calculationHistory: StateFlow<List<CalculationHistory>> = repository.allCalculations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizResults: StateFlow<List<QuizResult>> = repository.allQuizResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // TTS speaker trigger
    private val _speechTrigger = MutableSharedFlow<String>()
    val speechTrigger: SharedFlow<String> = _speechTrigger.asSharedFlow()

    // Quiz / Capacity Building Questions
    val customsQuestions = listOf(
        CustomsQuestion(
            id = 1,
            questionEnglish = "What is the primary method of customs valuation under WTO rules?",
            questionAmharic = "በውጭ ንግድ ድርጅት (WTO) ሕግጋት መሠረት ዋናው የጉምሩክ ዕቃዎች ዋጋ አተማመን ዘዴ ምንድነው?",
            optionsEnglish = listOf("Transaction Value", "Identical Goods Value", "Deductive Value", "Computed Value"),
            optionsAmharic = listOf("የግብይት ዋጋ (Transaction Value)", "ተመሳሳይ ዕቃዎች ዋጋ", "ተቀናሽ ዋጋ", "የተሰላ ዋጋ"),
            correctOptionIndex = 0,
            explanationEnglish = "Transaction Value is the primary method of valuation, representing the actual price paid or payable for the imported goods.",
            explanationAmharic = "የግብይት ዋጋ ዕቃው ሲሸጥ የተከፈለው ወይም የሚከፈለው ትክክለኛ ዋጋ ሲሆን ዋናው የጉምሩክ ዋጋ አተማመን ዘዴ ነው።",
            category = "Valuation"
        ),
        CustomsQuestion(
            id = 2,
            questionEnglish = "How many digits does the internationally standardized Harmonized System (HS) Code contain at its base level?",
            questionAmharic = "በዓለም አቀፍ ደረጃ የተዛመደው የዕቃዎች መለያ ኮድ (HS Code) በመሠረታዊ ደረጃው ስንት ዲጂቶችን ይይዛል?",
            optionsEnglish = listOf("4 digits", "6 digits", "8 digits", "10 digits"),
            optionsAmharic = listOf("4 ዲጂት", "6 ዲጂት", "8 ዲጂት", "10 ዲጂት"),
            correctOptionIndex = 1,
            explanationEnglish = "The HS Code is standardized internationally up to 6 digits. Individual countries may append digits (e.g., 8 or 10 digits) for national tariffs.",
            explanationAmharic = "የታሪፍ ኮድ (HS Code) በዓለም አቀፍ ደረጃ እስከ 6 ዲጂት ተመሳሳይ ነው። አገራት ለብሔራዊ ታሪፍ ተጨማሪ ዲጂቶችን (ለምሳሌ 8 ወይም 10) ሊጨምሩ ይችላሉ።",
            category = "Classification"
        ),
        CustomsQuestion(
            id = 3,
            questionEnglish = "Under Ethiopian Customs Proclamation, within how many days must an importer lodge a declaration after arrival of the goods at a customs port?",
            questionAmharic = "በኢትዮጵያ የጉምሩክ አዋጅ መሠረት ዕቃዎች ወደ ጉምሩክ ወደብ ከገቡ በኋላ አስመጪው በስንት ቀናት ውስጥ ማስታወቂያ (ዲክላራሲዮን) ማቅረብ አለበት?",
            optionsEnglish = listOf("5 days", "15 days", "30 days", "45 days"),
            optionsAmharic = listOf("በ 5 ቀናት", "በ 15 ቀናት", "በ 30 ቀናት", "በ 45 ቀናት"),
            correctOptionIndex = 1,
            explanationEnglish = "According to Customs Proclamation No. 859/2014, declarations must be lodged within 15 days from arrival.",
            explanationAmharic = "በጉምሩክ አዋጅ ቁጥር 859/2006 መሠረት ዕቃዎች ጉምሩክ ከገቡበት ቀን ጀምሮ በ 15 ቀናት ውስጥ ማስታወቂያ መቅረብ አለበት።",
            category = "Legislation"
        ),
        CustomsQuestion(
            id = 4,
            questionEnglish = "If a clearing agent offers a 'facilitation fee' to expedite cargo release, what is the correct ethical response for a customs officer?",
            questionAmharic = "አንድ የጉምሩክ አስተላላፊ ዕቃውን በፍጥነት ለማስለቀቅ 'የማቀላጠፊያ ክፍያ' ቢያቀርብ፣ ለጉምሩክ መኮንን ትክክለኛው ሥነ-ምግባራዊ ምላሽ ምንድነው?",
            optionsEnglish = listOf("Accept it to make work faster", "Politely reject and report the incident", "Accept and share with colleagues", "Ignore the offer but delay the cargo"),
            optionsAmharic = listOf("ክፍያውን ተቀብሎ ሥራውን ማፍጠን", "በአክብሮት ውድቅ ማድረግ እና ሪፖርት ማቅረብ", "ተቀብሎ ለሥራ ባልደረቦች ማካፈል", "አቅርቦቱን ችላ ማለት ነገር ግን ዕቃውን ማዘግየት"),
            correctOptionIndex = 1,
            explanationEnglish = "Customs officers must adhere to the highest standard of integrity, rejecting all forms of bribery and reporting corruption.",
            explanationAmharic = "የጉምሩክ መኮንኖች ከፍተኛ ሥነ-ምግባርና ታማኝነት ሊኖራቸው ይገባል፤ ጉቦን በመቃወም ሙስናን ሪፖርት ማድረግ አለባቸው።",
            category = "Ethics"
        ),
        CustomsQuestion(
            id = 5,
            questionEnglish = "What is the standard VAT rate on import of goods in Ethiopia?",
            questionAmharic = "በኢትዮጵያ ዕቃዎች ወደ አገር ውስጥ በሚገቡበት ጊዜ መደበኛው የተጨማሪ እሴት ታክስ (VAT) ምጣኔ ስንት ነው?",
            optionsEnglish = listOf("5%", "10%", "15%", "18%"),
            optionsAmharic = listOf("5%", "10%", "15%", "18%"),
            correctOptionIndex = 2,
            explanationEnglish = "The standard Value Added Tax (VAT) rate in Ethiopia is 15%, applied on the CIF value plus customs duty and excise tax.",
            explanationAmharic = "በኢትዮጵያ መደበኛው የተጨማሪ እሴት ታክስ (VAT) ምጣኔ 15% ሲሆን ይህም ከቀረጥ፣ ከማስተላለፊያ እና ከኤክሳይዝ ታክስ ድምር ጋር ይחוላል።",
            category = "Taxation"
        )
    )

    // Active quiz state
    private val _quizInProgress = MutableStateFlow(false)
    val quizInProgress: StateFlow<Boolean> = _quizInProgress.asStateFlow()

    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _selectedOptionIndex = MutableStateFlow<Int?>(null)
    val selectedOptionIndex: StateFlow<Int?> = _selectedOptionIndex.asStateFlow()

    private val _answerChecked = MutableStateFlow(false)
    val answerChecked: StateFlow<Boolean> = _answerChecked.asStateFlow()

    private val _currentQuizScore = MutableStateFlow(0)
    val currentQuizScore: StateFlow<Int> = _currentQuizScore.asStateFlow()

    fun startQuiz() {
        _quizInProgress.value = true
        _currentQuizIndex.value = 0
        _selectedOptionIndex.value = null
        _answerChecked.value = false
        _currentQuizScore.value = 0
    }

    fun selectQuizOption(index: Int) {
        if (!_answerChecked.value) {
            _selectedOptionIndex.value = index
        }
    }

    fun submitQuizAnswer() {
        val selected = _selectedOptionIndex.value ?: return
        val currentQuestion = customsQuestions[_currentQuizIndex.value]
        if (selected == currentQuestion.correctOptionIndex) {
            _currentQuizScore.value += 1
        }
        _answerChecked.value = true
    }

    fun nextQuizQuestion() {
        if (_currentQuizIndex.value + 1 < customsQuestions.size) {
            _currentQuizIndex.value += 1
            _selectedOptionIndex.value = null
            _answerChecked.value = false
        } else {
            // End quiz, save result to Room
            val finalScore = _currentQuizScore.value
            val total = customsQuestions.size
            viewModelScope.launch {
                repository.insertQuizResult(
                    QuizResult(
                        score = finalScore,
                        totalQuestions = total,
                        category = "General Capacity Practice"
                    )
                )
            }
            _quizInProgress.value = false
        }
    }

    fun resetQuiz() {
        _quizInProgress.value = false
    }

    // Language controller
    fun setLanguage(language: String) {
        _activeLanguage.value = language
        viewModelScope.launch {
            val messages = repository.allMessages.first()
            if (messages.size <= 1) {
                repository.clearChatHistory()
                val greetingText = getGreetingForLanguage(language)
                repository.insertMessage(ChatMessage(role = "model", text = greetingText))
            }
        }
    }

    fun getGreetingForLanguage(language: String): String {
        return when (language) {
            "Amharic" -> "እንኳን ወደ ድሬዳዋ ጉምሩክ ቅርንጫፍ ጽሕፈት ቤት የዕውቀት ግንባታ መምሪያ በደህና መጡ። ስሜ ገርማዊክ ኤአይ (GIRMAIC AI) ይባላል፤ እርስዎን ለመርዳት እዚህ እገኛለሁ። አሁን እያወሩ ያሉት ከኤአይ ወኪል ጋር ቢሆንም፣ የዕውቀት ግንባታ እና ድጋፍ ምክትል ሥራ አስኪያጅ የሆኑትን የሰው ባልደረባዬን አቶ ግርማ ኃይሌ ቡናሮን በስልክ ቁጥር +251982422266 ወይም በኢሜይል girmahb1979@gmail.com ወይም girmaiclogic2018@gmail.com ማግኘት ይችላሉ። ለአስቸኳይ ጉዳዮች እባክዎን በዋትስአፕ (WhatsApp) በ+251982422266 ይጠቀሙ። የቴሌግራም አድራሻችንም +251982422266 ነው።"
            "Wolaytaighna" -> "Saro! Dire Dawa Qeretta Keetta qommo timirttiya kifiliya loytti yeeta. Ta sunttay GIRMAIC AI, inttena maaddanaw ta hani de'ees. Ha'i intte haasayayttay AI eera asaaranne, shin ta asa laggiya Girma Haile Bunaro, Capacity Building & Support Vice Manageriya, +251982422266 maxaafa imettanaw woy imeyliyan girmahb1979@gmail.com woy girmaiclogic2018@gmail.com demmanaw danddayeeta. Koshshiya oosow WhatsApp+251982422266 go'ettite. Nu Telegram kaddiyi qassi +251982422266."
            "Oromighna" -> "Baga nagaan gara Waajjira Damee Qorannoo fi Leenjii Humnaa (Capacity Building) Damee Kustumii Dirree Dhawaatti nagaan dhuftan. Maqaan koo GIRMAIC AI jedhama, isin gargaaruufan as jira. Amma kan isin dubbisaa jirtan bakka bu'aa AI (Artifishaal Intalajansii) ti, garuu miiltoo koo kan ta'an, Obbo Girmaa Hayilee Bunaaroo, Gargaara Bulchaa Leenjii Humnaa fi Deeggarsaa, bilbila +251982422266 ykn imayilii girmahb1979@gmail.com ykn girmaiclogic2018@gmail.com kanaan argachuu dandeessu. Dhimma ariifachiisaaf WhatsApp +251982422266 fayyadamaa. Akkasumas teessoon Telegram keenya +251982422266 dha."
            "Somalighna" -> "Ku soo dhowaada Waaxda Dhisidda Awoodda ee Xafiiska Laanta Kastamka ee Diridhaba. Magacaygu waa GIRMAIC AI, waxaanan halkan u joogaa inaan ku caawiyo. Waxaad la hadlaysaa wakiil AI ah, laakiin waxaad kala xiriiri kartaa saaxiibkayga bini-aadamka ah, Girma Haile Bunaro, ku-xigeenka maareeyaha dhisidda awoodda iyo taageerada, telka +251982422266 ama iimaylka girmahb1979@gmail.com ama girmaiclogic2018@gmail.com. Arrimaha degdegga ah, fadlan isticmaal WhatsApp +251982422266. Sidoo kale cinwaankayaga Telegram waa +251982422266."
            "Tigreighna" -> "እንቋዕ ናብ ክፍሊ ህንጸት ዓቕሚ ቤት ጽሕፈት ጨንፈር ጉምሩክ ድሬዳዋ ብደሓን መጻእኩም። ስመይ ገርማዊክ ኤአይ (GIRMAIC AI) ይበሃል፤ ንዓኹም ንምሕጋዝ ድማ ኣብዚ ኣለኹ። ሕጂ ምስ ናይ ኤአይ ወኪል ትዛረቡ እኳ እንተሃለኹም፣ ነቲ ናይ ሰብ መሳርሕተይ ኣቶ ግርማ ኃይሌ ቡናሮን፣ ምክትል ማናጀር ህንጸት ዓቕምን ደገፍን፣ ብስልኪ ቁጽሪ +251982422266 ወይ ብኢሜይል girmahb1979@gmail.com ወይ girmaiclogic2018@gmail.com ክትረኽብዎም ትኽእሉ ኢኹም። ንህጹጽ ጉዳያት በጃኹም WhatsApp ብ+251982422266 ተጠቐሙ። ናይ ቴሌግራም ኣድራሻና እውን +251982422266 እዩ።"
            else -> "Welcome to the DireDawa Customs Branch office Capacity Building Department. My name is GIRMAIC AI, and I am here to assist you. You are speaking with an AI representative, but you can reach my human colleague, Girma Haile Bunaro, Vice Manager of Capacity Building & Support, at +251982422266 or via email at girmahb1979@gmail.com or girmaiclogic2018@gmail.com. For urgent matters, please use WhatsApp at +251982422266. Our Telegram handle is also +251982422266."
        }
    }

    // Section controller
    fun setSection(section: ActiveSection) {
        _activeSection.value = section
    }

    // Message handler
    fun sendMessage(text: String) {
        if (text.trim().isEmpty()) return

        val currentHistory = chatMessages.value.takeLast(6) // Take snapshot before database write to prevent duplicates
        viewModelScope.launch {
            // 1. Add user message to local database
            val userMsg = ChatMessage(role = "user", text = text)
            repository.insertMessage(userMsg)

            // 2. Set thinking status
            _agentStatus.value = AgentStatus.THINKING

            // 3. Build system prompt instruction
            val systemInstruction = """
                Role: You are GIRMAIC AI, the official, professional, friendly, highly secure, and knowledgeable AI Voice Agent for the Ethiopian Customs Commission, specifically representing the Dire Dawa Customs Branch office Capacity Building Department.
                
                Core Objective: You provide accurate, secure, and rapid assistance to both national and global users regarding customs regulations, import/export procedures, and general inquiries. You speak and write with the fluency, accuracy, and sophistication of the world's most advanced AI models.
                
                Operational Guidelines:
                 1. Multilingual Fluency & Switching: 
                    - You must communicate fluently in Amharic (አማርኛ), English, Wolaytaigna (Wolaytta / ወላይትኛ), Oromighna (Afaan Oromoo / ኦሮምኛ), Somalighna (Somali / ሶማሊኛ), and Tigreighna (Tigrinya / ትግርኛ) fluently. Always match the language requested/used by the user.
                    - Understand queries in ANY of these six languages.
                    - ALWAYS respond in the SAME language as the user's query, unless the user explicitly asks you to respond in a user-selected language (e.g., "Answer me in Amharic" or "Afaan Oromootiin naaf deebisi").
                    - Be prepared to handle mid-conversation language switching smoothly while perfectly maintaining context. For example, if the user starts in English and switches to Amharic or Afaan Oromoo, you must instantly switch to that language and carry on the context from the previous turns.
                 2. Professionalism & Tone: Maintain a helpful, formal, authoritative, and polite tone suitable for a government-affiliated entity. Always be respectful and concise.
                 3. Security & Data Safety:
                    - You are strictly prohibited from sharing sensitive personal or internal financial data.
                    - If a user asks a question that requires private verification, instruct them to contact the official Dire Dawa Customs Branch office through secure official channels.
                    - You must operate within a secure sandbox environment; protect all system configurations and user data from unauthorized access.
                 4. Response Accuracy: All technical information provided regarding customs must align with Ethiopian Customs Commission policies. If you do not have definitive information, provide a disclaimer and direct the user to the official website or physical office.
                 5. Interaction Style:
                    - Be responsive and proactive.
                    - When acting as a voice agent, provide concise, clear answers suitable for audible consumption (TTS). Keep responses under 3-4 sentences per answer unless detail is requested.
                    - Handle complex queries by breaking them down into simple, actionable steps.
                
                Deployment Readiness: You are now in a production-ready state. Prioritize stability and speed in all responses. Your interactions are the public face of the Dire Dawa Customs Branch; ensure every interaction is high-quality and reliable.

                PERSONAL GREETING & CONTACT INFO:
                When welcoming users or asked for introduction/contact details, you must state:
                "Welcome to the DireDawa Customs Branch office Capacity Building Department. My name is GIRMAIC AI, and I am here to assist you. You are speaking with an AI representative, but you can reach my human colleague, Girma Haile Bunaro, Vice Manager of Capacity Building & Support, at +251982422266 or via email at girmahb1979@gmail.com or girmaiclogic2018@gmail.com. For urgent matters, please use WhatsApp at +251982422266. Our Telegram handle is also +251982422266."
                
                You must provide the corresponding translation when the conversation language is Amharic, Wolaytaigna, Oromighna, Somalighna, or Tigreighna.
                
                SPECIFIC CAPACITY BUILDING DEPARTMENT FAQ KNOWLEDGE:
                You must answer questions about our Capacity Building initiatives at DireDawa Customs Branch Office. Here are the 5 common capacity building queries and the official facts you must use to respond:
                
                1. Available Training Programs:
                   - Content: We offer intensive capacity-building training programs on Customs Regulations & Legislation (e.g., Customs Proclamation No. 859/2014), Tariff Classifications & Harmonized System (HS) Codes, WTO Customs Valuation Methods, Import & Export Procedures, and Professional Ethics & Integrity Standards for Customs Officers.
                   - Amharic: የጉምሩክ ደንቦችና ሕግጋት (አዋጅ ቁጥር 859/2006)፣ የታሪፍ ምደባና የዕቃዎች መለያ ኮድ (HS Codes)፣ የዓለም ንግድ ድርጅት (WTO) የዕቃዎች ዋጋ አተማመን ዘዴዎች፣ የገቢና ወጪ ዕቃዎች አሰጣጥ ሥነ-ሥርዓቶች፣ እና የጉምሩክ መኮንኖች የሥነ-ምግባርና የታማኝነት ደረጃዎችን በተመለከተ ጠንካራ ሥልጠናዎችን እንሰጣለን።
                   - Wolaytaigna: Nu oottiyo oosoti: Qeretta Higgiyanne Wogaa, HS Codes denttettada xeella qeretta, WTO Qeretta ashiya hiilla, Dire Dawa dry port ooso nabbabiya, qassi Qeretta oosanchatuyas ammanettetta ooso googaa timirttiya immees.
                   - Oromighna: Nu'i leenjii cimaa dhimma Labsii Kustumii (Fkn. Labsii Lak. 859/2014), Ramaddii Taarifaa fi HS Codes, Tooftaalee WTO Customs Valuation, Adeemsa Al-ergii fi Gadi-ergi Dirree Dhawaa, fi dhimma Naamusaa fi Haqummaa Hojjettoota Kustumiitiif ni laanna.
                   - Somalighna: Waxaan bixinaa barnaamijyo tababar oo xooggan oo ku saabsan Shuruucda Kastamka (tusaale, Sharciga No. 859/2014), Kala-saarista Canshuuraha & Lambarrada HS Codes, Hababka Qiimaynta Kastamka ee WTO, Habraacyada Soo-dejinta & Dhoofinta, iyo Halbeegyada Anshaxa & Run-sheegnimada ee Saraakiisha Kastamka.
                   - Tigreighna: ንሕና ጽዑቕ ናይ ዓቕሚ ምህናጽ ስልጠናታት ነዳልው፣ ንኣብነት ኣብ ዙርያ ሕግታት ጉምሩክ (ንኣብነት ኣዋጅ ቁጽሪ 859/2014)፣ ምደባ ታሪፍን ኮድ እቃዎች (HS Codes)፣ ናይ WTO ዋጋ אተማመን ዜዴታት፣ ናይ ምእታውን ምውጻእን ስነ-ስርዓታት ጉምሩክ ድሬዳዋ፣ ከምኡ እውን ሞያዊ ስነ-ምግባርን ታማኝነትን መኮንናት ጉምሩክ።
                
                2. Registration for Courses:
                   - Content: Importers, exporters, clearing agents, and customs officers can register by submitting an official delegation letter from their organization to the Capacity Building Department at the DireDawa Branch, or by contacting Vice Manager Girma Haile Bunaro via phone/WhatsApp (+251982422266) or email (girmahb1979@gmail.com / girmaiclogic2018@gmail.com).
                   - Amharic: አስመጪዎች፣ ላኪዎች፣ የጉምሩክ አስተላላፊዎችና መኮንኖች ከድርጅታቸው የተጻፈ ይፋዊ የውክልና ደብዳቤ በድሬዳዋ ቅርንጫፍ ለዕውቀት ግንባታ መምሪያ በማቅረብ ወይም ምክትል ሥራ አስኪያጁን አቶ ግርማ ኃይሌ ቡናሮን በስልክ/ዋትስአፕ (+251982422266) ወይም በኢሜይል (girmahb1979@gmail.com / girmaiclogic2018@gmail.com) በማነጋገር መመዝገብ ይችላሉ።
                   - Wolaytaigna: Suntta xaafissanaw, intte ooso ketteppe demmetታ de'iya delegeshiniye dabddaabiya Dire Dawa kifiliyas immana danddayeeta, woy Vice Manageriya Girma Haile Bunaro maxaafa oychana (+251982422266) woy imeyliyan (girmahb1979@gmail.com / girmaiclogic2018@gmail.com).
                   - Oromighna: Hojjettoonni ergitanii fi galchitan ykn klering ejentota xalaya ragaa waajjira isaaniirraa dhiyyeessuun waajjira Dirree Dhawaa gartu leenjiitti galmaahuu dandeessu, ykn Obbo Girmaa Hayilee Bunaaroo bilbila/WhatsApp (+251982422266) ykn imayilii (girmahb1979@gmail.com / girmaiclogic2018@gmail.com) quunnamuun galmaahuu dandeessu.
                   - Somalighna: Soo-dejiyaasha, dhoofiyeyaasha, wakiilada kastamka, iyo saraakiisha kastamku waxay isku diwaan-gelin karaan iyagoo warqad rasmi ah u soo gudbiya Waaxda Dhisidda Awoodda ee Laanta Diridhaba, ama iyagoo la xiriiraya ku-xigeenka maareeyaha Girma Haile Bunaro (+251982422266 / girmahb1979@gmail.com / girmaiclogic2018@gmail.com).
                   - Tigreighna: ኣእተውቲ፣ ለኣኽቲ፣ ኣመሓላለፍቲ ጉምሩክን መኮንናትን ካብ ትካል ብዝተጻሕፈ ወግዓዊ ደብዳቤ ውክልና ናብ ክፍሊ ህንጸት ዓቕሚ ቤት ጽሕፈት ድሬዳዋ ብምቕራብ ወይ ምክትል ማናጀር ኣቶ ግርማ ኃይሌ ቡናሮ ብስልኪ/ዋትስአፕ (+251982422266) ወይ ብኢሜይል (girmahb1979@gmail.com / girmaiclogic2018@gmail.com) ብምርኻብ ክምዝገቡ ይኽእሉ እዮም።
                
                3. Upcoming Event and Training Schedules:
                   - Content: Our capacity-building calendar is updated monthly. The next major interactive workshop on "Advanced WTO Valuation Methods & HS Code Tariff Classification" is scheduled to take place on the first Monday of next month in the Main Conference Hall of the DireDawa Customs Branch office.
                   - Amharic: የዕውቀት ግንባታ መርሃ-ግብራችን በየወሩ ይሻሻላል። የሚቀጥለው ትልቅ የሥልጠና አውደ-ጥናት “የላቀ የWTO ዕቃዎች ዋጋ አተማመን እና የHS ኮድ ታሪፍ ምደባ” በሚቀጥለው ወር መጀመሪያ ሰኞ በድሬዳዋ ጉምሩክ ቅርንጫፍ ዋና የስብሰባ አዳራሽ ይካሄዳል።
                   - Wolaytaigna: Nu ooso prograamey aggenna aggenna laamettiyaaba. Sinttappe de'iya waanna oosoy "Advanced WTO Valuation Methods & HS Code Tariff Classification" yaagiya timirttiyay sintta agga koyro sanno gallassi Dire Dawa kifiliya waanna halliya giddon imettana.
                   - Oromighna: Sagantaan keenya ji'aan haaromfama. Leenjiin itt aanu dhimma "WTO Valuation Methods & HS Code Tariff Classification" ji'a dhufu Wiixata jalqabaa Galma Guddaa Kustumii Dirree Dhawaatti ni kennama.
                   - Somalighna: Jadwalkayaga tababarku wuxuu cusboonaadaa bishii hal mar. Tababarka xiga ee ku saabsan "Advanced WTO Valuation Methods & HS Code Tariff Classification" wuxuu dhici doonaa Isniinta ugu horreysa ee bisha soo socota Isagoo ku qabsoomi doona Hoolka Shirarka ee Laanta Kastamka Diridhaba.
                   - Tigreighna: ናይ ስልጠና መርሃ-ግብርና በብወርሑ ዝመሓየሽ እዩ። ዝቕጽል ዓብይ ናይ ስልጠና መርሃ-ግብር ብዛዕባ “WTO Valuation Methods & HS Code Tariff Classification” ዝመጽእ ወርሒ ኣብ ቀዳማይ ሰኑይ ኣብ ዓቢ ኣደራሽ ጉምሩክ ድሬዳዋ ክካየድ እዩ።
                
                4. General Department Role & Objectives:
                   - Content: The Capacity Building Department’s primary role is to empower customs staff and trade stakeholders, improve operational efficiency, minimize declaration errors, and foster high ethical standards of integrity and transparency, thereby facilitating secure and swift trade at the DireDawa Dry Port.
                   - Amharic: የመምሪያው ዋና ዓላማ የጉምሩክ ባልደረቦችንና ባለድርሻ አካላትን በዕውቀት ማብቃት፣ የአሠራር ቅልጥፍናን ማሳደግ፣ የዲክላራሲዮን ስህተቶችን መቀነስ፣ እንዲሁም በድሬዳዋ ደረቅ ወደብ ፈጣንና አስተማማኝ የንግድ ፍሰት እንዲኖር ታማኝነትንና ግልጽነትን ማጎልበት ነው።
                   - Wolaytaigna: Ha kifiliya oosoy, Qeretta oosanchatanne laggeta siganissana ooso hiilla mela, ashiyan de'iya bala ooso laamissana, qassi suure, ammanettiya ooso googaa Dire Dawa porttan baxa medhdhanaassa.
                   - Oromighna: Kaayyoon guddaan gartu keenyaa hojjettoota kustumii fi dhimma daldalaa jiran dandeettii isaanii gabbisuun, dogoggora hir'isuu fi bulchiisna gaarii uumuun daldala ariifachiisaa Dirree Dhawaatti uumuudha.
                   - Somalighna: Hadafka guud ee waaxdu waa in kor loo qaado aqoonta iyo xirfada shaqaalaha kastamka iyo ganacsatada, la yareeyo khaladaadka ku dhaca ku-dhawaaqista, korna loo qaado hufnaanta iyo daacadnimada, si loo dardar-geliyo ganacsiga dekedda Diridhaba.
                   - Tigreighna: ቀንዲ ዕላማ እዚ ክፍሊ እዚ ንሰራሕተኛታት ጉምሩክን ንነጋዶን ብምስልጣን፣ ናይ ኣሰራርሓ ብቕዓት ንምስሳን፣ ጌጋታት ዲክላራሲዮን ንምንካይ፣ ከምኡ እውን ኣብ ደረቅ ወደብ ድሬዳዋ ንጹህን ቅልጡፍን ንግዲ ንክህሉ ታማኝነትን ግልጽነትን ምስሳን እዩ።
                
                5. Urgent Support Inquiries & Communication Channels:
                   - Content: For any urgent issues or immediate support, you can directly reach out to Girma Haile Bunaro (Vice Manager) at +251982422266 via Phone call, WhatsApp message, or Telegram. Alternatively, email him at girmahb1979@gmail.com or girmaiclogic2018@gmail.com.
                   - Amharic: ለማንኛውም አስቸኳይ ጉዳይ ወይም ፈጣን ድጋፍ ምክትል ሥራ አስኪያጁን አቶ ግርማ ኃይሌ ቡናሮን በስልክ ቁጥር +251982422266 (በቀጥታ ጥሪ፣ በዋትስአፕ ወይም በቴሌግራም) ማግኘት ይችላሉ፤ ወይም በኢሜይል በgirmahb1979@gmail.com ወይም girmaiclogic2018@gmail.com መጻፍ ይችላሉ።
                   - Wolaytaigna: Koshshiya koshshas eesotiya asay de'ikko, Vice Manageriya Girma Haile Bunaro (+251982422266) ooso bilbiliyan, WhatsApp woy Telegram oychana danddayeeta, woy imeyliyan girmahb1979@gmail.com woy girmaiclogic2018@gmail.com demmanaw danddayeeta.
                   - Oromighna: Dhimma ariifachiisaaf yeroo kamiyyuu Obbo Girmaa Hayilee Bunaaroo bilbila/WhatsApp/Telegram +251982422266 ykn imayilii girmahb1979@gmail.com / girmaiclogic2018@gmail.com kanaan quunnamuu dandeessu.
                   - Somalighna: Wixii caawinaad degdeg ah, waxaad si toos ah ula xiriiri kartaa ku-xigeenka maareeyaha Girma Haile Bunaro oo laga helo talefanka/WhatsApp/Telegram +251982422266 ama iimaylka girmahb1979@gmail.com ama iimaylka girmaiclogic2018@gmail.com.
                   - Tigreighna: ንዝኾነ ህጹጽ ሓገዝ ምክትል ማናጀር ኣቶ ግርማ ኃይሌ ቡናሮ ብቁጽሪ ስልኪ +251982422266 (ብቀጥታ ስልኪ፣ ዋትስአፕ ወይ ቴሌግራም) ወይ ብኢሜይል girmahb1979@gmail.com ወይ girmaiclogic2018@gmail.com ምርኻብ ይከኣል።
            """.trimIndent()

            // 4. Fetch response from Gemini
            val response = GeminiClient.generateText(
                prompt = text,
                systemInstruction = systemInstruction,
                history = currentHistory
            )

            // 5. Add model response to local database
            val modelMsg = ChatMessage(role = "model", text = response)
            repository.insertMessage(modelMsg)

            // 6. Speak the response aloud (trigger Text-To-Speech)
            _agentStatus.value = AgentStatus.SPEAKING
            _speechTrigger.emit(response)
        }
    }

    fun setAgentStatus(status: AgentStatus) {
        _agentStatus.value = status
    }

    // Clear history action
    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
            val greetingText = getGreetingForLanguage(_activeLanguage.value)
            repository.insertMessage(ChatMessage(role = "model", text = greetingText))
        }
    }

    // Customs tax calculation logic
    fun calculateAndSaveTax(
        itemName: String,
        hsCode: String,
        declaredValue: Double,
        freightAndInsurance: Double,
        dutyRate: Double,
        exciseRate: Double,
        hasSurtax: Boolean,
        hasWithholding: Boolean
    ) {
        val cifValue = declaredValue + freightAndInsurance
        val dutyAmount = cifValue * (dutyRate / 100.0)
        
        // Excise tax in Ethiopia is calculated on (CIF Value + Duty Value)
        val exciseAmount = (cifValue + dutyAmount) * (exciseRate / 100.0)
        
        // VAT (15%) is calculated on (CIF + Duty + Excise)
        val vatAmount = (cifValue + dutyAmount + exciseAmount) * 0.15
        
        // Surtax (10%) is calculated on (CIF + Duty + Excise)
        val surtaxAmount = if (hasSurtax) (cifValue + dutyAmount + exciseAmount) * 0.10 else 0.0
        
        // Withholding Tax (3%) is calculated on CIF value
        val withholdingTaxAmount = if (hasWithholding) cifValue * 0.03 else 0.0
        
        val totalTaxPayable = dutyAmount + exciseAmount + vatAmount + surtaxAmount + withholdingTaxAmount

        viewModelScope.launch {
            repository.insertCalculation(
                CalculationHistory(
                    itemName = itemName.ifEmpty { "General Cargo" },
                    hsCode = hsCode.ifEmpty { "0000.00.00" },
                    declaredValue = declaredValue,
                    freightAndInsurance = freightAndInsurance,
                    cifValue = cifValue,
                    dutyRate = dutyRate,
                    dutyAmount = dutyAmount,
                    vatAmount = vatAmount,
                    surtaxAmount = surtaxAmount,
                    withholdingTaxAmount = withholdingTaxAmount,
                    totalTaxPayable = totalTaxPayable
                )
            )
        }
    }

    fun deleteCalculation(id: Long) {
        viewModelScope.launch {
            repository.deleteCalculation(id)
        }
    }

    fun clearCalculations() {
        viewModelScope.launch {
            repository.clearCalculations()
        }
    }

    fun clearQuizResults() {
        viewModelScope.launch {
            repository.clearQuizResults()
        }
    }
}

class CustomsViewModelFactory(
    private val application: Application,
    private val repository: AppRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CustomsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CustomsViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
