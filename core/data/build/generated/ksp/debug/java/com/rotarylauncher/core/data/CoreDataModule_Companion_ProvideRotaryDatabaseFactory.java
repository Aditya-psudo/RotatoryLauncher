package com.rotarylauncher.core.data;

import android.content.Context;
import com.rotarylauncher.core.data.db.RotaryDatabase;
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
public final class CoreDataModule_Companion_ProvideRotaryDatabaseFactory implements Factory<RotaryDatabase> {
  private final Provider<Context> contextProvider;

  private CoreDataModule_Companion_ProvideRotaryDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public RotaryDatabase get() {
    return provideRotaryDatabase(contextProvider.get());
  }

  public static CoreDataModule_Companion_ProvideRotaryDatabaseFactory create(
      Provider<Context> contextProvider) {
    return new CoreDataModule_Companion_ProvideRotaryDatabaseFactory(contextProvider);
  }

  public static RotaryDatabase provideRotaryDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideRotaryDatabase(context));
  }
}
