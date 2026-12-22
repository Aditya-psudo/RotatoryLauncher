package com.rotarylauncher.core.data;

import android.content.Context;
import androidx.datastore.core.DataStore;
import com.rotarylauncher.core.model.LauncherSettings;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class CoreDataModule_Companion_ProvideLauncherSettingsDataStoreFactory implements Factory<DataStore<LauncherSettings>> {
  private final Provider<Context> contextProvider;

  private CoreDataModule_Companion_ProvideLauncherSettingsDataStoreFactory(
      Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public DataStore<LauncherSettings> get() {
    return provideLauncherSettingsDataStore(contextProvider.get());
  }

  public static CoreDataModule_Companion_ProvideLauncherSettingsDataStoreFactory create(
      Provider<Context> contextProvider) {
    return new CoreDataModule_Companion_ProvideLauncherSettingsDataStoreFactory(contextProvider);
  }

  public static DataStore<LauncherSettings> provideLauncherSettingsDataStore(Context context) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideLauncherSettingsDataStore(context));
  }
}
