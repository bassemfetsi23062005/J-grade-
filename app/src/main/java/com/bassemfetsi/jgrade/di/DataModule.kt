package com.bassemfetsi.jgrade.di

import android.content.Context
import androidx.room.Room
import com.bassemfetsi.jgrade.data.AppDatabase
import com.bassemfetsi.jgrade.data.GradeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "jgrade.db").build()

    @Provides
    fun dao(db: AppDatabase): GradeDao = db.gradeDao()
}
