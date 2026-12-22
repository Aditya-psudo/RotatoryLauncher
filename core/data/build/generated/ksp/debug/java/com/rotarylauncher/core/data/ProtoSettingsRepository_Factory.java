package com.rotarylauncher.core.data;

import androidx.datastore.core.DataStore;
import com.rotarylauncher.core.model.LauncherSettings;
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
public final class ProtoSettingsRepository_Factory implements Factory<ProtoSettingsRepository> {
  private final Provider<DataStore<LauncherSettings>> dataStoreProvider;

  private ProtoSettingsRepository_Factory(Provider<DataStore<LauncherSettings>> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ProtoSettingsRepository get() {
    return newInstance(dataStoreProvider.get());
  }

  public static ProtoSettingsRepository_Factory create(
      Provider<DataStore<LauncherSettings>> dataStoreProvider) {
    return new ProtoSettingsRepository_Factory(dataStoreProvider);
  }

  public static ProtoSettingsRepository newInstance(DataStore<LauncherSettings> dataStore) {
    return new ProtoSettingsRepository(dataStore);
  }
}
