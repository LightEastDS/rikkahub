package me.rerere.rikkahub.data.files

import kotlinx.coroutines.test.runTest
import me.rerere.ai.ui.UIMessagePart
import me.rerere.rikkahub.data.model.ChatDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.uuid.Uuid

class ChatDraftStoreTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `save load discard and clearAll manage drafts and owned files`() = runTest {
        val deletedUrls = mutableListOf<String>()
        val dir = tempFolder.newFolder("chat_drafts")
        val store = ChatDraftStore.createForTesting(dir = dir, onDeleteFiles = { deletedUrls.addAll(it) })

        val id1 = Uuid.random()
        val id2 = Uuid.random()
        val draft1 = ChatDraft(
            text = "hello draft",
            parts = listOf(UIMessagePart.Image("file:///tmp/a.png")),
        )
        val draft2 = ChatDraft(
            text = "second draft",
            parts = listOf(UIMessagePart.Image("file:///tmp/b.png")),
        )

        store.save(id1, draft1)
        store.save(id2, draft2)

        assertEquals(draft1, store.load(id1))
        assertEquals(draft2, store.load(id2))

        store.discard(id1)
        assertNull(store.load(id1))
        assertEquals(listOf("file:///tmp/a.png"), deletedUrls)

        store.clearAll()
        assertNull(store.load(id2))
        assertEquals(listOf("file:///tmp/a.png", "file:///tmp/b.png"), deletedUrls)
    }

    @Test
    fun `saving empty draft deletes file`() = runTest {
        val dir = tempFolder.newFolder("chat_drafts_empty")
        val store = ChatDraftStore.createForTesting(dir = dir)
        val id = Uuid.random()

        store.save(id, ChatDraft(text = "non-empty"))
        assertEquals("non-empty", store.load(id)?.text)

        store.save(id, ChatDraft())
        assertNull(store.load(id))
    }
}
