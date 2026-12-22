package com.rotarylauncher.core.apps;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class IconLruCache_Factory implements Factory<IconLruCache> {
  @Override
  public IconLruCache get() {
    return newInstance();
  }

  public static IconLruCache_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static IconLruCache newInstance() {
    return new IconLruCache();
  }

  private static final class InstanceHolder {
    static final IconLruCache_Factory INSTANCE = new IconLruCache_Factory();
  }
}
