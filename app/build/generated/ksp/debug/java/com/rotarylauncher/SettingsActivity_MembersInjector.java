package com.rotarylauncher;

import com.rotarylauncher.core.model.HomeCoordinator;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class SettingsActivity_MembersInjector implements MembersInjector<SettingsActivity> {
  private final Provider<HomeCoordinator> homeCoordinatorProvider;

  private SettingsActivity_MembersInjector(Provider<HomeCoordinator> homeCoordinatorProvider) {
    this.homeCoordinatorProvider = homeCoordinatorProvider;
  }

  @Override
  public void injectMembers(SettingsActivity instance) {
    injectHomeCoordinator(instance, homeCoordinatorProvider.get());
  }

  public static MembersInjector<SettingsActivity> create(
      Provider<HomeCoordinator> homeCoordinatorProvider) {
    return new SettingsActivity_MembersInjector(homeCoordinatorProvider);
  }

  @InjectedFieldSignature("com.rotarylauncher.SettingsActivity.homeCoordinator")
  public static void injectHomeCoordinator(SettingsActivity instance,
      HomeCoordinator homeCoordinator) {
    instance.homeCoordinator = homeCoordinator;
  }
}
