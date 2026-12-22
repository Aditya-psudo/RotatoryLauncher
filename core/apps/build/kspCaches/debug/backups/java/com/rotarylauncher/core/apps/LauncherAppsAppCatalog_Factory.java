package com.rotarylauncher.core.apps;

import android.content.Context;
import com.rotarylauncher.core.model.AppPreferencesRepository;
import com.rotarylauncher.core.model.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class LauncherAppsAppCatalog_Factory implements Factory<LauncherAppsAppCatalog> {
  private final Provider<Context> contextProvider;

  private final Provider<AppIconPipeline> iconPipelineProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private LauncherAppsAppCatalog_Factory(Provider<Context> contextProvider,
      Provider<AppIconPipeline> iconPipelineProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.iconPipelineProvider = iconPipelineProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public LauncherAppsAppCatalog get() {
    return newInstance(contextProvider.get(), iconPipelineProvider.get(), appPreferencesRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static LauncherAppsAppCatalog_Factory create(Provider<Context> contextProvider,
      Provider<AppIconPipeline> iconPipelineProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new LauncherAppsAppCatalog_Factory(contextProvider, iconPipelineProvider, appPreferencesRepositoryProvider, settingsRepositoryProvider);
  }

  public static LauncherAppsAppCatalog newInstance(Context context, AppIconPipeline iconPipeline,
      AppPreferencesRepository appPreferencesRepository, SettingsRepository settingsRepository) {
    return new LauncherAppsAppCatalog(context, iconPipeline, appPreferencesRepository, settingsRepository);
  }
}
