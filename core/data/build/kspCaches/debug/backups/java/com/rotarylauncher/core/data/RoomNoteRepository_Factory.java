package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.NoteDao;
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
public final class RoomNoteRepository_Factory implements Factory<RoomNoteRepository> {
  private final Provider<NoteDao> noteDaoProvider;

  private RoomNoteRepository_Factory(Provider<NoteDao> noteDaoProvider) {
    this.noteDaoProvider = noteDaoProvider;
  }

  @Override
  public RoomNoteRepository get() {
    return newInstance(noteDaoProvider.get());
  }

  public static RoomNoteRepository_Factory create(Provider<NoteDao> noteDaoProvider) {
    return new RoomNoteRepository_Factory(noteDaoProvider);
  }

  public static RoomNoteRepository newInstance(NoteDao noteDao) {
    return new RoomNoteRepository(noteDao);
  }
}
