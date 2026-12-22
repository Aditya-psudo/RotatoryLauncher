package com.rotarylauncher.feature.notepad.widgets

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import com.rotarylauncher.core.model.WidgetGridMath
import com.rotarylauncher.core.model.WidgetIdDeleter
import com.rotarylauncher.core.model.WidgetSizeConstraints
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

const val LAUNCHER_APP_WIDGET_HOST_ID = 1024
const val REQUEST_CODE_CONFIGURE_WIDGET = 41024

data class WidgetProviderEntry(
    val providerInfo: AppWidgetProviderInfo,
    val profile: UserHandle,
    val userSerial: Long,
    val appPackage: String,
    val appLabel: String,
    val appIcon: Drawable?,
    val widgetLabel: String,
    val previewDrawable: Drawable?,
    val constraints: WidgetSizeConstraints
)

data class WidgetAppGroup(
    val appPackage: String,
    val appLabel: String,
    val appIcon: Drawable?,
    val userSerial: Long,
    val widgets: List<WidgetProviderEntry>
)

sealed interface BindWidgetResult {
    data object Bound : BindWidgetResult
    data class NeedsConsent(val intent: Intent) : BindWidgetResult
}

interface WidgetHostController : WidgetIdDeleter {
    val providerChanges: SharedFlow<Unit>

    fun startListening()
    fun stopListening()
    fun allocateAppWidgetId(): Int
    override fun deleteAppWidgetId(appWidgetId: Int)
    fun bindAppWidgetIdIfAllowed(
        appWidgetId: Int,
        profile: UserHandle,
        provider: ComponentName
    ): BindWidgetResult

    fun findProviderInfo(
        providerPackage: String,
        providerClass: String,
        userSerial: Long
    ): AppWidgetProviderInfo?

    fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo?

    fun getSizeConstraints(info: AppWidgetProviderInfo): WidgetSizeConstraints

    fun createHostView(
        context: Context,
        appWidgetId: Int,
        info: AppWidgetProviderInfo
    ): AppWidgetHostView

    fun updateWidgetSize(
        view: AppWidgetHostView,
        widthDp: Int,
        heightDp: Int
    )

    suspend fun loadInstalledWidgetGroups(): List<WidgetAppGroup>

    fun getUserHandleForSerial(serial: Long): UserHandle

    fun getUserSerial(handle: UserHandle): Long

    suspend fun launchConfigureActivity(
        activity: Activity,
        appWidgetId: Int
    ): Boolean
}

@Singleton
class WidgetActivityResultBridge @Inject constructor() {
    private val lock = Any()
    private var pendingDeferred: CompletableDeferred<Int>? = null

    fun prepareAwait(): CompletableDeferred<Int> {
        synchronized(lock) {
            pendingDeferred?.cancel()
            return CompletableDeferred<Int>().also { pendingDeferred = it }
        }
    }

    fun onActivityResult(requestCode: Int, resultCode: Int) {
        if (requestCode != REQUEST_CODE_CONFIGURE_WIDGET) return
        synchronized(lock) {
            pendingDeferred?.complete(resultCode)
            pendingDeferred = null
        }
    }

    fun cancelPending() {
        synchronized(lock) {
            pendingDeferred?.cancel()
            pendingDeferred = null
        }
    }
}

private class RotaryAppWidgetHost(
    context: Context,
    hostId: Int,
    private val onProvidersUpdated: () -> Unit
) : AppWidgetHost(context, hostId) {
    override fun onProvidersChanged() {
        super.onProvidersChanged()
        onProvidersUpdated()
    }

    override fun onProviderChanged(appWidgetId: Int, appWidget: AppWidgetProviderInfo?) {
        super.onProviderChanged(appWidgetId, appWidget)
        onProvidersUpdated()
    }
}

