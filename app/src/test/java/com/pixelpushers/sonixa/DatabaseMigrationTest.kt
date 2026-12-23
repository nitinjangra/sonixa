package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.di.DatabaseModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class DatabaseMigrationTest {

    @Test
    fun testMigration1To2Definition() {
        val migration = DatabaseModule.MIGRATION_1_2
        assertEquals(1, migration.startVersion)
        assertEquals(2, migration.endVersion)
        assertNotNull(migration)
    }

    @Test
    fun testMigration2To3Definition() {
        val migration = DatabaseModule.MIGRATION_2_3
        assertEquals(2, migration.startVersion)
        assertEquals(3, migration.endVersion)
        assertNotNull(migration)
    }

    @Test
    fun testSequentialMigrationChainOrder() {
        val migrations = listOf(DatabaseModule.MIGRATION_1_2, DatabaseModule.MIGRATION_2_3)
        assertEquals(2, migrations.size)
        assertEquals(1, migrations[0].startVersion)
        assertEquals(2, migrations[0].endVersion)
        assertEquals(2, migrations[1].startVersion)
        assertEquals(3, migrations[1].endVersion)
    }
}
