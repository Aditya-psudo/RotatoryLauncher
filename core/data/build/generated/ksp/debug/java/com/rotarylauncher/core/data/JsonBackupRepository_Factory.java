package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.AppPreferencesDao;
import com.rotarylauncher.core.data.db.DialMappingDao;
import com.rotarylauncher.core.data.db.NoteDao;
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
public final class JsonBackupRepository_Factory implements Factory<JsonBackupRepository> {
  private final Provider<ProtoSettingsRepository> settingsRepositoryProvider;

  private final Provider<ProtoGestureBindingRepository> gestureBindingRepositoryProvider;

  private final Provider<NoteDao> noteDaoProvider;

  private final Provider<DialMappingDao> dialMappingDaoProvider;

  private final Provider<AppPreferencesDao> appPreferencesDaoProvider;

  private final Provider<WidgetDao> widgetDaoProvider;

  private JsonBackupRepository_Factory(Provider<ProtoSettingsRepository> settingsRepositoryProvider,
      Provider<ProtoGestureBindingRepository> gestureBindingRepositoryProvider,
      Provider<NoteDao> noteDaoProvider, Provider<DialMappingDao> dialMappingDaoProvider,
      Provider<AppPreferencesDao> appPreferencesDaoProvider,
      Provider<WidgetDao> widgetDaoProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.gestureBindingRepositoryProvider = gestureBindingRepositoryProvider;
    this.noteDaoProvider = noteDaoProvider;
    this.dialMappingDaoProvider = dialMappingDaoProvider;
    this.appPreferencesDaoProvider = appPreferencesDaoProvider;
    this.widgetDaoProvider = widgetDaoProvider;
  }

  @Override
  public JsonBackupRepository get() {
    return newInstance(settingsRepositoryProvider.get(), gestureBindingRepositoryProvider.get(), noteDaoProvider.get(), dialMappingDaoProvider.get(), appPreferencesDaoProvider.get(), widgetDaoProvider.get());
  }

  public static JsonBackupRepository_Factory create(
      Provider<ProtoSettingsRepository> settingsRepositoryProvider,
      Provider<ProtoGestureBindingRepository> gestureBindingRepositoryProvider,
      Provider<NoteDao> noteDaoProvider, Provider<DialMappingDao> dialMappingDaoProvider,
      Provider<AppPreferencesDao> appPreferencesDaoProvider,
      Provider<WidgetDao> widgetDaoProvider) {
    return new JsonBackupRepository_Factory(settingsRepositoryProvider, gestureBindingRepositoryProvider, noteDaoProvider, dialMappingDaoProvider, appPreferencesDaoProvider, widgetDaoProvider);
  }

  public static JsonBackupRepository newInstance(ProtoSettingsRepository settingsRepository,
      ProtoGestureBindingRepository gestureBindingRepository, NoteDao noteDao,
      DialMappingDao dialMappingDao, AppPreferencesDao appPreferencesDao, WidgetDao widgetDao) {
    return new JsonBackupRepository(settingsRepository, gestureBindingRepository, noteDao, dialMappingDao, appPreferencesDao, widgetDao);
  }
}
