package com.rotarylauncher;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.datastore.core.DataStore;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.rotarylauncher.core.apps.AppIconPipeline;
import com.rotarylauncher.core.apps.IconLruCache;
import com.rotarylauncher.core.apps.LauncherAppsAppCatalog;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideAppPreferencesDaoFactory;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideDialMappingDaoFactory;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideGestureBindingsDataStoreFactory;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideLauncherSettingsDataStoreFactory;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideNoteDaoFactory;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideRotaryDatabaseFactory;
import com.rotarylauncher.core.data.CoreDataModule_Companion_ProvideWidgetDaoFactory;
import com.rotarylauncher.core.data.JsonBackupRepository;
import com.rotarylauncher.core.data.ProtoGestureBindingRepository;
import com.rotarylauncher.core.data.ProtoSettingsRepository;
import com.rotarylauncher.core.data.RoomAppPreferencesRepository;
import com.rotarylauncher.core.data.RoomDialMappingRepository;
import com.rotarylauncher.core.data.RoomNoteRepository;
import com.rotarylauncher.core.data.RoomWidgetRepository;
import com.rotarylauncher.core.data.db.AppPreferencesDao;
import com.rotarylauncher.core.data.db.DialMappingDao;
import com.rotarylauncher.core.data.db.NoteDao;
import com.rotarylauncher.core.data.db.RotaryDatabase;
import com.rotarylauncher.core.data.db.WidgetDao;
import com.rotarylauncher.core.model.GestureAction;
import com.rotarylauncher.core.model.GestureTrigger;
import com.rotarylauncher.core.model.LauncherSettings;
import com.rotarylauncher.feature.dial.DialViewModel;
import com.rotarylauncher.feature.dial.DialViewModel_HiltModules;
import com.rotarylauncher.feature.dial.DialViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.rotarylauncher.feature.dial.DialViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.rotarylauncher.feature.gestures.DefaultGestureActionExecutor;
import com.rotarylauncher.feature.gestures.GestureHostViewModel;
import com.rotarylauncher.feature.gestures.GestureHostViewModel_HiltModules;
import com.rotarylauncher.feature.gestures.GestureHostViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.rotarylauncher.feature.gestures.GestureHostViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.rotarylauncher.feature.home.DefaultHomeCoordinator;
import com.rotarylauncher.feature.notepad.NotepadViewModel;
import com.rotarylauncher.feature.notepad.NotepadViewModel_HiltModules;
import com.rotarylauncher.feature.notepad.NotepadViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.rotarylauncher.feature.notepad.NotepadViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.rotarylauncher.feature.notepad.widgets.AndroidWidgetHostController;
import com.rotarylauncher.feature.notepad.widgets.WidgetActivityResultBridge;
import com.rotarylauncher.feature.search.SearchViewModel;
import com.rotarylauncher.feature.search.SearchViewModel_HiltModules;
import com.rotarylauncher.feature.search.SearchViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.rotarylauncher.feature.search.SearchViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.rotarylauncher.feature.settings.SettingsViewModel;
import com.rotarylauncher.feature.settings.SettingsViewModel_HiltModules;
import com.rotarylauncher.feature.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.rotarylauncher.feature.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerRotaryLauncherApp_HiltComponents_SingletonC {
  private DaggerRotaryLauncherApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public RotaryLauncherApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements RotaryLauncherApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements RotaryLauncherApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements RotaryLauncherApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements RotaryLauncherApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements RotaryLauncherApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements RotaryLauncherApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements RotaryLauncherApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public RotaryLauncherApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends RotaryLauncherApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends RotaryLauncherApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends RotaryLauncherApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends RotaryLauncherApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    Map keySetMapOfClassOfObjectAndBooleanBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, Boolean>newMapBuilder(5);
      mapBuilder.put(DialViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, DialViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(GestureHostViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, GestureHostViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(NotepadViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, NotepadViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(SearchViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SearchViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide());
      return mapBuilder.build();
    }

    @Override
    public void injectLauncherActivity(LauncherActivity arg0) {
      injectLauncherActivity2(arg0);
    }

    @Override
    public void injectSettingsActivity(SettingsActivity arg0) {
      injectSettingsActivity2(arg0);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(keySetMapOfClassOfObjectAndBooleanBuilder());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    private LauncherActivity injectLauncherActivity2(LauncherActivity instance) {
      LauncherActivity_MembersInjector.injectHomeCoordinator(instance, singletonCImpl.defaultHomeCoordinatorProvider.get());
      LauncherActivity_MembersInjector.injectSettingsRepository(instance, singletonCImpl.protoSettingsRepositoryProvider.get());
      LauncherActivity_MembersInjector.injectWidgetActivityResultBridge(instance, singletonCImpl.widgetActivityResultBridgeProvider.get());
      return instance;
    }

    private SettingsActivity injectSettingsActivity2(SettingsActivity instance2) {
      SettingsActivity_MembersInjector.injectHomeCoordinator(instance2, singletonCImpl.defaultHomeCoordinatorProvider.get());
      return instance2;
    }
  }

  private static final class ViewModelCImpl extends RotaryLauncherApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<DialViewModel> dialViewModelProvider;

    Provider<GestureHostViewModel> gestureHostViewModelProvider;

    Provider<NotepadViewModel> notepadViewModelProvider;

    Provider<SearchViewModel> searchViewModelProvider;

    Provider<SettingsViewModel> settingsViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    Map hiltViewModelMapMapOfClassOfObjectAndProviderOfViewModelBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(5);
      mapBuilder.put(DialViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (dialViewModelProvider)));
      mapBuilder.put(GestureHostViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (gestureHostViewModelProvider)));
      mapBuilder.put(NotepadViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (notepadViewModelProvider)));
      mapBuilder.put(SearchViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (searchViewModelProvider)));
      mapBuilder.put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (settingsViewModelProvider)));
      return mapBuilder.build();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.dialViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.gestureHostViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.notepadViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.searchViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(hiltViewModelMapMapOfClassOfObjectAndProviderOfViewModelBuilder());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.rotarylauncher.feature.dial.DialViewModel
          return (T) new DialViewModel(singletonCImpl.roomDialMappingRepositoryProvider.get(), singletonCImpl.launcherAppsAppCatalogProvider.get(), singletonCImpl.appIconPipelineProvider.get(), singletonCImpl.protoSettingsRepositoryProvider.get());

          case 1: // com.rotarylauncher.feature.gestures.GestureHostViewModel
          return (T) new GestureHostViewModel(singletonCImpl.protoGestureBindingRepositoryProvider.get(), singletonCImpl.protoSettingsRepositoryProvider.get(), singletonCImpl.defaultGestureActionExecutorProvider.get());

          case 2: // com.rotarylauncher.feature.notepad.NotepadViewModel
          return (T) new NotepadViewModel(singletonCImpl.roomNoteRepositoryProvider.get(), singletonCImpl.protoSettingsRepositoryProvider.get(), singletonCImpl.roomWidgetRepositoryProvider.get(), singletonCImpl.androidWidgetHostControllerProvider.get());

          case 3: // com.rotarylauncher.feature.search.SearchViewModel
          return (T) new SearchViewModel(singletonCImpl.launcherAppsAppCatalogProvider.get(), singletonCImpl.appIconPipelineProvider.get(), singletonCImpl.protoSettingsRepositoryProvider.get(), singletonCImpl.roomAppPreferencesRepositoryProvider.get(), singletonCImpl.defaultHomeCoordinatorProvider.get());

          case 4: // com.rotarylauncher.feature.settings.SettingsViewModel
          return (T) new SettingsViewModel(singletonCImpl.protoSettingsRepositoryProvider.get(), singletonCImpl.roomDialMappingRepositoryProvider.get(), singletonCImpl.protoGestureBindingRepositoryProvider.get(), singletonCImpl.launcherAppsAppCatalogProvider.get(), singletonCImpl.appIconPipelineProvider.get(), singletonCImpl.roomAppPreferencesRepositoryProvider.get(), singletonCImpl.jsonBackupRepositoryProvider.get(), singletonCImpl.roomWidgetRepositoryProvider.get(), singletonCImpl.androidWidgetHostControllerProvider.get(), singletonCImpl.defaultHomeCoordinatorProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends RotaryLauncherApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends RotaryLauncherApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends RotaryLauncherApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<DefaultHomeCoordinator> defaultHomeCoordinatorProvider;

    Provider<DataStore<LauncherSettings>> provideLauncherSettingsDataStoreProvider;

    Provider<ProtoSettingsRepository> protoSettingsRepositoryProvider;

    Provider<WidgetActivityResultBridge> widgetActivityResultBridgeProvider;

    Provider<RotaryDatabase> provideRotaryDatabaseProvider;

    Provider<RoomDialMappingRepository> roomDialMappingRepositoryProvider;

    Provider<IconLruCache> iconLruCacheProvider;

    Provider<AppIconPipeline> appIconPipelineProvider;

    Provider<RoomAppPreferencesRepository> roomAppPreferencesRepositoryProvider;

    Provider<LauncherAppsAppCatalog> launcherAppsAppCatalogProvider;

    Provider<DataStore<Map<GestureTrigger, GestureAction>>> provideGestureBindingsDataStoreProvider;

    Provider<ProtoGestureBindingRepository> protoGestureBindingRepositoryProvider;

    Provider<DefaultGestureActionExecutor> defaultGestureActionExecutorProvider;

    Provider<RoomNoteRepository> roomNoteRepositoryProvider;

    Provider<RoomWidgetRepository> roomWidgetRepositoryProvider;

    Provider<AndroidWidgetHostController> androidWidgetHostControllerProvider;

    Provider<JsonBackupRepository> jsonBackupRepositoryProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    DialMappingDao dialMappingDao() {
      return CoreDataModule_Companion_ProvideDialMappingDaoFactory.provideDialMappingDao(provideRotaryDatabaseProvider.get());
    }

    AppPreferencesDao appPreferencesDao() {
      return CoreDataModule_Companion_ProvideAppPreferencesDaoFactory.provideAppPreferencesDao(provideRotaryDatabaseProvider.get());
    }

    NoteDao noteDao() {
      return CoreDataModule_Companion_ProvideNoteDaoFactory.provideNoteDao(provideRotaryDatabaseProvider.get());
    }

    WidgetDao widgetDao() {
      return CoreDataModule_Companion_ProvideWidgetDaoFactory.provideWidgetDao(provideRotaryDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.defaultHomeCoordinatorProvider = DoubleCheck.provider(new SwitchingProvider<DefaultHomeCoordinator>(singletonCImpl, 0));
      this.provideLauncherSettingsDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<DataStore<LauncherSettings>>(singletonCImpl, 2));
      this.protoSettingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ProtoSettingsRepository>(singletonCImpl, 1));
      this.widgetActivityResultBridgeProvider = DoubleCheck.provider(new SwitchingProvider<WidgetActivityResultBridge>(singletonCImpl, 3));
      this.provideRotaryDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<RotaryDatabase>(singletonCImpl, 5));
      this.roomDialMappingRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RoomDialMappingRepository>(singletonCImpl, 4));
      this.iconLruCacheProvider = DoubleCheck.provider(new SwitchingProvider<IconLruCache>(singletonCImpl, 8));
      this.appIconPipelineProvider = DoubleCheck.provider(new SwitchingProvider<AppIconPipeline>(singletonCImpl, 7));
      this.roomAppPreferencesRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RoomAppPreferencesRepository>(singletonCImpl, 9));
      this.launcherAppsAppCatalogProvider = DoubleCheck.provider(new SwitchingProvider<LauncherAppsAppCatalog>(singletonCImpl, 6));
      this.provideGestureBindingsDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<DataStore<Map<GestureTrigger, GestureAction>>>(singletonCImpl, 11));
      this.protoGestureBindingRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ProtoGestureBindingRepository>(singletonCImpl, 10));
      this.defaultGestureActionExecutorProvider = DoubleCheck.provider(new SwitchingProvider<DefaultGestureActionExecutor>(singletonCImpl, 12));
      this.roomNoteRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RoomNoteRepository>(singletonCImpl, 13));
      this.roomWidgetRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RoomWidgetRepository>(singletonCImpl, 14));
      this.androidWidgetHostControllerProvider = DoubleCheck.provider(new SwitchingProvider<AndroidWidgetHostController>(singletonCImpl, 15));
      this.jsonBackupRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<JsonBackupRepository>(singletonCImpl, 16));
    }

    @Override
    public void injectRotaryLauncherApp(RotaryLauncherApp rotaryLauncherApp) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.rotarylauncher.feature.home.DefaultHomeCoordinator
          return (T) new DefaultHomeCoordinator();

          case 1: // com.rotarylauncher.core.data.ProtoSettingsRepository
          return (T) new ProtoSettingsRepository(singletonCImpl.provideLauncherSettingsDataStoreProvider.get());

          case 2: // androidx.datastore.core.DataStore<com.rotarylauncher.core.model.LauncherSettings>
          return (T) CoreDataModule_Companion_ProvideLauncherSettingsDataStoreFactory.provideLauncherSettingsDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.rotarylauncher.feature.notepad.widgets.WidgetActivityResultBridge
          return (T) new WidgetActivityResultBridge();

          case 4: // com.rotarylauncher.core.data.RoomDialMappingRepository
          return (T) new RoomDialMappingRepository(singletonCImpl.dialMappingDao());

          case 5: // com.rotarylauncher.core.data.db.RotaryDatabase
          return (T) CoreDataModule_Companion_ProvideRotaryDatabaseFactory.provideRotaryDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 6: // com.rotarylauncher.core.apps.LauncherAppsAppCatalog
          return (T) new LauncherAppsAppCatalog(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.appIconPipelineProvider.get(), singletonCImpl.roomAppPreferencesRepositoryProvider.get(), singletonCImpl.protoSettingsRepositoryProvider.get());

          case 7: // com.rotarylauncher.core.apps.AppIconPipeline
          return (T) new AppIconPipeline(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.iconLruCacheProvider.get());

          case 8: // com.rotarylauncher.core.apps.IconLruCache
          return (T) new IconLruCache();

          case 9: // com.rotarylauncher.core.data.RoomAppPreferencesRepository
          return (T) new RoomAppPreferencesRepository(singletonCImpl.appPreferencesDao());

          case 10: // com.rotarylauncher.core.data.ProtoGestureBindingRepository
          return (T) new ProtoGestureBindingRepository(singletonCImpl.provideGestureBindingsDataStoreProvider.get());

          case 11: // androidx.datastore.core.DataStore<java.util.Map<com.rotarylauncher.core.model.GestureTrigger,com.rotarylauncher.core.model.GestureAction>>
          return (T) CoreDataModule_Companion_ProvideGestureBindingsDataStoreFactory.provideGestureBindingsDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 12: // com.rotarylauncher.feature.gestures.DefaultGestureActionExecutor
          return (T) new DefaultGestureActionExecutor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.launcherAppsAppCatalogProvider.get(), singletonCImpl.defaultHomeCoordinatorProvider.get());

          case 13: // com.rotarylauncher.core.data.RoomNoteRepository
          return (T) new RoomNoteRepository(singletonCImpl.noteDao());

          case 14: // com.rotarylauncher.core.data.RoomWidgetRepository
          return (T) new RoomWidgetRepository(singletonCImpl.widgetDao());

          case 15: // com.rotarylauncher.feature.notepad.widgets.AndroidWidgetHostController
          return (T) new AndroidWidgetHostController(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.widgetActivityResultBridgeProvider.get());

          case 16: // com.rotarylauncher.core.data.JsonBackupRepository
          return (T) new JsonBackupRepository(singletonCImpl.protoSettingsRepositoryProvider.get(), singletonCImpl.protoGestureBindingRepositoryProvider.get(), singletonCImpl.noteDao(), singletonCImpl.dialMappingDao(), singletonCImpl.appPreferencesDao(), singletonCImpl.widgetDao());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
