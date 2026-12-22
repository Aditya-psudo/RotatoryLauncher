package com.rotarylauncher.feature.gestures;

import android.content.Context;
import com.rotarylauncher.core.model.AppCatalog;
import com.rotarylauncher.core.model.HomeCoordinator;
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
public final class DefaultGestureActionExecutor_Factory implements Factory<DefaultGestureActionExecutor> {
  private final Provider<Context> contextProvider;

  private final Provider<AppCatalog> appCatalogProvider;

  private final Provider<HomeCoordinator> coordinatorProvider;

  private DefaultGestureActionExecutor_Factory(Provider<Context> contextProvider,
      Provider<AppCatalog> appCatalogProvider, Provider<HomeCoordinator> coordinatorProvider) {
    this.contextProvider = contextProvider;
    this.appCatalogProvider = appCatalogProvider;
    this.coordinatorProvider = coordinatorProvider;
  }

  @Override
  public DefaultGestureActionExecutor get() {
    return newInstance(contextProvider.get(), appCatalogProvider.get(), coordinatorProvider.get());
  }

  public static DefaultGestureActionExecutor_Factory create(Provider<Context> contextProvider,
      Provider<AppCatalog> appCatalogProvider, Provider<HomeCoordinator> coordinatorProvider) {
    return new DefaultGestureActionExecutor_Factory(contextProvider, appCatalogProvider, coordinatorProvider);
  }

  public static DefaultGestureActionExecutor newInstance(Context context, AppCatalog appCatalog,
      HomeCoordinator coordinator) {
    return new DefaultGestureActionExecutor(context, appCatalog, coordinator);
  }
}
