package com.rotarylauncher.core.apps

import com.rotarylauncher.core.model.AppCatalog
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreAppsModule {
    @Binds
    abstract fun bindAppCatalog(impl: LauncherAppsAppCatalog): AppCatalog
}
