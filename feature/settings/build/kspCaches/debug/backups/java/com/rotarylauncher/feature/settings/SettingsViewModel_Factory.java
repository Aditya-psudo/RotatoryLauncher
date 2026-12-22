package com.rotarylauncher.feature.settings;

import com.rotarylauncher.core.apps.AppIconPipeline;
import com.rotarylauncher.core.model.AppCatalog;
import com.rotarylauncher.core.model.AppPreferencesRepository;
import com.rotarylauncher.core.model.BackupRepository;
import com.rotarylauncher.core.model.DialMappingRepository;
import com.rotarylauncher.core.model.GestureBindingRepository;
import com.rotarylauncher.core.model.HomeCoordinator;
import com.rotarylauncher.core.model.SettingsRepository;
import com.rotarylauncher.core.model.WidgetIdDeleter;
import com.rotarylauncher.core.model.WidgetRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<DialMappingRepository> dialMappingRepositoryProvider;

  private final Provider<GestureBindingRepository> gestureBindingRepositoryProvider;

  private final Provider<AppCatalog> appCatalogProvider;

  private final Provider<AppIconPipeline> iconPipelineProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<BackupRepository> backupRepositoryProvider;

  private final Provider<WidgetRepository> widgetRepositoryProvider;

  private final Provider<WidgetIdDeleter> widgetIdDeleterProvider;

  private final Provider<HomeCoordinator> coordinatorProvider;

  private SettingsViewModel_Factory(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<DialMappingRepository> dialMappingRepositoryProvider,
      Provider<GestureBindingRepository> gestureBindingRepositoryProvider,
      Provider<AppCatalog> appCatalogProvider, Provider<AppIconPipeline> iconPipelineProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<BackupRepository> backupRepositoryProvider,
      Provider<WidgetRepository> widgetRepositoryProvider,
      Provider<WidgetIdDeleter> widgetIdDeleterProvider,
      Provider<HomeCoordinator> coordinatorProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.dialMappingRepositoryProvider = dialMappingRepositoryProvider;
    this.gestureBindingRepositoryProvider = gestureBindingRepositoryProvider;
    this.appCatalogProvider = appCatalogProvider;
    this.iconPipelineProvider = iconPipelineProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.backupRepositoryProvider = backupRepositoryProvider;
    this.widgetRepositoryProvider = widgetRepositoryProvider;
    this.widgetIdDeleterProvider = widgetIdDeleterProvider;
    this.coordinatorProvider = coordinatorProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsRepositoryProvider.get(), dialMappingRepositoryProvider.get(), gestureBindingRepositoryProvider.get(), appCatalogProvider.get(), iconPipelineProvider.get(), appPreferencesRepositoryProvider.get(), backupRepositoryProvider.get(), widgetRepositoryProvider.get(), widgetIdDeleterProvider.get(), coordinatorProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<DialMappingRepository> dialMappingRepositoryProvider,
      Provider<GestureBindingRepository> gestureBindingRepositoryProvider,
      Provider<AppCatalog> appCatalogProvider, Provider<AppIconPipeline> iconPipelineProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<BackupRepository> backupRepositoryProvider,
      Provider<WidgetRepository> widgetRepositoryProvider,
      Provider<WidgetIdDeleter> widgetIdDeleterProvider,
      Provider<HomeCoordinator> coordinatorProvider) {
    return new SettingsViewModel_Factory(settingsRepositoryProvider, dialMappingRepositoryProvider, gestureBindingRepositoryProvider, appCatalogProvider, iconPipelineProvider, appPreferencesRepositoryProvider, backupRepositoryProvider, widgetRepositoryProvider, widgetIdDeleterProvider, coordinatorProvider);
  }

  public static SettingsViewModel newInstance(SettingsRepository settingsRepository,
      DialMappingRepository dialMappingRepository,
      GestureBindingRepository gestureBindingRepository, AppCatalog appCatalog,
      AppIconPipeline iconPipeline, AppPreferencesRepository appPreferencesRepository,
      BackupRepository backupRepository, WidgetRepository widgetRepository,
      WidgetIdDeleter widgetIdDeleter, HomeCoordinator coordinator) {
    return new SettingsViewModel(settingsRepository, dialMappingRepository, gestureBindingRepository, appCatalog, iconPipeline, appPreferencesRepository, backupRepository, widgetRepository, widgetIdDeleter, coordinator);
  }
}
