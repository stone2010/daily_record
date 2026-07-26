package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.DiaryEntity
import com.example.data.model.NotebookEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.DiaryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val preferences = UserPreferencesRepository(application)
    val repository = DiaryRepository(
        diaryDao = database.diaryDao(),
        notebookDao = database.notebookDao(),
        userPreferences = preferences
    )

    // Flow states
    val allDiaries: StateFlow<List<DiaryEntity>> = repository.allDiaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotebooks: StateFlow<List<NotebookEntity>> = repository.allNotebooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quickMode: StateFlow<Boolean> = repository.quickModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val autoSync: StateFlow<Boolean> = repository.autoSyncFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val fontSize: StateFlow<String> = repository.fontSizeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Medium")

    val themeColor: StateFlow<String> = repository.themeColorFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Indigo")

    val startupScreen: StateFlow<String> = repository.startupScreenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "home")

    val userId: StateFlow<String?> = repository.userIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userEmail: StateFlow<String?> = repository.userEmailFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Filter & Search states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedNotebookId = MutableStateFlow<String?>(null)
    val selectedNotebookId: StateFlow<String?> = _selectedNotebookId.asStateFlow()

    private val _selectedTag = MutableStateFlow<String?>(null)
    val selectedTag: StateFlow<String?> = _selectedTag.asStateFlow()

    private val _filterFavoriteOnly = MutableStateFlow(false)
    val filterFavoriteOnly: StateFlow<Boolean> = _filterFavoriteOnly.asStateFlow()

    // Sync state
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    // Calendar selected date
    private val _selectedDateMs = MutableStateFlow<Long?>(null)
    val selectedDateMs: StateFlow<Long?> = _selectedDateMs.asStateFlow()

    // Auth Modal State
    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    private val _authIsRegisterMode = MutableStateFlow(false)
    val authIsRegisterMode: StateFlow<Boolean> = _authIsRegisterMode.asStateFlow()

    private val _authEmailInput = MutableStateFlow("")
    val authEmailInput: StateFlow<String> = _authEmailInput.asStateFlow()

    private val _authPasswordInput = MutableStateFlow("")
    val authPasswordInput: StateFlow<String> = _authPasswordInput.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    // Export/Import State
    private val _showExportDialog = MutableStateFlow(false)
    val showExportDialog: StateFlow<Boolean> = _showExportDialog.asStateFlow()

    private val _exportText = MutableStateFlow("")
    val exportText: StateFlow<String> = _exportText.asStateFlow()

    private val _exportType = MutableStateFlow("JSON")
    val exportType: StateFlow<String> = _exportType.asStateFlow()

    private val _showImportDialog = MutableStateFlow(false)
    val showImportDialog: StateFlow<Boolean> = _showImportDialog.asStateFlow()

    private val _importInputText = MutableStateFlow("")
    val importInputText: StateFlow<String> = _importInputText.asStateFlow()

    private val _importMessage = MutableStateFlow<String?>(null)
    val importMessage: StateFlow<String?> = _importMessage.asStateFlow()

    val customQuotes: StateFlow<List<String>> = repository.customQuotesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Daily Healing Quotes (100 Inspirational Quotes)
    private val defaultQuotesList = listOf(
        "每一个平凡的日子，都值得被温柔记录。",
        "无论今天天气如何，记得带上属于你自己的阳光。",
        "允许一切发生，生活不是要到达哪里，而是享受当下。",
        "慢下来，深呼吸，今天你也做得很好。",
        "记录下的不只是文字，而是温柔闪光的自己。",
        "即使偶有风雨，晴空也一直在云层之上。",
        "与其等待温柔，不如对自己多一份温柔。",
        "星光不问赶路人，岁月不负有心人。",
        "凡是过往，皆为序章；凡是未来，皆有可期。",
        "日子沉闷，但跑起来就有风。",
        "万物皆有裂痕，那是光照进来的地方。",
        "慢慢来，会比较快，脚踏实地的感觉最安心。",
        "心中有热爱，眼里有光芒，生活便无处不风景。",
        "不必追赶别人的脚步，按自己的节奏生活就好。",
        "每一个不曾起舞的日子，都是对生命的辜负。",
        "给时光以生命，而不是给生命以时光。",
        "你若盛开，清风自来；心若阳光，无惧风霜。",
        "生活的解药，隐藏在每天认真的细节里。",
        "愿你拥有停下来的勇气，也有重新出发的动力。",
        "种一棵树最好的时间是十年前，其次是现在。",
        "保持热爱，奔赴山海，忠于自己，热爱生活。",
        "今天的努力，是为了明天有更多的选择。",
        "每一个清晨，都是生活送给你的一次全新开始。",
        "生活有成千上万种可能，勇敢去探索属于你的那种。",
        "不管雨下多久，彩虹总在风雨后重现。",
        "把不快乐留在今天，把期待留给明天。",
        "慢慢沉淀，静静发光，时间会给你最好的答案。",
        "懂得感恩的人，生活总会充满意想不到的温暖。",
        "生活不需要轰轰烈烈，平淡中的小确幸最动人。",
        "你所经历的每一次挫折，都是成长路上的基石。",
        "做一个温暖的人，不抱怨，不放弃，不委屈自己。",
        "风来听风，雨来听雨，心无挂碍，自得安宁。",
        "每天记录一点点，回头看都是丰盈的宝藏。",
        "勇敢表达自己的想法，你的声音值得被倾听。",
        "真正的勇敢，是看清生活的真相后依然热爱生活。",
        "走好当下的每一步，路自然会在脚下延伸。",
        "每一个微笑，都是对生活最美好的回应。",
        "保持好奇心，这个世界远比想象中更加精彩。",
        "相信时间的力量，它会让美好的事物发芽成长。",
        "善待自己的身体与心灵，它们是你最长久的陪伴。",
        "只要心怀希望，任何困难都只是暂时的风景。",
        "用心感受当下的每一刻，这就是生活的意义所在。",
        "每一个认真生活的人，都值得被温柔以待。",
        "梦想无论大小，只要在路上，就充满力量。",
        "给自己多一点宽容，完美并不存在，真实才最可贵。",
        "阳光洒进窗台的瞬间，就是生活给你的拥抱。",
        "保持独立思考，做自己人生剧本的主角。",
        "把目光放远，眼前的阴霾终究会被曙光驱散。",
        "每一篇日记，都是给未来自己的一封温情信件。",
        "学会拒绝不属于你的负担，轻装前行才能走得更远。",
        "珍惜身边那些真诚陪伴你的人，他们是生命里的光。",
        "改变能改变的，接受不能改变的，这就是智慧。",
        "每天给自己一个微笑，生活也会投之以桃李。",
        "不必急于求成，最好的安排往往需要耐心等待。",
        "坚持你所热爱的，时间会证明这一切的价值。",
        "心有山海，静而不争，从容不迫地过好每一天。",
        "无论世界多么喧嚣，内心深处总要留一片净土。",
        "哪怕只是一杯热茶的时间，也是对心灵的抚慰。",
        "记录当下的情绪，是了解自己最好的开始。",
        "走过四季轮转，收获属于你自己的丰盈与成熟。",
        "每一个眼神里的坚定，都是过往经历筑成的盔甲。",
        "不去攀比，不盲从，活出自己独一无二的色彩。",
        "偶尔停下来喘口气，也是为了更好地向前奔跑。",
        "保持终身学习的心态，生活永远不会感到枯燥。",
        "把小事做好，大事自然水到渠成。",
        "内心的平静，才是面对纷繁世界最强的力量。",
        "相信自己的直觉，你远比自己想象的要优秀。",
        "每一个不完美的瞬间，组合成了最真实动人的你。",
        "把温暖传递给身边的人，快乐会在分享中加倍。",
        "不管走得多远，都不要忘记为什么出发。",
        "清晨的清风，夜晚的星空，都是免费而珍贵的礼物。",
        "接受自己的情绪起伏，就像接受四季的自然交替。",
        "勇敢迈出第一步，剩下的交给时间和努力。",
        "生活中的每一道坎，都是通往新高度的阶梯。",
        "保持阅读与思考，心灵的视野会更加开阔。",
        "对待生活要像对待朋友一样，真诚、温和而有耐心。",
        "每一段弯路，都有它独一无二的风景与领悟。",
        "学会在喧嚣中找寻安静，在平淡中品味深意。",
        "你的存在本身，就是这个世界上独一无二的奇迹。",
        "今天的汗水，终将凝结成明天闪耀的勋章。",
        "不必畏惧未知，未知里藏着无限的机遇与惊喜。",
        "用记录定格时光，用文字安抚心灵。",
        "保持内心的柔软，同时拥有外在的坚韧。",
        "每一个黎明，都是黑暗退去后的希望宣言。",
        "善于发现生活中的小确幸，快乐就会源源不断。",
        "做好手头的每一件事，就是对自己最大的负责。",
        "不沉溺于过去，不空想于未来，扎根于现在。",
        "只要方向正确，哪怕慢一点，也在不断靠近目标。",
        "拥抱变化，变化往往是新篇章开启的信号。",
        "照顾好自己的小情绪，给心灵一片自由呼吸的天空。",
        "那些咬牙坚持的时光，最终都会照亮前行的路。",
        "每一份真诚的付出，都会以某种形式温暖回应。",
        "懂得自律的人，才能拥有更高维度的自由。",
        "给生活一点仪式感，普通的日子也能闪闪发光。",
        "相信美好的事情即将发生，心怀希望，所向披靡。",
        "即使身处逆境，也不要失去抬头看星空的勇气。",
        "尊重每一个阶段的自己，你一直在努力成长。",
        "用一颗纯真善良的心，去体验大千世界的丰富。",
        "文字是有力量的，它能穿越时空给心灵以拥抱。",
        "愿你历经千帆，归来仍是内心温暖而有力量的少年。"
    )

    private val _currentQuote = MutableStateFlow(defaultQuotesList.random())
    val currentQuote: StateFlow<String> = _currentQuote.asStateFlow()

    fun refreshQuote() {
        val all = defaultQuotesList + customQuotes.value
        if (all.isNotEmpty()) {
            _currentQuote.value = all.random()
        }
    }

    fun addCustomQuote(quote: String) {
        viewModelScope.launch {
            repository.addCustomQuote(quote)
            refreshQuote()
        }
    }

    fun removeCustomQuote(quote: String) {
        viewModelScope.launch {
            repository.removeCustomQuote(quote)
            refreshQuote()
        }
    }

    // Time Capsule / On This Day Memory
    val onThisDayMemory: StateFlow<DiaryEntity?> = allDiaries.map { list ->
        if (list.isEmpty()) return@map null
        val cal = Calendar.getInstance()
        val todayMonth = cal.get(Calendar.MONTH)
        val todayDay = cal.get(Calendar.DAY_OF_MONTH)

        // Same month & day in past, or random past entry > 3 days old, or random favorite
        val pastSameDay = list.find { diary ->
            val dCal = Calendar.getInstance().apply { timeInMillis = diary.createdAt }
            val diffDays = (System.currentTimeMillis() - diary.createdAt) / (1000 * 60 * 60 * 24)
            diffDays >= 1 && dCal.get(Calendar.MONTH) == todayMonth && dCal.get(Calendar.DAY_OF_MONTH) == todayDay
        }
        pastSameDay
            ?: list.filter { (System.currentTimeMillis() - it.createdAt) > (1000 * 60 * 60 * 24 * 3) }.randomOrNull()
            ?: list.filter { it.isFavorite }.randomOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Filtered Diaries Stream
    val filteredDiaries: StateFlow<List<DiaryEntity>> = combine(
        allDiaries,
        searchQuery,
        selectedNotebookId,
        selectedTag,
        filterFavoriteOnly
    ) { list, query, notebookId, tag, favoriteOnly ->
        list.filter { diary ->
            val matchesQuery = if (query.isBlank()) true else {
                diary.title.contains(query, ignoreCase = true) ||
                        diary.content.contains(query, ignoreCase = true) ||
                        diary.tags.contains(query, ignoreCase = true)
            }
            val matchesNotebook = notebookId == null || diary.notebookId == notebookId
            val matchesTag = tag == null || diary.getTagList().contains(tag)
            val matchesFavorite = !favoriteOnly || diary.isFavorite

            matchesQuery && matchesNotebook && matchesTag && matchesFavorite
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All distinct tags
    val allTags: StateFlow<List<String>> = allDiaries.map { list ->
        list.flatMap { it.getTagList() }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedNotebookId(id: String?) {
        _selectedNotebookId.value = if (_selectedNotebookId.value == id) null else id
    }

    fun setSelectedTag(tag: String?) {
        _selectedTag.value = if (_selectedTag.value == tag) null else tag
    }

    fun toggleFilterFavoriteOnly() {
        _filterFavoriteOnly.value = !_filterFavoriteOnly.value
    }

    fun setSelectedDateMs(dateMs: Long?) {
        _selectedDateMs.value = dateMs
    }

    fun togglePin(id: String) {
        viewModelScope.launch { repository.togglePin(id) }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFavorite(id) }
    }

    fun deleteDiary(id: String) {
        viewModelScope.launch { repository.deleteDiary(id) }
    }

    fun saveDiary(
        id: String?,
        title: String,
        content: String,
        notebookId: String,
        tagsList: List<String>,
        mood: String = "",
        weather: String = "",
        imageUri: String = "",
        isPinned: Boolean = false,
        isFavorite: Boolean = false,
        isQuickMode: Boolean
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            var finalTitle = title.trim()
            if (isQuickMode && finalTitle.isEmpty()) {
                val cleanContent = content.trim()
                finalTitle = if (cleanContent.length <= 20) cleanContent else cleanContent.take(20)
            }

            val tagsStr = tagsList.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(",")

            val entity = DiaryEntity(
                id = id ?: java.util.UUID.randomUUID().toString(),
                notebookId = notebookId,
                title = finalTitle,
                content = content,
                tags = tagsStr,
                mood = mood,
                weather = weather,
                imageUri = imageUri,
                createdAt = if (id != null) {
                    allDiaries.value.find { it.id == id }?.createdAt ?: now
                } else now,
                updatedAt = now,
                isPinned = isPinned,
                isFavorite = isFavorite,
                wordCount = content.trim().count { !it.isWhitespace() },
                isSynced = false
            )
            repository.saveDiary(entity)
        }
    }

    fun addNotebook(name: String, colorHex: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.addNotebook(name, colorHex)
            }
        }
    }

    fun renameNotebook(id: String, newName: String) {
        viewModelScope.launch {
            repository.renameNotebook(id, newName)
        }
    }

    fun deleteNotebook(id: String) {
        viewModelScope.launch {
            repository.deleteNotebook(id)
        }
    }

    fun moveDiaryToNotebook(diaryId: String, newNotebookId: String) {
        viewModelScope.launch {
            repository.moveDiaryToNotebook(diaryId, newNotebookId)
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = null
            val result = repository.syncWithCloud()
            _isSyncing.value = false
            result.onSuccess { msg ->
                _syncMessage.value = msg
            }.onFailure { err ->
                _syncMessage.value = err.message ?: "同步失败"
            }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    // Auth Modal Handlers
    fun openAuthDialog(isRegister: Boolean = false) {
        _authIsRegisterMode.value = isRegister
        _authError.value = null
        _authEmailInput.value = ""
        _authPasswordInput.value = ""
        _showAuthDialog.value = true
    }

    fun closeAuthDialog() {
        _showAuthDialog.value = false
    }

    fun setAuthEmail(email: String) {
        _authEmailInput.value = email
    }

    fun setAuthPassword(password: String) {
        _authPasswordInput.value = password
    }

    fun submitAuth() {
        viewModelScope.launch {
            val email = _authEmailInput.value.trim()
            val password = _authPasswordInput.value
            if (email.isEmpty() || password.isEmpty()) {
                _authError.value = "请输入邮箱和密码"
                return@launch
            }
            _authLoading.value = true
            _authError.value = null

            val result = if (_authIsRegisterMode.value) {
                repository.signUp(email, password)
            } else {
                repository.signIn(email, password)
            }

            _authLoading.value = false
            if (result.success) {
                _showAuthDialog.value = false
                _syncMessage.value = if (_authIsRegisterMode.value) "注册并登录成功" else "登录成功"
                if (autoSync.value) {
                    syncNow()
                }
            } else {
                _authError.value = result.errorMessage ?: "验证失败"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.signOut()
            _syncMessage.value = "已退出登录"
        }
    }

    // Preferences Setters
    fun setQuickMode(enabled: Boolean) {
        viewModelScope.launch { repository.setQuickMode(enabled) }
    }

    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoSync(enabled) }
    }

    fun setFontSize(size: String) {
        viewModelScope.launch { repository.setFontSize(size) }
    }

    fun setThemeColor(color: String) {
        viewModelScope.launch { repository.setThemeColor(color) }
    }

    fun setStartupScreen(screen: String) {
        viewModelScope.launch { repository.setStartupScreen(screen) }
    }

    // Export / Import
    fun openExportDialog(type: String) {
        viewModelScope.launch {
            _exportType.value = type
            _exportText.value = if (type == "JSON") repository.exportToJson() else repository.exportToMarkdown()
            _showExportDialog.value = true
        }
    }

    fun closeExportDialog() {
        _showExportDialog.value = false
    }

    fun openImportDialog() {
        _importInputText.value = ""
        _importMessage.value = null
        _showImportDialog.value = true
    }

    fun closeImportDialog() {
        _showImportDialog.value = false
    }

    fun setImportInputText(text: String) {
        _importInputText.value = text
    }

    fun submitImportJson() {
        viewModelScope.launch {
            val text = _importInputText.value
            if (text.isBlank()) {
                _importMessage.value = "请输入 JSON 数据"
                return@launch
            }
            val res = repository.importFromJson(text)
            res.onSuccess { count ->
                _importMessage.value = "成功导入 $count 条日记！"
            }.onFailure { err ->
                _importMessage.value = "导入失败: ${err.message}"
            }
        }
    }

    // Helper statistics logic
    data class StatsSummary(
        val totalDiaries: Int,
        val totalWords: Int,
        val thisMonthDiaries: Int,
        val streakDays: Int,
        val avgWordCount: Int,
        val maxWordCount: Int,
        val activeDaysCount: Int,
        val peakHourLabel: String,
        val monthlyTrend: List<Pair<String, Int>>, // Last 12 months (e.g. "2026-03", count)
        val dayOfWeekDistribution: List<Pair<String, Int>>, // Mon-Sun
        val timeOfDayDistribution: List<Pair<String, Int>>, // 早晨, 中午, 下午, 晚上, 深夜
        val tagDistribution: List<Pair<String, Int>>,
        val notebookDistribution: List<Pair<String, Int>>
    )

    val statsSummary: StateFlow<StatsSummary> = combine(
        allDiaries,
        allNotebooks
    ) { diaries, notebooks ->
        val validDiaries = diaries.filter { !it.isDeleted }
        val totalCount = validDiaries.size

        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)

        val thisMonthCount = validDiaries.count {
            val dCal = Calendar.getInstance().apply { timeInMillis = it.createdAt }
            dCal.get(Calendar.YEAR) == currentYear && dCal.get(Calendar.MONTH) == currentMonth
        }

        val totalWords = validDiaries.sumOf { it.wordCount }
        val avgWords = if (totalCount > 0) totalWords / totalCount else 0
        val maxWords = validDiaries.maxOfOrNull { it.wordCount } ?: 0

        // Streak calculation
        val uniqueDaysSet = validDiaries.map {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.format(Date(it.createdAt))
        }.toSet().sortedDescending()

        val activeDaysCount = uniqueDaysSet.size

        var streak = 0
        if (uniqueDaysSet.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = sdf.format(Date())
            val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            val yesterdayStr = sdf.format(yesterdayCal.time)

            var checkCal = if (uniqueDaysSet.contains(todayStr)) {
                Calendar.getInstance()
            } else if (uniqueDaysSet.contains(yesterdayStr)) {
                yesterdayCal
            } else null

            if (checkCal != null) {
                while (true) {
                    val dateStr = sdf.format(checkCal.time)
                    if (uniqueDaysSet.contains(dateStr)) {
                        streak++
                        checkCal.add(Calendar.DAY_OF_YEAR, -1)
                    } else {
                        break
                    }
                }
            }
        }

        // 12-month trend
        val monthlyMap = mutableMapOf<String, Int>()
        val monthSdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val trendCal = Calendar.getInstance()
        trendCal.add(Calendar.MONTH, -11)
        for (i in 0..11) {
            val key = monthSdf.format(trendCal.time)
            monthlyMap[key] = 0
            trendCal.add(Calendar.MONTH, 1)
        }
        for (d in validDiaries) {
            val key = monthSdf.format(Date(d.createdAt))
            if (monthlyMap.containsKey(key)) {
                monthlyMap[key] = (monthlyMap[key] ?: 0) + 1
            }
        }
        val monthlyTrend = monthlyMap.toList()

        // Day of week
        val dowNames = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
        val dowCounts = IntArray(7)
        for (d in validDiaries) {
            val dCal = Calendar.getInstance().apply { timeInMillis = d.createdAt }
            var dow = dCal.get(Calendar.DAY_OF_WEEK) - 2 // Monday=0 in Calendar DAY_OF_WEEK (MONDAY=2)
            if (dow < 0) dow += 7
            dowCounts[dow]++
        }
        val dowDist = dowNames.zip(dowCounts.toList())

        // Time of day
        // 05-11: 早晨, 11-13: 中午, 13-18: 下午, 18-23: 晚上, 23-05: 深夜
        var morning = 0; var noon = 0; var afternoon = 0; var evening = 0; var night = 0
        for (d in validDiaries) {
            val dCal = Calendar.getInstance().apply { timeInMillis = d.createdAt }
            val hour = dCal.get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 5..10 -> morning++
                in 11..12 -> noon++
                in 13..17 -> afternoon++
                in 18..22 -> evening++
                else -> night++
            }
        }
        val timeDist = listOf(
            "早晨 (05-11)" to morning,
            "中午 (11-13)" to noon,
            "下午 (13-18)" to afternoon,
            "晚上 (18-23)" to evening,
            "深夜 (23-05)" to night
        )

        val peakHourLabel = timeDist.maxByOrNull { it.second }?.takeIf { it.second > 0 }?.first ?: "暂无"

        // Tags distribution
        val tagCountMap = mutableMapOf<String, Int>()
        for (d in validDiaries) {
            for (t in d.getTagList()) {
                tagCountMap[t] = (tagCountMap[t] ?: 0) + 1
            }
        }
        val topTags = tagCountMap.toList().sortedByDescending { it.second }.take(8)

        // Notebook distribution
        val nbNameMap = notebooks.associate { it.id to it.name }
        val nbCountMap = mutableMapOf<String, Int>()
        for (d in validDiaries) {
            val name = nbNameMap[d.notebookId] ?: "默认日记本"
            nbCountMap[name] = (nbCountMap[name] ?: 0) + 1
        }
        val nbDist = nbCountMap.toList().sortedByDescending { it.second }

        StatsSummary(
            totalDiaries = totalCount,
            totalWords = totalWords,
            thisMonthDiaries = thisMonthCount,
            streakDays = streak,
            avgWordCount = avgWords,
            maxWordCount = maxWords,
            activeDaysCount = activeDaysCount,
            peakHourLabel = peakHourLabel,
            monthlyTrend = monthlyTrend,
            dayOfWeekDistribution = dowDist,
            timeOfDayDistribution = timeDist,
            tagDistribution = topTags,
            notebookDistribution = nbDist
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        StatsSummary(0, 0, 0, 0, 0, 0, 0, "暂无", emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
    )

    // Achievements & Badges state
    val badgesState: StateFlow<List<com.example.data.model.BadgeItem>> = combine(allDiaries, allNotebooks, statsSummary) { diaries, notebooks, stats ->
        val validDiaries = diaries.filter { !it.isDeleted }
        val totalWords = validDiaries.sumOf { maxOf(it.wordCount, it.content.trim().length) }
        val totalCount = validDiaries.size
        val streak = stats.streakDays
        val favCount = validDiaries.count { it.isFavorite }
        val pinnedCount = validDiaries.count { it.isPinned }
        val uniqueTagsCount = validDiaries.flatMap { it.getTagList() }.distinct().size
        val notebooksCount = notebooks.size

        val hasNightEntry = validDiaries.any { d ->
            val h = Calendar.getInstance().apply { timeInMillis = d.createdAt }.get(Calendar.HOUR_OF_DAY)
            h in 22..23 || h in 0..4
        }
        val hasMorningEntry = validDiaries.any { d ->
            val h = Calendar.getInstance().apply { timeInMillis = d.createdAt }.get(Calendar.HOUR_OF_DAY)
            h in 5..8
        }
        val hasWeatherEntry = validDiaries.any { it.weather.isNotBlank() }

        listOf(
            com.example.data.model.BadgeItem(
                id = "first_step",
                title = "初露锋芒",
                desc = "完成第 1 篇日记记录",
                icon = "🌱",
                isUnlocked = totalCount >= 1,
                progressText = "$totalCount / 1 篇",
                category = "打卡",
                currentValue = totalCount,
                targetValue = 1,
                xpReward = 100,
                levelTier = "青铜"
            ),
            com.example.data.model.BadgeItem(
                id = "streak_3",
                title = "三日不绝",
                desc = "连续打卡记录 3 天",
                icon = "🔥",
                isUnlocked = streak >= 3,
                progressText = "$streak / 3 天",
                category = "打卡",
                currentValue = streak,
                targetValue = 3,
                xpReward = 150,
                levelTier = "青铜"
            ),
            com.example.data.model.BadgeItem(
                id = "streak_7",
                title = "七日成章",
                desc = "连续打卡记录 7 天",
                icon = "⚡",
                isUnlocked = streak >= 7,
                progressText = "$streak / 7 天",
                category = "打卡",
                currentValue = streak,
                targetValue = 7,
                xpReward = 300,
                levelTier = "白银"
            ),
            com.example.data.model.BadgeItem(
                id = "streak_21",
                title = "习惯成自然",
                desc = "连续打卡记录 21 天",
                icon = "🌟",
                isUnlocked = streak >= 21,
                progressText = "$streak / 21 天",
                category = "打卡",
                currentValue = streak,
                targetValue = 21,
                xpReward = 600,
                levelTier = "黄金"
            ),
            com.example.data.model.BadgeItem(
                id = "streak_100",
                title = "百日筑基",
                desc = "连续打卡记录 100 天",
                icon = "🏆",
                isUnlocked = streak >= 100,
                progressText = "$streak / 100 天",
                category = "打卡",
                currentValue = streak,
                targetValue = 100,
                xpReward = 1500,
                levelTier = "钻石"
            ),
            com.example.data.model.BadgeItem(
                id = "words_500",
                title = "下笔有神",
                desc = "累计写作达到 500 字",
                icon = "🖊️",
                isUnlocked = totalWords >= 500,
                progressText = "$totalWords / 500 字",
                category = "字数",
                currentValue = totalWords,
                targetValue = 500,
                xpReward = 100,
                levelTier = "青铜"
            ),
            com.example.data.model.BadgeItem(
                id = "words_3000",
                title = "妙笔生花",
                desc = "累计写作达到 3,000 字",
                icon = "✍️",
                isUnlocked = totalWords >= 3000,
                progressText = "$totalWords / 3000 字",
                category = "字数",
                currentValue = totalWords,
                targetValue = 3000,
                xpReward = 250,
                levelTier = "白银"
            ),
            com.example.data.model.BadgeItem(
                id = "words_10000",
                title = "著作等身",
                desc = "累计写作达到 10,000 字",
                icon = "📚",
                isUnlocked = totalWords >= 10000,
                progressText = "$totalWords / 10000 字",
                category = "字数",
                currentValue = totalWords,
                targetValue = 10000,
                xpReward = 600,
                levelTier = "黄金"
            ),
            com.example.data.model.BadgeItem(
                id = "words_50000",
                title = "万卷长诗",
                desc = "累计写作达到 50,000 字",
                icon = "📜",
                isUnlocked = totalWords >= 50000,
                progressText = "$totalWords / 50000 字",
                category = "字数",
                currentValue = totalWords,
                targetValue = 50000,
                xpReward = 1500,
                levelTier = "钻石"
            ),
            com.example.data.model.BadgeItem(
                id = "diaries_10",
                title = "笔耕不辍",
                desc = "累计记录 10 篇日记",
                icon = "📖",
                isUnlocked = totalCount >= 10,
                progressText = "$totalCount / 10 篇",
                category = "字数",
                currentValue = totalCount,
                targetValue = 10,
                xpReward = 200,
                levelTier = "白银"
            ),
            com.example.data.model.BadgeItem(
                id = "night_owl",
                title = "深夜守夜人",
                desc = "在深夜 (22点-05点) 记下一篇心事",
                icon = "🌙",
                isUnlocked = hasNightEntry,
                progressText = if (hasNightEntry) "1 / 1" else "0 / 1",
                category = "习惯",
                currentValue = if (hasNightEntry) 1 else 0,
                targetValue = 1,
                xpReward = 150,
                levelTier = "白银"
            ),
            com.example.data.model.BadgeItem(
                id = "early_bird",
                title = "晨光初照",
                desc = "在清晨 (05点-08点) 记下晨光心情",
                icon = "🌅",
                isUnlocked = hasMorningEntry,
                progressText = if (hasMorningEntry) "1 / 1" else "0 / 1",
                category = "习惯",
                currentValue = if (hasMorningEntry) 1 else 0,
                targetValue = 1,
                xpReward = 150,
                levelTier = "白银"
            ),
            com.example.data.model.BadgeItem(
                id = "weather_recorder",
                title = "气象观察员",
                desc = "记录过包含天气信息的日记",
                icon = "🌤️",
                isUnlocked = hasWeatherEntry,
                progressText = if (hasWeatherEntry) "1 / 1" else "0 / 1",
                category = "习惯",
                currentValue = if (hasWeatherEntry) 1 else 0,
                targetValue = 1,
                xpReward = 100,
                levelTier = "青铜"
            ),
            com.example.data.model.BadgeItem(
                id = "fav_collector",
                title = "珍藏回忆",
                desc = "将 3 篇以上日记加入收藏",
                icon = "💖",
                isUnlocked = favCount >= 3,
                progressText = "$favCount / 3 篇",
                category = "探索",
                currentValue = favCount,
                targetValue = 3,
                xpReward = 150,
                levelTier = "青铜"
            ),
            com.example.data.model.BadgeItem(
                id = "tag_master",
                title = "分类达人",
                desc = "使用过 3 个以上不同的标签",
                icon = "🏷️",
                isUnlocked = uniqueTagsCount >= 3,
                progressText = "$uniqueTagsCount / 3 个",
                category = "探索",
                currentValue = uniqueTagsCount,
                targetValue = 3,
                xpReward = 200,
                levelTier = "白银"
            ),
            com.example.data.model.BadgeItem(
                id = "notebook_explorer",
                title = "多维空间",
                desc = "创建 2 个以上专属日记本",
                icon = "📂",
                isUnlocked = notebooksCount >= 2,
                progressText = "$notebooksCount / 2 本",
                category = "探索",
                currentValue = notebooksCount,
                targetValue = 2,
                xpReward = 150,
                levelTier = "青铜"
            ),
            com.example.data.model.BadgeItem(
                id = "pinned_memory",
                title = "岁月留痕",
                desc = "置顶重要日记置于首页",
                icon = "📌",
                isUnlocked = pinnedCount >= 1,
                progressText = "$pinnedCount / 1 篇",
                category = "探索",
                currentValue = pinnedCount,
                targetValue = 1,
                xpReward = 100,
                levelTier = "青铜"
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userLevelInfo: StateFlow<com.example.data.model.UserLevelInfo> = combine(allDiaries, badgesState) { diaries, badges ->
        val validDiaries = diaries.filter { !it.isDeleted }
        val totalWords = validDiaries.sumOf { maxOf(it.wordCount, it.content.trim().length) }
        val totalCount = validDiaries.size

        val writingXp = (totalWords / 10) + (totalCount * 15)
        val badgeXp = badges.filter { it.isUnlocked }.sumOf { it.xpReward }
        val totalXp = writingXp + badgeXp

        val unlockedCount = badges.count { it.isUnlocked }
        val totalBadgesCount = badges.size

        val thresholds = listOf(
            0 to "Lv.1 记客萌新",
            150 to "Lv.2 执笔初学者",
            350 to "Lv.3 墨润心田",
            650 to "Lv.4 笔耕不辍",
            1000 to "Lv.5 灵感织造家",
            1500 to "Lv.6 岁月记录者",
            2200 to "Lv.7 墨香居士",
            3000 to "Lv.8 文思泉涌",
            4000 to "Lv.9 笔若游龙",
            5500 to "Lv.10 文坛巨匠"
        )

        var currentLvl = 1
        var title = thresholds[0].second
        var base = 0
        var next = 150

        for (i in thresholds.indices) {
            if (totalXp >= thresholds[i].first) {
                currentLvl = i + 1
                title = thresholds[i].second
                base = thresholds[i].first
                next = if (i + 1 < thresholds.size) thresholds[i + 1].first else thresholds[i].first + 2500
            } else {
                break
            }
        }

        com.example.data.model.UserLevelInfo(
            level = currentLvl,
            title = title,
            currentXp = totalXp,
            nextLevelXp = next,
            currentLevelBaseXp = base,
            totalUnlockedBadges = unlockedCount,
            totalBadgesCount = totalBadgesCount
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        com.example.data.model.UserLevelInfo(1, "Lv.1 记客萌新", 0, 150, 0, 0, 17)
    )
}

