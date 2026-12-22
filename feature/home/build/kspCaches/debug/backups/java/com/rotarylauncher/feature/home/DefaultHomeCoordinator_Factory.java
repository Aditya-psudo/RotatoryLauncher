package com.rotarylauncher.feature.home;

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
public final class DefaultHomeCoordinator_Factory implements Factory<DefaultHomeCoordinator> {
  @Override
  public DefaultHomeCoordinator get() {
    return newInstance();
  }

  public static DefaultHomeCoordinator_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DefaultHomeCoordinator newInstance() {
    return new DefaultHomeCoordinator();
  }

  private static final class InstanceHolder {
    static final DefaultHomeCoordinator_Factory INSTANCE = new DefaultHomeCoordinator_Factory();
  }
}
