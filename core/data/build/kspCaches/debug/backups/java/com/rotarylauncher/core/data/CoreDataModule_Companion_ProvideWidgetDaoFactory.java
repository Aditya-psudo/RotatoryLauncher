package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.RotaryDatabase;
import com.rotarylauncher.core.data.db.WidgetDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class CoreDataModule_Companion_ProvideWidgetDaoFactory implements Factory<WidgetDao> {
  private final Provider<RotaryDatabase> dbProvider;

  private CoreDataModule_Companion_ProvideWidgetDaoFactory(Provider<RotaryDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public WidgetDao get() {
    return provideWidgetDao(dbProvider.get());
  }

  public static CoreDataModule_Companion_ProvideWidgetDaoFactory create(
      Provider<RotaryDatabase> dbProvider) {
    return new CoreDataModule_Companion_ProvideWidgetDaoFactory(dbProvider);
  }

  public static WidgetDao provideWidgetDao(RotaryDatabase db) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideWidgetDao(db));
  }
}
