package com.fsck.k9.storage.messages

import android.database.sqlite.SQLiteDatabase
import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import com.fsck.k9.storage.RobolectricTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class UpdateMessageOperationsTest : RobolectricTest() {
    private lateinit var sqliteDatabase: SQLiteDatabase
    private lateinit var updateMessageOperations: UpdateMessageOperations

    @Before
    fun setUp() {
        sqliteDatabase = createDatabase()
        val lockableDatabase = createLockableDatabaseMock(sqliteDatabase)
        updateMessageOperations = UpdateMessageOperations(lockableDatabase)
    }

    @After
    fun tearDown() {
        sqliteDatabase.close()
    }

    @Test
    fun `mark message as new`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1", newMessage = false)

        updateMessageOperations.setNewMessageState(folderId = 1, messageServerId = "uid1", newMessage = true)

        val messages = sqliteDatabase.readMessages()
        assertThat(messages).hasSize(1)

        val message = messages.first()
        assertThat(message.newMessage).isEqualTo(1)
    }

    @Test
    fun `mark message as not new`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1", newMessage = true)

        updateMessageOperations.setNewMessageState(folderId = 1, messageServerId = "uid1", newMessage = false)

        val messages = sqliteDatabase.readMessages()
        assertThat(messages).hasSize(1)

        val message = messages.first()
        assertThat(message.newMessage).isEqualTo(0)
    }

    @Test
    fun `clear new message state`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1", newMessage = true)
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1", newMessage = false)

        updateMessageOperations.clearNewMessageState()

        val messages = sqliteDatabase.readMessages()
        assertThat(messages).hasSize(2)

        for (message in messages) {
            assertThat(message.newMessage).isEqualTo(0)
        }
    }

    @Test
    fun `new messages are in the primary category by default`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1")

        assertThat(readCategory(folderId = 1, uid = "uid1")).isEqualTo("primary")
    }

    @Test
    fun `set message categories`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1")
        sqliteDatabase.createMessage(folderId = 1, uid = "uid2")
        sqliteDatabase.createMessage(folderId = 1, uid = "uid3")

        updateMessageOperations.setMessageCategories(
            folderId = 1,
            categories = mapOf("uid1" to "promotions", "uid2" to "social"),
        )

        assertThat(readCategory(folderId = 1, uid = "uid1")).isEqualTo("promotions")
        assertThat(readCategory(folderId = 1, uid = "uid2")).isEqualTo("social")
        assertThat(readCategory(folderId = 1, uid = "uid3")).isEqualTo("primary")
    }

    @Test
    fun `set message categories only affects the given folder`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1")
        sqliteDatabase.createMessage(folderId = 2, uid = "uid1")

        updateMessageOperations.setMessageCategories(folderId = 1, categories = mapOf("uid1" to "updates"))

        assertThat(readCategory(folderId = 1, uid = "uid1")).isEqualTo("updates")
        assertThat(readCategory(folderId = 2, uid = "uid1")).isEqualTo("primary")
    }

    @Test
    fun `set message categories can move a message back to primary`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1")
        updateMessageOperations.setMessageCategories(folderId = 1, categories = mapOf("uid1" to "forums"))

        updateMessageOperations.setMessageCategories(folderId = 1, categories = mapOf("uid1" to "primary"))

        assertThat(readCategory(folderId = 1, uid = "uid1")).isEqualTo("primary")
    }

    @Test
    fun `unknown categories are ignored`() {
        sqliteDatabase.createMessage(folderId = 1, uid = "uid1")

        updateMessageOperations.setMessageCategories(
            folderId = 1,
            categories = mapOf("uid1" to "x'; DROP TABLE messages; --"),
        )

        assertThat(readCategory(folderId = 1, uid = "uid1")).isEqualTo("primary")
    }

    private fun readCategory(folderId: Long, uid: String): String? {
        val cursor = sqliteDatabase.rawQuery(
            "SELECT category FROM messages WHERE folder_id = ? AND uid = ?",
            arrayOf(folderId.toString(), uid),
        )
        return cursor.use { if (it.moveToFirst()) it.getString(0) else null }
    }
}
