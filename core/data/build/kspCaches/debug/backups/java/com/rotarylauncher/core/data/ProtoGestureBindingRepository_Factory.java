package com.rotarylauncher.core.data;

import androidx.datastore.core.DataStore;
import com.rotarylauncher.core.model.GestureAction;
import com.rotarylauncher.core.model.GestureTrigger;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Map;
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
public final class ProtoGestureBindingRepository_Factory implements Factory<ProtoGestureBindingRepository> {
  private final Provider<DataStore<Map<GestureTrigger, GestureAction>>> dataStoreProvider;

  private ProtoGestureBindingRepository_Factory(
      Provider<DataStore<Map<GestureTrigger, GestureAction>>> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ProtoGestureBindingRepository get() {
    return newInstance(dataStoreProvider.get());
  }

  public static ProtoGestureBindingRepository_Factory create(
      Provider<DataStore<Map<GestureTrigger, GestureAction>>> dataStoreProvider) {
    return new ProtoGestureBindingRepository_Factory(dataStoreProvider);
  }

  public static ProtoGestureBindingRepository newInstance(
      DataStore<Map<GestureTrigger, GestureAction>> dataStore) {
    return new ProtoGestureBindingRepository(dataStore);
  }
}
