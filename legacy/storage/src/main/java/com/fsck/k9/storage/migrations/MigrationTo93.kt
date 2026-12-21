package com.fsck.k9.storage.migrations

import android.database.sqlite.SQLiteDatabase

/**
 * Adds the `category` column (Gmail category: primary, promotions, social, ...) to the `messages` table.
 */
internal class MigrationTo93(private val db: SQLiteDatabase) {
    fun addCategoryColumn() {
        db.execSQL("ALTER TABLE messages ADD COLUMN category TEXT DEFAULT 'primary'")
    }
}
