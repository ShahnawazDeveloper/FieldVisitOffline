package com.id8nxt.fieldvisit.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [VisitEntity::class], version = 2, exportSchema = false)
abstract class VisitDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val columns = mutableSetOf<String>()
                db.query("PRAGMA table_info(visits)").use { cursor ->
                    val nameColumn = cursor.getColumnIndex("name")
                    while (cursor.moveToNext()) columns += cursor.getString(nameColumn)
                }

                if ("synced" in columns) {
                    db.execSQL("""
                        CREATE TABLE visits_new (
                            id TEXT NOT NULL,
                            shopName TEXT NOT NULL,
                            outcome TEXT NOT NULL,
                            note TEXT NOT NULL,
                            createdAt INTEGER NOT NULL,
                            syncStatus TEXT NOT NULL,
                            photoUri TEXT,
                            PRIMARY KEY(id)
                        )
                    """.trimIndent())
                    db.execSQL("""
                        INSERT INTO visits_new (id, shopName, outcome, note, createdAt, syncStatus, photoUri)
                        SELECT id, shopName, outcome, note, createdAt,
                            CASE WHEN synced = 1 THEN 'SYNCED' ELSE 'PENDING' END, NULL
                        FROM visits
                    """.trimIndent())
                    db.execSQL("DROP TABLE visits")
                    db.execSQL("ALTER TABLE visits_new RENAME TO visits")
                } else if ("photoUri" !in columns) {
                    db.execSQL("ALTER TABLE visits ADD COLUMN photoUri TEXT")
                }
            }
        }
    }
}
