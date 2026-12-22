package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.WidgetDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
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
public final class RoomWidgetRepository_Factory implements Factory<RoomWidgetRepository> {
  private final Provider<WidgetDao> widgetDaoProvider;

  private RoomWidgetRepository_Factory(Provider<WidgetDao> widgetDaoProvider) {
    this.widgetDaoProvider = widgetDaoProvider;
  }

  @Override
  public RoomWidgetRepository get() {
    return newInstance(widgetDaoProvider.get());
  }

  public static RoomWidgetRepository_Factory create(Provider<WidgetDao> widgetDaoProvider) {
    return new RoomWidgetRepository_Factory(widgetDaoProvider);
  }

  public static RoomWidgetRepository newInstance(WidgetDao widgetDao) {
    return new RoomWidgetRepository(widgetDao);
  }
}