@Singleton
class AndroidWidgetHostController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val resultBridge: WidgetActivityResultBridge
) : WidgetHostController {

    private val _providerChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    override val providerChanges: SharedFlow<Unit> = _providerChanges.asSharedFlow()

    private val host: AppWidgetHost by lazy {
        RotaryAppWidgetHost(context, LAUNCHER_APP_WIDGET_HOST_ID) {
            _providerChanges.tryEmit(Unit)
        }
    }

    private val appWidgetManager: AppWidgetManager by lazy {
        AppWidgetManager.getInstance(context)
    }

    private val userManager: UserManager by lazy {
        context.getSystemService(UserManager::class.java)
    }

    override fun startListening() {
        runCatching { host.startListening() }
    }

    override fun stopListening() {
        runCatching { host.stopListening() }
    }

    override fun allocateAppWidgetId(): Int = host.allocateAppWidgetId()

    override fun deleteAppWidgetId(appWidgetId: Int) {
        if (appWidgetId >= 0) {
            runCatching { host.deleteAppWidgetId(appWidgetId) }
        }
    }

    override fun bindAppWidgetIdIfAllowed(
        appWidgetId: Int,
        profile: UserHandle,
        provider: ComponentName
    ): BindWidgetResult {
        val allowed = runCatching {
            appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, profile, provider, null)
        }.getOrDefault(false)
        if (allowed) return BindWidgetResult.Bound

        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, profile)
        }
        return BindWidgetResult.NeedsConsent(intent)
    }

    override fun getUserHandleForSerial(serial: Long): UserHandle {
        return runCatching {
            if (serial == 0L) Process.myUserHandle()
            else userManager.getUserForSerialNumber(serial) ?: Process.myUserHandle()
        }.getOrDefault(Process.myUserHandle())
    }

    override fun getUserSerial(handle: UserHandle): Long {
        val myHandle = Process.myUserHandle()
        if (handle == myHandle) return 0L
        return runCatching {
            userManager.getSerialNumberForUser(handle)
        }.getOrDefault(0L).coerceAtLeast(0L)
    }

    override fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        if (appWidgetId < 0) return null
        return runCatching { appWidgetManager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    override fun findProviderInfo(
        providerPackage: String,
        providerClass: String,
        userSerial: Long
    ): AppWidgetProviderInfo? {
        val profile = getUserHandleForSerial(userSerial)
        val providers = runCatching {
            appWidgetManager.getInstalledProvidersForProfile(profile)
        }.getOrDefault(emptyList())
        return providers.firstOrNull { info ->
            info.provider.packageName == providerPackage &&
                info.provider.className == providerClass
        }
    }

    override fun getSizeConstraints(info: AppWidgetProviderInfo): WidgetSizeConstraints {
        val maxResizeW = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.maxResizeWidth else 0
        val maxResizeH = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.maxResizeHeight else 0
        val targetW = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellWidth else 0
        val targetH = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellHeight else 0
        return WidgetGridMath.computeSizeConstraints(
            minWidthDp = info.minWidth,
            minHeightDp = info.minHeight,
            minResizeWidthDp = info.minResizeWidth,
            minResizeHeightDp = info.minResizeHeight,
            maxResizeWidthDp = maxResizeW,
            maxResizeHeightDp = maxResizeH,
            resizeMode = info.resizeMode,
            targetCellWidth = targetW,
            targetCellHeight = targetH
        )
    }

    override fun createHostView(
        context: Context,
        appWidgetId: Int,
        info: AppWidgetProviderInfo
    ): AppWidgetHostView = host.createView(context, appWidgetId, info)

    override fun updateWidgetSize(
        view: AppWidgetHostView,
        widthDp: Int,
        heightDp: Int
    ) {
        val w = widthDp.coerceAtLeast(1)
        val h = heightDp.coerceAtLeast(1)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(
                    Bundle(),
                    listOf(android.util.SizeF(w.toFloat(), h.toFloat()))
                )
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(null, w, h, w, h)
            }
        }
    }

    override suspend fun loadInstalledWidgetGroups(): List<WidgetAppGroup> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val profiles = runCatching { userManager.userProfiles }
                .getOrDefault(listOf(Process.myUserHandle()))
                .ifEmpty { listOf(Process.myUserHandle()) }

            val entries = mutableListOf<WidgetProviderEntry>()
            for (profile in profiles) {
                val serial = getUserSerial(profile)
                val providers = runCatching {
                    appWidgetManager.getInstalledProvidersForProfile(profile)
                }.getOrDefault(emptyList())

                for (info in providers) {
                    val pkg = info.provider.packageName
                    val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull()
                    val appLabel = appInfo?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() }
                        ?: pkg
                    val appIcon = appInfo?.let { runCatching { pm.getApplicationIcon(it) }.getOrNull() }
                    val widgetLabel = runCatching { info.loadLabel(pm) }.getOrNull()
                        ?.takeIf { it.isNotBlank() }
                        ?: info.provider.shortClassName
                    val preview = runCatching { info.loadPreviewImage(context, 0) }.getOrNull()
                        ?: runCatching { info.loadIcon(context, 0) }.getOrNull()
                    entries += WidgetProviderEntry(
                        providerInfo = info,
                        profile = profile,
                        userSerial = serial,
                        appPackage = pkg,
                        appLabel = appLabel,
                        appIcon = appIcon,
                        widgetLabel = widgetLabel,
                        previewDrawable = preview,
                        constraints = getSizeConstraints(info)
                    )
                }
            }

            entries
                .groupBy { it.appPackage to it.userSerial }
                .values
                .map { groupEntries ->
                    val first = groupEntries.first()
                    WidgetAppGroup(
                        appPackage = first.appPackage,
                        appLabel = first.appLabel,
                        appIcon = first.appIcon,
                        userSerial = first.userSerial,
                        widgets = groupEntries.sortedBy { it.widgetLabel.lowercase() }
                    )
                }
                .sortedBy { it.appLabel.lowercase() }
        }

    override suspend fun launchConfigureActivity(
        activity: Activity,
        appWidgetId: Int
    ): Boolean {
        val deferred = resultBridge.prepareAwait()
        val launched = runCatching {
            host.startAppWidgetConfigureActivityForResult(
                activity,
                appWidgetId,
                0,
                REQUEST_CODE_CONFIGURE_WIDGET,
                null
            )
            true
        }.getOrElse {
            resultBridge.cancelPending()
            false
        }
        if (!launched) return false
        return runCatching {
            deferred.await() == Activity.RESULT_OK
        }.getOrDefault(false)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WidgetHostModule {
    @Binds
    abstract fun bindWidgetHostController(impl: AndroidWidgetHostController): WidgetHostController

    @Binds
    abstract fun bindWidgetIdDeleter(impl: AndroidWidgetHostController): WidgetIdDeleter
}
