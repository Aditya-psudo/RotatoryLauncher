package com.rotarylauncher.feature.notepad.widgets;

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
public final class WidgetActivityResultBridge_Factory implements Factory<WidgetActivityResultBridge> {
  @Override
  public WidgetActivityResultBridge get() {
    return newInstance();
  }

  public static WidgetActivityResultBridge_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static WidgetActivityResultBridge newInstance() {
    return new WidgetActivityResultBridge();
  }

  private static final class InstanceHolder {
    static final WidgetActivityResultBridge_Factory INSTANCE = new WidgetActivityResultBridge_Factory();
  }
}
