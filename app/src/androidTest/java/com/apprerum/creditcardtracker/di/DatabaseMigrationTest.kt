package com.apprerum.creditcardtracker.di

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SmallTest
import com.apprerum.creditcardtracker.data.local.AppDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
@SmallTest
class DatabaseMigrationTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val databaseName = "migration-test.db"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migratesVersion2DatabaseToVersion4() {
        createVersion2Database(context.getDatabasePath(databaseName))

        val roomDatabase = Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .addMigrations(*DatabaseModule.ALL_MIGRATIONS)
            .build()
        try {
            val sqliteDb = roomDatabase.openHelper.writableDatabase

            assertTrue(tableExists(sqliteDb.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'initial_sync_sms'")))

            sqliteDb.query("PRAGMA table_info(`statements`)").use { cursor ->
                assertTrue(cursor.hasColumn("statementDate"))
            }

            sqliteDb.query(
                """
                SELECT uniqueKey, statementDate
                FROM statements
                ORDER BY uniqueKey
                """.trimIndent()
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("card_primary_1712275200000", cursor.getString(0))
                assertEquals(1712275200000L - TWENTY_DAYS_MILLIS, cursor.getLong(1))

                assertTrue(cursor.moveToNext())
                assertEquals("card_placeholder_PLACEHOLDER", cursor.getString(0))
                assertEquals(1710000000000L, cursor.getLong(1))
            }
        } finally {
            roomDatabase.close()
        }
    }

    private fun createVersion2Database(databaseFile: File) {
        databaseFile.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { db ->
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `banks` (
                    `name` TEXT NOT NULL,
                    `logoPath` TEXT,
                    `createdAt` INTEGER NOT NULL,
                    `modifiedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`name`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `cards` (
                    `uniqueKey` TEXT NOT NULL,
                    `bankName` TEXT NOT NULL,
                    `last4Digits` TEXT NOT NULL,
                    `cardName` TEXT,
                    `createdAt` INTEGER NOT NULL,
                    `modifiedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`uniqueKey`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `statements` (
                    `uniqueKey` TEXT NOT NULL,
                    `cardUniqueKey` TEXT NOT NULL,
                    `dueDate` INTEGER NOT NULL,
                    `totalAmountDue` REAL NOT NULL,
                    `minimumAmountDue` REAL,
                    `paidAmount` REAL NOT NULL,
                    `isPaid` INTEGER NOT NULL,
                    `smsBody` TEXT,
                    `createdAt` INTEGER NOT NULL,
                    `modifiedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`uniqueKey`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `payments` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `statementKey` TEXT NOT NULL,
                    `amount` REAL NOT NULL,
                    `paymentDate` INTEGER NOT NULL,
                    `smsBody` TEXT,
                    `isDismissed` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sms` (
                    `uniqueKey` TEXT NOT NULL,
                    `address` TEXT NOT NULL,
                    `body` TEXT NOT NULL,
                    `date` INTEGER NOT NULL,
                    `statementKey` TEXT,
                    `createdAt` INTEGER NOT NULL,
                    `modifiedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`uniqueKey`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `statements` (
                    `uniqueKey`,
                    `cardUniqueKey`,
                    `dueDate`,
                    `totalAmountDue`,
                    `minimumAmountDue`,
                    `paidAmount`,
                    `isPaid`,
                    `smsBody`,
                    `createdAt`,
                    `modifiedAt`
                ) VALUES (
                    'card_primary_1712275200000',
                    'card_primary',
                    1712275200000,
                    1200.0,
                    200.0,
                    0.0,
                    0,
                    'statement sms',
                    1709000000000,
                    1709000000000
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `statements` (
                    `uniqueKey`,
                    `cardUniqueKey`,
                    `dueDate`,
                    `totalAmountDue`,
                    `minimumAmountDue`,
                    `paidAmount`,
                    `isPaid`,
                    `smsBody`,
                    `createdAt`,
                    `modifiedAt`
                ) VALUES (
                    'card_placeholder_PLACEHOLDER',
                    'card_placeholder',
                    0,
                    300.0,
                    NULL,
                    0.0,
                    0,
                    'placeholder sms',
                    1710000000000,
                    1710000000000
                )
                """.trimIndent()
            )
            db.version = 2
        }
    }

    private fun tableExists(cursor: Cursor): Boolean = cursor.use { it.moveToFirst() }

    private fun Cursor.hasColumn(columnName: String): Boolean {
        while (moveToNext()) {
            if (getString(getColumnIndexOrThrow("name")) == columnName) {
                return true
            }
        }
        return false
    }

    companion object {
        private const val TWENTY_DAYS_MILLIS = 20L * 24 * 60 * 60 * 1000
    }
}
