package com.rotarylauncher.feature.notepad;

import com.rotarylauncher.core.model.NoteRepository;
import com.rotarylauncher.core.model.SettingsRepository;
import com.rotarylauncher.core.model.WidgetRepository;
import com.rotarylauncher.feature.notepad.widgets.WidgetHostController;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class NotepadViewModel_Factory implements Factory<NotepadViewModel> {
  private final Provider<NoteRepository> noteRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<WidgetRepository> widgetRepositoryProvider;

  private final Provider<WidgetHostController> widgetHostControllerProvider;

  private NotepadViewModel_Factory(Provider<NoteRepository> noteRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<WidgetRepository> widgetRepositoryProvider,
      Provider<WidgetHostController> widgetHostControllerProvider) {
    this.noteRepositoryProvider = noteRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.widgetRepositoryProvider = widgetRepositoryProvider;
    this.widgetHostControllerProvider = widgetHostControllerProvider;
  }

  @Override
  public NotepadViewModel get() {
    return newInstance(noteRepositoryProvider.get(), settingsRepositoryProvider.get(), widgetRepositoryProvider.get(), widgetHostControllerProvider.get());
  }

  public static NotepadViewModel_Factory create(Provider<NoteRepository> noteRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<WidgetRepository> widgetRepositoryProvider,
      Provider<WidgetHostController> widgetHostControllerProvider) {
    return new NotepadViewModel_Factory(noteRepositoryProvider, settingsRepositoryProvider, widgetRepositoryProvider, widgetHostControllerProvider);
  }

  public static NotepadViewModel newInstance(NoteRepository noteRepository,
      SettingsRepository settingsRepository, WidgetRepository widgetRepository,
      WidgetHostController widgetHostController) {
    return new NotepadViewModel(noteRepository, settingsRepository, widgetRepository, widgetHostController);
  }
}
