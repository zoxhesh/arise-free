package com.arisefree.di

import android.content.Context
import androidx.room.Room
import com.arisefree.data.db.AppDatabase
import com.arisefree.data.db.dao.*
import com.arisefree.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDataSeeder(
        exerciseRepository: ExerciseRepository,
        programRepository: ProgramRepository,
        workoutRepository: WorkoutRepository,
        profileRepository: ProfileRepository,
        trackingRepository: TrackingRepository
    ): DataSeeder = DataSeeder(
        exerciseRepository,
        programRepository,
        workoutRepository,
        profileRepository,
        trackingRepository
    )

    @Provides
    @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "arise_free_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideExerciseDao(database: AppDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    @Singleton
    fun provideWorkoutDao(database: AppDatabase): WorkoutDao = database.workoutDao()

    @Provides
    @Singleton
    fun provideProgramDao(database: AppDatabase): ProgramDao = database.programDao()

    @Provides
    @Singleton
    fun provideSessionDao(database: AppDatabase): SessionDao = database.sessionDao()

    @Provides
    @Singleton
    fun provideSetLogDao(database: AppDatabase): SetLogDao = database.setLogDao()

    @Provides
    @Singleton
    fun provideMeasurementDao(database: AppDatabase): MeasurementDao = database.measurementDao()

    @Provides
    @Singleton
    fun providePhotoDao(database: AppDatabase): PhotoDao = database.photoDao()

    @Provides
    @Singleton
    fun provideProfileDao(database: AppDatabase): ProfileDao = database.profileDao()

    @Provides
    @Singleton
    fun provideAchievementDao(database: AppDatabase): AchievementDao = database.achievementDao()

    @Provides
    @Singleton
    fun provideSettingsDao(database: AppDatabase): SettingsDao = database.settingsDao()

    @Provides
    @Singleton
    fun provideExerciseRepository(dao: ExerciseDao): ExerciseRepository = ExerciseRepository(dao)

    @Provides
    @Singleton
    fun provideWorkoutRepository(dao: WorkoutDao): WorkoutRepository = WorkoutRepository(dao)

    @Provides
    @Singleton
    fun provideProgramRepository(dao: ProgramDao): ProgramRepository = ProgramRepository(dao)

    @Provides
    @Singleton
    fun provideSessionRepository(dao: SessionDao): SessionRepository = SessionRepository(dao)

    @Provides
    @Singleton
    fun provideTrackingRepository(
        setLogDao: SetLogDao,
        measurementDao: MeasurementDao,
        photoDao: PhotoDao
    ): TrackingRepository = TrackingRepository(setLogDao, measurementDao, photoDao)

    @Provides
    @Singleton
    fun provideProfileRepository(
        profileDao: ProfileDao,
        achievementDao: AchievementDao,
        settingsDao: SettingsDao
    ): ProfileRepository = ProfileRepository(profileDao, achievementDao, settingsDao)
}