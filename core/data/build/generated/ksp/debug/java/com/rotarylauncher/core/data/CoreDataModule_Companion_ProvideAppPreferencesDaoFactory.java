package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.AppPreferencesDao;
import com.rotarylauncher.core.data.db.RotaryDatabase;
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
public final class CoreDataModule_Companion_ProvideAppPreferencesDaoFactory implements Factory<AppPreferencesDao> {
  private final Provider<RotaryDatabase> dbProvider;

  private CoreDataModule_Companion_ProvideAppPreferencesDaoFactory(
      Provider<RotaryDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AppPreferencesDao get() {
    return provideAppPreferencesDao(dbProvider.get());
  }

  public static CoreDataModule_Companion_ProvideAppPreferencesDaoFactory create(
      Provider<RotaryDatabase> dbProvider) {
    return new CoreDataModule_Companion_ProvideAppPreferencesDaoFactory(dbProvider);
  }

  public static AppPreferencesDao provideAppPreferencesDao(RotaryDatabase db) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideAppPreferencesDao(db));
  }
}
