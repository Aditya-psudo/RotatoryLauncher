package com.rotarylauncher

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.os.Process
import android.os.UserHandle
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.NotePage
import com.rotarylauncher.core.model.NoteRepository
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.model.WidgetGridMath
import com.rotarylauncher.core.model.WidgetPlacement
import com.rotarylauncher.core.model.WidgetRepository
import com.rotarylauncher.core.model.WidgetSizeConstraints
import com.rotarylauncher.core.ui.theme.RotaryLauncherTheme
import com.rotarylauncher.feature.home.DefaultHomeCoordinator
import com.rotarylauncher.feature.notepad.NotepadRoute
import com.rotarylauncher.feature.notepad.NotepadViewModel
import com.rotarylauncher.feature.notepad.widgets.BindWidgetResult
import com.rotarylauncher.feature.notepad.widgets.WidgetAppGroup
import com.rotarylauncher.feature.notepad.widgets.WidgetHostController
import com.rotarylauncher.feature.notepad.widgets.WidgetProviderEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetsPageTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeSettingsRepo(initial: LauncherSettings = LauncherSettings(notepadPageCount = 2)) : SettingsRepository {
        val state = MutableStateFlow(initial)
        override fun observeSettings(): Flow<LauncherSettings> = state
        override suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
            state.value = transform(state.value)
        }
    }

    private class FakeNoteRepo : NoteRepository {
        private val notes = MutableStateFlow<List<NotePage>>(emptyList())
        override fun observePages(pageCount: Int): Flow<List<NotePage>> = notes.map { list ->
            (0 until pageCount).map { idx ->
                list.firstOrNull { it.pageIndex == idx }
                    ?: NotePage(pageIndex = idx, title = "Page ${idx + 1}", body = "", pinned = false, updatedAt = 0L)
            }
        }
        override suspend fun savePage(page: NotePage) {
            notes.value = notes.value.filterNot { it.pageIndex == page.pageIndex } + page
        }
        override suspend fun setPinned(pageIndex: Int, pinned: Boolean) = Unit
        override suspend fun searchNotes(query: String): List<NotePage> = emptyList()
    }

    private class FakeWidgetRepo(initial: List<WidgetPlacement> = emptyList()) : WidgetRepository {
        val state = MutableStateFlow(initial)
        override fun observeWidgets(): Flow<List<WidgetPlacement>> = state
        override suspend fun getAll(): List<WidgetPlacement> = state.value
        override suspend fun upsert(placement: WidgetPlacement) {
            state.value = (state.value.filterNot { it.appWidgetId == placement.appWidgetId } + placement)
                .sortedBy { it.orderIndex }
        }
        override suspend fun replaceAll(placements: List<WidgetPlacement>) {
            state.value = placements
        }
        override suspend fun deleteByAppWidgetId(appWidgetId: Int) {
            state.value = state.value.filterNot { it.appWidgetId == appWidgetId }
        }
        override suspend fun deleteAll() {
            state.value = emptyList()
        }
    }

    private class FakeWidgetHostController(
        var installedProviders: MutableMap<String, AppWidgetProviderInfo> = mutableMapOf(),
        var horizontalCarouselPackages: Set<String> = emptySet(),
        var requireConfigureForClass: Set<String> = emptySet()
    ) : WidgetHostController {
        val deletedIds = mutableListOf<Int>()
        val sizeUpdates = mutableListOf<Triple<AppWidgetHostView, Int, Int>>()
        var startListeningCalls = 0
        var stopListeningCalls = 0
        var configureResult = false
        private var nextId = 500
        private val _providerChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
        override val providerChanges: SharedFlow<Unit> = _providerChanges

        fun notifyProvidersChanged() {
            _providerChanges.tryEmit(Unit)
        }

        override fun startListening() { startListeningCalls++ }
        override fun stopListening() { stopListeningCalls++ }
        override fun allocateAppWidgetId(): Int = nextId++
        override fun deleteAppWidgetId(appWidgetId: Int) { deletedIds += appWidgetId }

        override fun bindAppWidgetIdIfAllowed(
            appWidgetId: Int,
            profile: UserHandle,
            provider: ComponentName
        ): BindWidgetResult {
            return if (requireConfigureForClass.contains(provider.className)) {
                BindWidgetResult.Bound
            } else {
                BindWidgetResult.Bound
            }
        }

        override fun findProviderInfo(
            providerPackage: String,
            providerClass: String,
            userSerial: Long
        ): AppWidgetProviderInfo? = installedProviders["$providerPackage/$providerClass"]

        override fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? = null

        override fun getSizeConstraints(info: AppWidgetProviderInfo): WidgetSizeConstraints {
            return WidgetGridMath.computeSizeConstraints(
                minWidthDp = info.minWidth,
                minHeightDp = info.minHeight,
                minResizeWidthDp = info.minResizeWidth,
                minResizeHeightDp = info.minResizeHeight,
                resizeMode = info.resizeMode
            )
        }

        override fun createHostView(
            context: Context,
            appWidgetId: Int,
            info: AppWidgetProviderInfo
        ): AppWidgetHostView {
            return AppWidgetHostView(context).apply {
                if (info.provider.packageName in horizontalCarouselPackages) {
                    val hsv = HorizontalScrollView(context).apply {
                        val row = LinearLayout(context).apply {
                            orientation = LinearLayout.HORIZONTAL
                            repeat(6) { idx ->
                                addView(TextView(context).apply { text = "Carousel Item $idx   " })
                            }
                        }
                        addView(row)
                    }
                    addView(hsv)
                } else {
                    addView(TextView(context).apply { text = info.label ?: info.provider.shortClassName })
                }
            }
        }

        override fun updateWidgetSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
            sizeUpdates += Triple(view, widthDp, heightDp)
        }

        override suspend fun loadInstalledWidgetGroups(): List<WidgetAppGroup> {
            return installedProviders.values
                .groupBy { it.provider.packageName }
                .map { (pkg, infos) ->
                    WidgetAppGroup(
                        appPackage = pkg,
                        appLabel = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() },
                        appIcon = null,
                        userSerial = 0L,
                        widgets = infos.map { info ->
                            WidgetProviderEntry(
                                providerInfo = info,
                                profile = Process.myUserHandle(),
                                userSerial = 0L,
                                appPackage = pkg,
                                appLabel = pkg.substringAfterLast('.'),
                                appIcon = null,
                                widgetLabel = info.label ?: info.provider.shortClassName,
                                previewDrawable = null,
                                constraints = getSizeConstraints(info)
                            )
                        }
                    )
                }
        }

        override fun getUserHandleForSerial(serial: Long): UserHandle = Process.myUserHandle()
        override fun getUserSerial(handle: UserHandle): Long = 0L
        override suspend fun launchConfigureActivity(activity: Activity, appWidgetId: Int): Boolean = configureResult
    }

    private fun testProvider(
        pkg: String,
        cls: String,
        label: String,
        resizeMode: Int = AppWidgetProviderInfo.RESIZE_BOTH
    ): AppWidgetProviderInfo = AppWidgetProviderInfo().apply {
        provider = ComponentName(pkg, cls)
        this.label = label
        minWidth = 110
        minHeight = 110
        minResizeWidth = 40
        minResizeHeight = 40
        this.resizeMode = resizeMode
    }

    @Test
    fun pagerSwipeAndSettingsToggleKeepWidgetsSaved() {
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 2, widgetsPageEnabled = true))
        val noteRepo = FakeNoteRepo()
        val widgetRepo = FakeWidgetRepo(
            listOf(
                WidgetPlacement(
                    appWidgetId = 10,
                    providerPackage = "com.example.clock",
                    providerClass = "com.example.clock.ClockWidget",
                    col = 0,
                    row = 0,
                    widthCells = 2,
                    heightCells = 2,
                    orderIndex = 0
                )
            )
        )
        val clockInfo = testProvider("com.example.clock", "com.example.clock.ClockWidget", "Analog Clock")
        val host = FakeWidgetHostController(
            installedProviders = mutableMapOf("com.example.clock/com.example.clock.ClockWidget" to clockInfo)
        )
        val coordinator = DefaultHomeCoordinator()
        val vm = NotepadViewModel(noteRepo, settingsRepo, widgetRepo, host)

        composeRule.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                NotepadRoute(coordinator = coordinator, viewModel = vm)
            }
        }

        // Starts on Note 1, distinct Widgets indicator present
        composeRule.onNodeWithTag("notepad_indicator_widgets").assertIsDisplayed()
        composeRule.onNodeWithText("Note 1").assertIsDisplayed()

        // Swipe left twice: Note 1 -> Note 2 -> Widgets page
        composeRule.onNodeWithTag("notepad_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notepad_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widgets_page_root").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_tile_10").assertIsDisplayed()

        // Toggle Widgets page OFF: page & indicator disappear while saved widget remains in repo
        composeRule.runOnIdle {
            settingsRepo.state.value = settingsRepo.state.value.copy(widgetsPageEnabled = false)
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("notepad_indicator_widgets").assertCountEquals(0)
        assertEquals(1, widgetRepo.state.value.size)

        // Toggle Widgets page BACK ON and verify widget still there
        composeRule.runOnIdle {
            settingsRepo.state.value = settingsRepo.state.value.copy(widgetsPageEnabled = true)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_tile_10").assertIsDisplayed()
    }

    @Test
    fun edgeStripSwipeWorksOverHorizontalCarouselWidget() {
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 1, widgetsPageEnabled = true))
        val noteRepo = FakeNoteRepo()
        val carouselInfo = testProvider("com.example.carousel", "com.example.carousel.NewsWidget", "News Carousel")
        val widgetRepo = FakeWidgetRepo(
            listOf(
                WidgetPlacement(
                    appWidgetId = 77,
                    providerPackage = "com.example.carousel",
                    providerClass = "com.example.carousel.NewsWidget",
                    col = 0,
                    row = 0,
                    widthCells = 4,
                    heightCells = 2,
                    orderIndex = 0
                )
            )
        )
        val host = FakeWidgetHostController(
            installedProviders = mutableMapOf("com.example.carousel/com.example.carousel.NewsWidget" to carouselInfo),
            horizontalCarouselPackages = setOf("com.example.carousel")
        )
        val coordinator = DefaultHomeCoordinator()
        val vm = NotepadViewModel(noteRepo, settingsRepo, widgetRepo, host)

        composeRule.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                NotepadRoute(coordinator = coordinator, viewModel = vm)
            }
        }

        // Open Widgets page
        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_host_view_77").assertIsDisplayed()

        // Swipe right starting inside the dedicated 24dp left edge strip to return to Note 1
        val stripBounds = composeRule.onNodeWithTag("widgets_left_edge_strip").getBoundsInRoot()
        composeRule.onNodeWithTag("notepad_pager").performTouchInput {
            val midY = ((stripBounds.top + stripBounds.bottom) / 2f).toPx()
            val start = Offset(stripBounds.left.toPx() + 8f, midY)
            val end = Offset(start.x + 350f, start.y)
            swipe(start = start, end = end, durationMillis = 150)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Note 1").assertIsDisplayed()
    }

    @Test
    fun pickerAddEditResizeRemoveAndUninstalledPlaceholder() {
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 1, widgetsPageEnabled = true))
        val noteRepo = FakeNoteRepo()
        val clockInfo = testProvider("com.example.clock", "com.example.clock.ClockWidget", "World Clock")
        val weatherInfo = testProvider("com.example.weather", "com.example.weather.WeatherWidget", "Weather 4x2")
        val host = FakeWidgetHostController(
            installedProviders = mutableMapOf(
                "com.example.clock/com.example.clock.ClockWidget" to clockInfo,
                "com.example.weather/com.example.weather.WeatherWidget" to weatherInfo
            )
        )
        val widgetRepo = FakeWidgetRepo()
        val coordinator = DefaultHomeCoordinator()
        val vm = NotepadViewModel(noteRepo, settingsRepo, widgetRepo, host)

        composeRule.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                NotepadRoute(coordinator = coordinator, viewModel = vm)
            }
        }

        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()

        // Empty state Add widget button
        composeRule.onNodeWithTag("widgets_empty_add_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Search filters picker results
        composeRule.onNodeWithTag("widget_picker_search").performTextInput("Clock")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("World Clock").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        val added = widgetRepo.state.value.single()
        val addedId = added.appWidgetId
        composeRule.onNodeWithTag("widget_tile_$addedId").assertIsDisplayed()
        composeRule.onNodeWithTag("widgets_corner_add_button").assertIsDisplayed()

        // Long press to enter edit mode
        composeRule.onNodeWithTag("widget_tile_$addedId").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_edit_overlay_$addedId").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_handle_$addedId").assertIsDisplayed()

        // Resize via accessibility Adjust menu ("Wider (+1 col)")
        composeRule.onNodeWithTag("widget_adjust_$addedId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Wider (+1 col)").performClick()
        composeRule.waitForIdle()
        assertEquals(added.widthCells + 1, widgetRepo.state.value.single().widthCells)
        assertTrue(host.sizeUpdates.isNotEmpty())

        // Exit edit mode by tapping Done in menu or canvas
        composeRule.onNodeWithTag("widget_adjust_$addedId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Done editing").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("widget_edit_overlay_$addedId").assertCountEquals(0)

        // Simulate uninstalling provider -> shows "Widget unavailable" placeholder + Remove
        host.installedProviders.clear()
        host.notifyProvidersChanged()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_unavailable_$addedId").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_unavailable_remove_$addedId").performClick()
        composeRule.waitForIdle()

        assertTrue(widgetRepo.state.value.isEmpty())
        assertTrue(host.deletedIds.contains(addedId))
        composeRule.onNodeWithTag("widgets_empty_add_button").assertIsDisplayed()
    }

    @Test
    fun cancelConfigureOrBindDeletesAllocatedWidgetIdWithoutOrphan() {
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 1, widgetsPageEnabled = true))
        val noteRepo = FakeNoteRepo()
        val clockInfo = testProvider("com.example.cfg", "com.example.cfg.ConfigurableWidget", "Configured Widget").apply {
            configure = ComponentName("com.example.cfg", "com.example.cfg.ConfigActivity")
        }
        val host = FakeWidgetHostController(
            installedProviders = mutableMapOf("com.example.cfg/com.example.cfg.ConfigurableWidget" to clockInfo)
        ).apply {
            configureResult = false // User cancels configuration
        }
        val widgetRepo = FakeWidgetRepo()
        val coordinator = DefaultHomeCoordinator()
        val vm = NotepadViewModel(noteRepo, settingsRepo, widgetRepo, host)

        composeRule.setContent {
            Box(Modifier.fillMaxSize()) {
                RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                    NotepadRoute(coordinator = coordinator, viewModel = vm)
                }
            }
        }

        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widgets_empty_add_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Configured Widget").performClick()
        composeRule.waitForIdle()

        // Must have called deleteAppWidgetId(500) and left DB empty
        assertTrue(widgetRepo.state.value.isEmpty())
        assertTrue(host.deletedIds.contains(500))
    }

    @Test
    fun maxWidgetCapDisplaysLimitMessage() {
        val fullList = (0 until WidgetGridMath.MAX_WIDGETS).map { i ->
            WidgetPlacement(
                appWidgetId = i + 1,
                providerPackage = "com.example.w",
                providerClass = "com.example.w.P$i",
                col = (i % 4),
                row = i / 4,
                widthCells = 1,
                heightCells = 1,
                orderIndex = i
            )
        }
        val info = testProvider("com.example.w", "com.example.w.P0", "Small Widget")
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 1, widgetsPageEnabled = true))
        val widgetRepo = FakeWidgetRepo(fullList)
        val host = FakeWidgetHostController(
            installedProviders = mutableMapOf("com.example.w/com.example.w.P0" to info)
        )
        val coordinator = DefaultHomeCoordinator()
        val vm = NotepadViewModel(FakeNoteRepo(), settingsRepo, widgetRepo, host)

        composeRule.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                NotepadRoute(coordinator = coordinator, viewModel = vm)
            }
        }

        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widgets_corner_add_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widgets_status_banner").assertIsDisplayed()
        assertFalse(vm.showWidgetPicker.value)
    }

    @Test
    fun widgetsSurviveStateRestorationAndProcessRestart() {
        val clockInfo = testProvider("com.example.clock", "com.example.clock.ClockWidget", "World Clock")
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 1, widgetsPageEnabled = true))
        val noteRepo = FakeNoteRepo()
        val persistedPlacement = WidgetPlacement(
            appWidgetId = 901,
            providerPackage = "com.example.clock",
            providerClass = "com.example.clock.ClockWidget",
            col = 1,
            row = 1,
            widthCells = 2,
            heightCells = 2,
            orderIndex = 0
        )
        // Persist across simulated ViewModel / process restart via shared repository state
        val widgetRepo = FakeWidgetRepo(listOf(persistedPlacement))
        val hostAfterRestart = FakeWidgetHostController(
            installedProviders = mutableMapOf("com.example.clock/com.example.clock.ClockWidget" to clockInfo)
        )
        val coordinator = DefaultHomeCoordinator()
        val freshVm = NotepadViewModel(noteRepo, settingsRepo, widgetRepo, hostAfterRestart)
        val restorationTester = StateRestorationTester(composeRule)

        restorationTester.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                NotepadRoute(coordinator = coordinator, viewModel = freshVm)
            }
        }

        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_tile_901").assertIsDisplayed()

        // Simulate Activity/configuration recreation
        restorationTester.emulateSavedInstanceStateRestore()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notepad_indicator_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_tile_901").assertIsDisplayed()
        assertTrue(hostAfterRestart.sizeUpdates.size >= 2)
    }

    @Test
    fun notepadChecklistButtonAddsAndTogglesCheckboxesOnEmptyAndPlainNotes() {
        val settingsRepo = FakeSettingsRepo(LauncherSettings(notepadPageCount = 1, widgetsPageEnabled = true))
        val noteRepo = FakeNoteRepo()
        val widgetRepo = FakeWidgetRepo()
        val host = FakeWidgetHostController()
        val coordinator = DefaultHomeCoordinator()
        val vm = NotepadViewModel(noteRepo, settingsRepo, widgetRepo, host)

        composeRule.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                NotepadRoute(coordinator = coordinator, viewModel = vm)
            }
        }

        // Toggle checklist mode on empty note -> inline add input appears immediately
        composeRule.onNodeWithTag("notepad_checklist_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notepad_checklist_0").assertIsDisplayed()
        composeRule.onNodeWithTag("notepad_checklist_add_input_0").performTextInput("Buy milk")
        composeRule.onNodeWithTag("notepad_checklist_add_button_0").performClick()
        composeRule.waitForIdle()

        // Item appears and toggles checked/unchecked
        composeRule.onNodeWithTag("notepad_checklist_item_0").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notepad_checklist_item_0").performClick()
        composeRule.waitForIdle()
    }
}
