package com.rotarylauncher.feature.notepad.widgets;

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
public final class AndroidWidgetHostController_Factory implements Factory<AndroidWidgetHostController> {
  private final Provider<Context> contextProvider;

  private final Provider<WidgetActivityResultBridge> resultBridgeProvider;

  private AndroidWidgetHostController_Factory(Provider<Context> contextProvider,
      Provider<WidgetActivityResultBridge> resultBridgeProvider) {
    this.contextProvider = contextProvider;
    this.resultBridgeProvider = resultBridgeProvider;
  }

  @Override
  public AndroidWidgetHostController get() {
    return newInstance(contextProvider.get(), resultBridgeProvider.get());
  }

  public static AndroidWidgetHostController_Factory create(Provider<Context> contextProvider,
      Provider<WidgetActivityResultBridge> resultBridgeProvider) {
    return new AndroidWidgetHostController_Factory(contextProvider, resultBridgeProvider);
  }

  public static AndroidWidgetHostController newInstance(Context context,
      WidgetActivityResultBridge resultBridge) {
    return new AndroidWidgetHostController(context, resultBridge);
  }
}
