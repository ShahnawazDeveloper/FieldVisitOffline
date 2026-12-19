package com.id8nxt.fieldvisit.di

import android.content.Context
import androidx.room.Room
import com.id8nxt.fieldvisit.data.local.VisitDao
import com.id8nxt.fieldvisit.data.local.VisitDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VisitDatabase =
        Room.databaseBuilder(context, VisitDatabase::class.java, "field-visits.db")
            .addMigrations(VisitDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideVisitDao(database: VisitDatabase): VisitDao = database.visitDao()
}
