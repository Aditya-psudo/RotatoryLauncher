package com.rotarylauncher.core.data;

import com.rotarylauncher.core.data.db.DialMappingDao;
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
public final class RoomDialMappingRepository_Factory implements Factory<RoomDialMappingRepository> {
  private final Provider<DialMappingDao> dialMappingDaoProvider;

  private RoomDialMappingRepository_Factory(Provider<DialMappingDao> dialMappingDaoProvider) {
    this.dialMappingDaoProvider = dialMappingDaoProvider;
  }

  @Override
  public RoomDialMappingRepository get() {
    return newInstance(dialMappingDaoProvider.get());
  }

  public static RoomDialMappingRepository_Factory create(
      Provider<DialMappingDao> dialMappingDaoProvider) {
    return new RoomDialMappingRepository_Factory(dialMappingDaoProvider);
  }

  public static RoomDialMappingRepository newInstance(DialMappingDao dialMappingDao) {
    return new RoomDialMappingRepository(dialMappingDao);
  }
}
