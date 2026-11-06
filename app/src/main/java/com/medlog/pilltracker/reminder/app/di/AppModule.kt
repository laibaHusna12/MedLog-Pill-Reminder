package com.medlog.pilltracker.reminder.app.di

import android.content.Context
import androidx.room.Room
import com.medlog.pilltracker.reminder.app.data.AppDatabase
import com.medlog.pilltracker.reminder.app.data.dao.DoseLogDao
import com.medlog.pilltracker.reminder.app.data.dao.MedicationDao
import com.medlog.pilltracker.reminder.app.data.dao.ProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "medlog_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideMedicationDao(db: AppDatabase): MedicationDao = db.medicationDao()

    @Provides
    fun provideDoseLogDao(db: AppDatabase): DoseLogDao = db.doseLogDao()
}
