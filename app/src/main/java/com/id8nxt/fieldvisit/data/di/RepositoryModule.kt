package com.id8nxt.fieldvisit.data.di

import com.id8nxt.fieldvisit.data.remote.FakeVisitRemoteDataSource
import com.id8nxt.fieldvisit.data.remote.VisitRemoteDataSource
import com.id8nxt.fieldvisit.data.repository.VisitRepositoryImpl
import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindVisitRepository(impl: VisitRepositoryImpl): VisitRepository
    @Binds @Singleton abstract fun bindRemoteDataSource(impl: FakeVisitRemoteDataSource): VisitRemoteDataSource
}
