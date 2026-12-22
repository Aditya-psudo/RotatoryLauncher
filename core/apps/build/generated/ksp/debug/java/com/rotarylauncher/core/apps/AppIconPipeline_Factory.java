package com.rotarylauncher.core.apps;

import android.content.Context;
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
public final class AppIconPipeline_Factory implements Factory<AppIconPipeline> {
  private final Provider<Context> contextProvider;

  private final Provider<IconLruCache> cacheProvider;

  private AppIconPipeline_Factory(Provider<Context> contextProvider,
      Provider<IconLruCache> cacheProvider) {
    this.contextProvider = contextProvider;
    this.cacheProvider = cacheProvider;
  }

  @Override
  public AppIconPipeline get() {
    return newInstance(contextProvider.get(), cacheProvider.get());
  }

  public static AppIconPipeline_Factory create(Provider<Context> contextProvider,
      Provider<IconLruCache> cacheProvider) {
    return new AppIconPipeline_Factory(contextProvider, cacheProvider);
  }

  public static AppIconPipeline newInstance(Context context, IconLruCache cache) {
    return new AppIconPipeline(context, cache);
  }
}
