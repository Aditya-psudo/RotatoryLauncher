package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.AppPreferencesDao;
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
public final class RoomAppPreferencesRepository_Factory implements Factory<RoomAppPreferencesRepository> {
  private final Provider<AppPreferencesDao> daoProvider;

  private RoomAppPreferencesRepository_Factory(Provider<AppPreferencesDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public RoomAppPreferencesRepository get() {
    return newInstance(daoProvider.get());
  }

  public static RoomAppPreferencesRepository_Factory create(
      Provider<AppPreferencesDao> daoProvider) {
    return new RoomAppPreferencesRepository_Factory(daoProvider);
  }

  public static RoomAppPreferencesRepository newInstance(AppPreferencesDao dao) {
    return new RoomAppPreferencesRepository(dao);
  }
}
