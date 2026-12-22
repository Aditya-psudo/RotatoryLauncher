package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.DialMappingDao;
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
public final class CoreDataModule_Companion_ProvideDialMappingDaoFactory implements Factory<DialMappingDao> {
  private final Provider<RotaryDatabase> dbProvider;

  private CoreDataModule_Companion_ProvideDialMappingDaoFactory(
      Provider<RotaryDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public DialMappingDao get() {
    return provideDialMappingDao(dbProvider.get());
  }

  public static CoreDataModule_Companion_ProvideDialMappingDaoFactory create(
      Provider<RotaryDatabase> dbProvider) {
    return new CoreDataModule_Companion_ProvideDialMappingDaoFactory(dbProvider);
  }

  public static DialMappingDao provideDialMappingDao(RotaryDatabase db) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideDialMappingDao(db));
  }
}
