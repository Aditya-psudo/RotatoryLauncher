package com.rotarylauncher.core.data;

import android.content.Context;
import androidx.datastore.core.DataStore;
import com.rotarylauncher.core.model.GestureAction;
import com.rotarylauncher.core.model.GestureTrigger;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Map;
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
public final class CoreDataModule_Companion_ProvideGestureBindingsDataStoreFactory implements Factory<DataStore<Map<GestureTrigger, GestureAction>>> {
  private final Provider<Context> contextProvider;

  private CoreDataModule_Companion_ProvideGestureBindingsDataStoreFactory(
      Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public DataStore<Map<GestureTrigger, GestureAction>> get() {
    return provideGestureBindingsDataStore(contextProvider.get());
  }

  public static CoreDataModule_Companion_ProvideGestureBindingsDataStoreFactory create(
      Provider<Context> contextProvider) {
    return new CoreDataModule_Companion_ProvideGestureBindingsDataStoreFactory(contextProvider);
  }

  public static DataStore<Map<GestureTrigger, GestureAction>> provideGestureBindingsDataStore(
      Context context) {
    return Preconditions.checkNotNullFromProvides(CoreDataModule.Companion.provideGestureBindingsDataStore(context));
  }
}
