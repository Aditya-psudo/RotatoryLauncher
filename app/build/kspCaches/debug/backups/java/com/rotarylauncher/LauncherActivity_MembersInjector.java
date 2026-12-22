package com.rotarylauncher;

import com.rotarylauncher.core.model.HomeCoordinator;
import com.rotarylauncher.core.model.SettingsRepository;
import com.rotarylauncher.feature.notepad.widgets.WidgetActivityResultBridge;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class LauncherActivity_MembersInjector implements MembersInjector<LauncherActivity> {
  private final Provider<HomeCoordinator> homeCoordinatorProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<WidgetActivityResultBridge> widgetActivityResultBridgeProvider;

  private LauncherActivity_MembersInjector(Provider<HomeCoordinator> homeCoordinatorProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<WidgetActivityResultBridge> widgetActivityResultBridgeProvider) {
    this.homeCoordinatorProvider = homeCoordinatorProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.widgetActivityResultBridgeProvider = widgetActivityResultBridgeProvider;
  }

  @Override
  public void injectMembers(LauncherActivity instance) {
    injectHomeCoordinator(instance, homeCoordinatorProvider.get());
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
    injectWidgetActivityResultBridge(instance, widgetActivityResultBridgeProvider.get());
  }

  public static MembersInjector<LauncherActivity> create(
      Provider<HomeCoordinator> homeCoordinatorProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<WidgetActivityResultBridge> widgetActivityResultBridgeProvider) {
    return new LauncherActivity_MembersInjector(homeCoordinatorProvider, settingsRepositoryProvider, widgetActivityResultBridgeProvider);
  }

  @InjectedFieldSignature("com.rotarylauncher.LauncherActivity.homeCoordinator")
  public static void injectHomeCoordinator(LauncherActivity instance,
      HomeCoordinator homeCoordinator) {
    instance.homeCoordinator = homeCoordinator;
  }

  @InjectedFieldSignature("com.rotarylauncher.LauncherActivity.settingsRepository")
  public static void injectSettingsRepository(LauncherActivity instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }

  @InjectedFieldSignature("com.rotarylauncher.LauncherActivity.widgetActivityResultBridge")
  public static void injectWidgetActivityResultBridge(LauncherActivity instance,
      WidgetActivityResultBridge widgetActivityResultBridge) {
    instance.widgetActivityResultBridge = widgetActivityResultBridge;
  }
}
