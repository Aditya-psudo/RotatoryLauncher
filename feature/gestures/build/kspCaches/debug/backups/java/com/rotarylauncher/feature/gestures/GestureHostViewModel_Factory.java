package com.rotarylauncher.feature.gestures;

import com.rotarylauncher.core.model.GestureBindingRepository;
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
public final class GestureHostViewModel_Factory implements Factory<GestureHostViewModel> {
  private final Provider<GestureBindingRepository> bindingRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<DefaultGestureActionExecutor> actionExecutorProvider;

  private GestureHostViewModel_Factory(Provider<GestureBindingRepository> bindingRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<DefaultGestureActionExecutor> actionExecutorProvider) {
    this.bindingRepositoryProvider = bindingRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.actionExecutorProvider = actionExecutorProvider;
  }

  @Override
  public GestureHostViewModel get() {
    return newInstance(bindingRepositoryProvider.get(), settingsRepositoryProvider.get(), actionExecutorProvider.get());
  }

  public static GestureHostViewModel_Factory create(
      Provider<GestureBindingRepository> bindingRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<DefaultGestureActionExecutor> actionExecutorProvider) {
    return new GestureHostViewModel_Factory(bindingRepositoryProvider, settingsRepositoryProvider, actionExecutorProvider);
  }

  public static GestureHostViewModel newInstance(GestureBindingRepository bindingRepository,
      SettingsRepository settingsRepository, DefaultGestureActionExecutor actionExecutor) {
    return new GestureHostViewModel(bindingRepository, settingsRepository, actionExecutor);
  }
}
