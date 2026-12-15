package com.avialert.di

import android.content.Context
import androidx.room.Room
import com.avialert.data.local.AppDatabase
import com.avialert.data.local.dao.AlertaDao
import com.avialert.data.local.dao.GalponDao
import com.avialert.data.local.dao.MedicionDao
import com.avialert.data.local.dao.RolDao
import com.avialert.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "avialert_p2.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()
    @Provides fun provideRolDao(db: AppDatabase): RolDao = db.rolDao()
    @Provides fun provideGalponDao(db: AppDatabase): GalponDao = db.galponDao()
    @Provides fun provideMedicionDao(db: AppDatabase): MedicionDao = db.medicionDao()
    @Provides fun provideAlertaDao(db: AppDatabase): AlertaDao = db.alertaDao()
}
