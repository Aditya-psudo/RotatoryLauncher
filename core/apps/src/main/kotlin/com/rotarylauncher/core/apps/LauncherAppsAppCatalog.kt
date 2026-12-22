package com.rotarylauncher.core.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import com.rotarylauncher.core.model.AppCatalog
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppPreferencesRepository
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.AppSortOrder
import com.rotarylauncher.core.model.HiddenAppEntry
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.RenamedAppEntry
import com.rotarylauncher.core.model.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LauncherAppsAppCatalog @Inject constructor(
    @ApplicationContext private val context: Context,
    private val iconPipeline: AppIconPipeline,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val settingsRepository: SettingsRepository
) : AppCatalog {

    private val launcherApps: LauncherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager: UserManager = context.getSystemService(UserManager::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val bucketer = AlphabeticBucketer()

    private val _rawApps = MutableStateFlow<List<AppEntry>>(emptyList())

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    override val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val _allApps = MutableStateFlow<List<AppEntry>>(emptyList())
    override val allApps: StateFlow<List<AppEntry>> = _allApps.asStateFlow()

    private val _buckets = MutableStateFlow<Map<String, List<AppEntry>>>(emptyMap())
    override val buckets: StateFlow<Map<String, List<AppEntry>>> = _buckets.asStateFlow()

    private val _bucketOrder = MutableStateFlow(bucketer.bucketLabels())
    override val bucketOrder: StateFlow<List<String>> = _bucketOrder.asStateFlow()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            iconPipeline.invalidatePackage(packageName)
            scope.launch { refresh() }
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            iconPipeline.invalidatePackage(packageName)
            scope.launch { refresh() }
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            iconPipeline.invalidatePackage(packageName)
            scope.launch { refresh() }
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) {
            packageNames.forEach(iconPipeline::invalidatePackage)
            scope.launch { refresh() }
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) {
            packageNames.forEach(iconPipeline::invalidatePackage)
            scope.launch { refresh() }
        }

        override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) {
            packageNames.forEach(iconPipeline::invalidatePackage)
            scope.launch { refresh() }
        }

        override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) {
            packageNames.forEach(iconPipeline::invalidatePackage)
            scope.launch { refresh() }
        }
    }

    init {
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        scope.launch {
            combine(
                _rawApps,
                appPreferencesRepository.observeHiddenApps(),
                appPreferencesRepository.observeRenamedApps(),
                settingsRepository.observeSettings()
            ) { raw, hidden, renamed, settings ->
                applyPreferences(raw, hidden, renamed, settings.appSortOrder)
            }.collect { (allSorted, visibleSorted) ->
                _allApps.value = allSorted
                _apps.value = visibleSorted
                _buckets.value = visibleSorted.groupBy { it.indexBucket }
            }
        }
        scope.launch { refresh() }
    }

    override suspend fun refresh() {
        val loaded = withContext(Dispatchers.IO) {
            val currentUser = Process.myUserHandle()
            val profiles = userManager.userProfiles
            val entries = mutableListOf<AppEntry>()

            for (profile in profiles) {
                val serial = userManager.getSerialNumberForUser(profile)
                val isWork = profile != currentUser && isManagedProfileCompat(profile)
                val activityList: List<LauncherActivityInfo> = try {
                    launcherApps.getActivityList(null, profile)
                } catch (_: SecurityException) {
                    emptyList()
                }
                for (info in activityList) {
                    val label = info.label?.toString()?.ifBlank { info.componentName.packageName }
                        ?: info.componentName.packageName
                    entries.add(
                        AppEntry(
                            packageName = info.componentName.packageName,
                            activityName = info.componentName.className,
                            label = label,
                            userSerial = serial,
                            isWorkProfile = isWork,
                            isSuspended = (info.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SUSPENDED) != 0,
                            indexBucket = bucketer.bucketFor(label),
                            originalLabel = label
                        )
                    )
                }
            }
            entries
        }
        _rawApps.value = loaded
    }

    private fun applyPreferences(
        raw: List<AppEntry>,
        hidden: List<HiddenAppEntry>,
        renamed: List<RenamedAppEntry>,
        sortOrder: AppSortOrder
    ): Pair<List<AppEntry>, List<AppEntry>> {
        val hiddenSet = hidden.mapTo(HashSet()) { Triple(it.packageName, it.activityName, it.userSerial) }
        val renameMap = renamed.associate { Triple(it.packageName, it.activityName, it.userSerial) to it.customLabel }
        val collator = Collator.getInstance().apply {
            strength = Collator.PRIMARY
        }

        val withRenames = raw.map { entry ->
            val key = Triple(entry.packageName, entry.activityName, entry.userSerial)
            val customLabel = renameMap[key]
            if (customLabel != null) {
                entry.copy(
                    label = customLabel,
                    indexBucket = bucketer.bucketFor(customLabel),
                    originalLabel = entry.originalLabel
                )
            } else {
                entry
            }
        }

        val comparator = Comparator<AppEntry> { a, b ->
            val cmp = collator.compare(a.label, b.label)
            val ordered = if (cmp != 0) cmp else a.packageName.compareTo(b.packageName)
            if (sortOrder == AppSortOrder.ReverseAlphabetical) -ordered else ordered
        }

        val allSorted = withRenames.sortedWith(comparator)
        val visibleSorted = allSorted.filterNot {
            Triple(it.packageName, it.activityName, it.userSerial) in hiddenSet
        }
        return allSorted to visibleSorted
    }

    private fun isManagedProfileCompat(profile: UserHandle): Boolean {
        return try {
            val method = UserManager::class.java.getMethod("isManagedProfile", Int::class.javaPrimitiveType)
            val idMethod = UserHandle::class.java.getMethod("getIdentifier")
            val userId = idMethod.invoke(profile) as Int
            method.invoke(userManager, userId) as Boolean
        } catch (_: Throwable) {
            true
        }
    }

    override fun launch(target: LaunchTarget): Boolean {
        return try {
            when (target) {
                is LaunchTarget.App -> {
                    val user = userManager.getUserForSerialNumber(target.userSerial) ?: return false
                    val component = ComponentName(target.packageName, target.activityName)
                    launcherApps.startMainActivity(component, user, null, null)
                    true
                }
                is LaunchTarget.Shortcut -> {
                    val user = userManager.getUserForSerialNumber(target.userSerial) ?: return false
                    launcherApps.startShortcut(target.packageName, target.shortcutId, null, null, user)
                    true
                }
            }
        } catch (_: Throwable) {
            false
        }
    }

    override fun isTargetInstalled(target: LaunchTarget): Boolean {
        return when (target) {
            is LaunchTarget.App -> {
                val user = userManager.getUserForSerialNumber(target.userSerial) ?: return false
                val component = ComponentName(target.packageName, target.activityName)
                launcherApps.isActivityEnabled(component, user)
            }
            is LaunchTarget.Shortcut -> {
                getShortcuts(target.packageName, target.userSerial).any { it.shortcutId == target.shortcutId }
            }
        }
    }

    override fun getShortcuts(packageName: String, userSerial: Long): List<AppShortcutEntry> {
        val user = userManager.getUserForSerialNumber(userSerial) ?: return emptyList()
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        return try {
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
            }
            launcherApps.getShortcuts(query, user).orEmpty().map { shortcut ->
                AppShortcutEntry(
                    packageName = shortcut.`package`,
                    shortcutId = shortcut.id,
                    label = (shortcut.shortLabel ?: shortcut.longLabel ?: shortcut.id).toString(),
                    userSerial = userSerial
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    override fun openAppInfo(entry: AppEntry) {
        val user = userManager.getUserForSerialNumber(entry.userSerial)
        if (user != null) {
            try {
                launcherApps.startAppDetailsActivity(
                    ComponentName(entry.packageName, entry.activityName),
                    user,
                    null,
                    null
                )
                return
            } catch (_: Throwable) {
            }
        }
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", entry.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    override fun requestUninstall(entry: AppEntry) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", entry.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
