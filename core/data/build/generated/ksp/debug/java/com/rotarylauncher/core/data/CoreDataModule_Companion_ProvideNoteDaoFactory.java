package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.NoteDao;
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
public final class CoreDataModule_Companion_ProvideNoteDaoFactory implements Factory<NoteDao> {
  private final Provider<RotaryDatabase> dbProvider;

  private CoreDataModule_Companion_ProvideNoteDaoFactory(Provider<RotaryDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public NoteDao get() {
    return provideNoteDao(dbProvider.get());
  }

  public static CoreDataModule_Companion_ProvideNoteDaoFactory create(
      Provider<RotaryDatabase> dbProvider) {
    return new CoreDataModule_Companion_ProvideNoteDaoFactory(dbProvider);
  }

  public static NoteDao provideNoteDao(RotaryDatabase db) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideNoteDao(db));
  }
}
