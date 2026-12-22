package com.rotarylauncher.feature.search;

import com.rotarylauncher.core.apps.AppIconPipeline;
import com.rotarylauncher.core.model.AppCatalog;
import com.rotarylauncher.core.model.AppPreferencesRepository;
import com.rotarylauncher.core.model.HomeCoordinator;
import com.rotarylauncher.core.model.SettingsRepository;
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
public final class SearchViewModel_Factory implements Factory<SearchViewModel> {
  private final Provider<AppCatalog> appCatalogProvider;

  private final Provider<AppIconPipeline> iconPipelineProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<HomeCoordinator> coordinatorProvider;

  private SearchViewModel_Factory(Provider<AppCatalog> appCatalogProvider,
      Provider<AppIconPipeline> iconPipelineProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<HomeCoordinator> coordinatorProvider) {
    this.appCatalogProvider = appCatalogProvider;
    this.iconPipelineProvider = iconPipelineProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.coordinatorProvider = coordinatorProvider;
  }

  @Override
  public SearchViewModel get() {
    return newInstance(appCatalogProvider.get(), iconPipelineProvider.get(), settingsRepositoryProvider.get(), appPreferencesRepositoryProvider.get(), coordinatorProvider.get());
  }

  public static SearchViewModel_Factory create(Provider<AppCatalog> appCatalogProvider,
      Provider<AppIconPipeline> iconPipelineProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<HomeCoordinator> coordinatorProvider) {
    return new SearchViewModel_Factory(appCatalogProvider, iconPipelineProvider, settingsRepositoryProvider, appPreferencesRepositoryProvider, coordinatorProvider);
  }

  public static SearchViewModel newInstance(AppCatalog appCatalog, AppIconPipeline iconPipeline,
      SettingsRepository settingsRepository, AppPreferencesRepository appPreferencesRepository,
      HomeCoordinator coordinator) {
    return new SearchViewModel(appCatalog, iconPipeline, settingsRepository, appPreferencesRepository, coordinator);
  }
}
