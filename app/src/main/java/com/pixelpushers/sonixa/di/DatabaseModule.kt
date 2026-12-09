package com.pixelpushers.sonixa.di

import android.content.Context
import androidx.room.Room
import com.pixelpushers.sonixa.data.local.SonixaDatabase
import com.pixelpushers.sonixa.data.local.dao.LyricsDao
import com.pixelpushers.sonixa.data.local.dao.PlaylistDao
import com.pixelpushers.sonixa.data.local.dao.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE songs ADD COLUMN trackGain REAL NOT NULL DEFAULT 0.0")
            db.execSQL("ALTER TABLE songs ADD COLUMN albumGain REAL NOT NULL DEFAULT 0.0")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_title` ON `songs` (`title`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_artist` ON `songs` (`artist`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_album` ON `songs` (`album`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_folderPath` ON `songs` (`folderPath`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_isFavorite` ON `songs` (`isFavorite`)")
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SonixaDatabase {
        return Room.databaseBuilder(
            context,
            SonixaDatabase::class.java,
            "sonic_canvas.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    fun provideSongDao(database: SonixaDatabase): SongDao = database.songDao()

    @Provides
    fun providePlaylistDao(database: SonixaDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun provideLyricsDao(database: SonixaDatabase): LyricsDao = database.lyricsDao()
}
