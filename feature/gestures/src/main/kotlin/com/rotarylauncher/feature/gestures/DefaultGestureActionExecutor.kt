package com.rotarylauncher.feature.gestures

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import com.rotarylauncher.core.model.AppCatalog
import com.rotarylauncher.core.model.ExecutionResult
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureActionExecutor
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.model.PermissionType
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultGestureActionExecutor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appCatalog: AppCatalog,
    private val coordinator: HomeCoordinator
) : GestureActionExecutor {

    private val cameraManager: CameraManager? by lazy {
        context.getSystemService(CameraManager::class.java)
    }

    @Volatile
    private var torchEnabled: Boolean = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            torchEnabled = enabled
        }
    }

    init {
        runCatching {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
    }

    override suspend fun execute(action: GestureAction): ExecutionResult {
        return executeAt(action, originX = null, originY = null)
    }

    fun executeAt(action: GestureAction, originX: Float?, originY: Float?): ExecutionResult {
        return when (action) {
            is GestureAction.Launch -> {
                if (!appCatalog.isTargetInstalled(action.target)) {
                    ExecutionResult.Failed(
                        "App removed (${action.label.ifBlank { "target" }}). Reassign in Settings."
                    )
                } else if (appCatalog.launch(action.target)) {
                    ExecutionResult.Success
                } else {
                    ExecutionResult.Failed("Could not launch ${action.label.ifBlank { "target" }}.")
                }
            }

            GestureAction.OpenLauncherSettings -> {
                coordinator.showSettingsSheet(originX, originY)
                ExecutionResult.Success
            }

            GestureAction.OpenSearch -> {
                coordinator.showOverlay(OverlayState.Search)
                ExecutionResult.Success
            }

            GestureAction.OpenAppDrawer -> {
                coordinator.showOverlay(OverlayState.FullAppDrawer)
                ExecutionResult.Success
            }

            GestureAction.FocusNotepad -> {
                coordinator.requestFocusNotepad()
                ExecutionResult.Success
            }

            GestureAction.ExpandNotifications -> {
                val service = RotaryAccessibilityService.instance
                if (service == null) {
                    ExecutionResult.NeedsPermission(
                        permissionTitle = "Enable Accessibility Service",
                        explanation = "Rotary Launcher uses its optional Accessibility Service only when you trigger Notification Shade or Lock Screen gestures. No screen content is read or collected.",
                        permissionType = PermissionType.AccessibilityService
                    )
                } else if (service.expandNotifications()) {
                    ExecutionResult.Success
                } else {
                    ExecutionResult.Failed("Could not expand notification shade.")
                }
            }

            GestureAction.LockScreen -> {
                val service = RotaryAccessibilityService.instance
                if (service == null) {
                    ExecutionResult.NeedsPermission(
                        permissionTitle = "Enable Accessibility Service",
                        explanation = "Rotary Launcher uses its optional Accessibility Service only to lock the screen or expand notifications on your gesture.",
                        permissionType = PermissionType.AccessibilityService
                    )
                } else if (service.lockScreen()) {
                    ExecutionResult.Success
                } else {
                    ExecutionResult.Failed("Lock screen requires Android 9 or newer with Accessibility enabled.")
                }
            }

            GestureAction.ToggleFlashlight -> toggleTorch()

            GestureAction.None -> ExecutionResult.Success
        }
    }

    private fun toggleTorch(): ExecutionResult {
        val manager = cameraManager ?: return ExecutionResult.Failed("Camera service unavailable.")
        return try {
            val flashCameraId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return ExecutionResult.Failed("No flashlight found on this device.")

            val next = !torchEnabled
            manager.setTorchMode(flashCameraId, next)
            torchEnabled = next
            ExecutionResult.Success
        } catch (e: Throwable) {
            ExecutionResult.Failed(e.message ?: "Could not toggle flashlight.")
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class GesturesModule {
    @Binds
    abstract fun bindGestureActionExecutor(impl: DefaultGestureActionExecutor): GestureActionExecutor
}
