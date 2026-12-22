package com.rotarylauncher.feature.dial;

import com.rotarylauncher.core.apps.AppIconPipeline;
import com.rotarylauncher.core.model.AppCatalog;
import com.rotarylauncher.core.model.DialMappingRepository;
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
public final class DialViewModel_Factory implements Factory<DialViewModel> {
  private final Provider<DialMappingRepository> mappingRepositoryProvider;

  private final Provider<AppCatalog> appCatalogProvider;

  private final Provider<AppIconPipeline> iconPipelineProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private DialViewModel_Factory(Provider<DialMappingRepository> mappingRepositoryProvider,
      Provider<AppCatalog> appCatalogProvider, Provider<AppIconPipeline> iconPipelineProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.mappingRepositoryProvider = mappingRepositoryProvider;
    this.appCatalogProvider = appCatalogProvider;
    this.iconPipelineProvider = iconPipelineProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public DialViewModel get() {
    return newInstance(mappingRepositoryProvider.get(), appCatalogProvider.get(), iconPipelineProvider.get(), settingsRepositoryProvider.get());
  }

  public static DialViewModel_Factory create(
      Provider<DialMappingRepository> mappingRepositoryProvider,
      Provider<AppCatalog> appCatalogProvider, Provider<AppIconPipeline> iconPipelineProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new DialViewModel_Factory(mappingRepositoryProvider, appCatalogProvider, iconPipelineProvider, settingsRepositoryProvider);
  }

  public static DialViewModel newInstance(DialMappingRepository mappingRepository,
      AppCatalog appCatalog, AppIconPipeline iconPipeline, SettingsRepository settingsRepository) {
    return new DialViewModel(mappingRepository, appCatalog, iconPipeline, settingsRepository);
  }
}
