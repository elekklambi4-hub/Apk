package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("4shaedes", appName)
  }

  @Test
  fun `verify default design preferences`() {
    val prefs = com.example.data.preferences.UserDesignPreferences()
    org.junit.Assert.assertEquals(0.35f, prefs.mainVerticalBias, 0.01f)
    org.junit.Assert.assertEquals(0.30f, prefs.mainDimming, 0.01f)
    org.junit.Assert.assertEquals(0.65f, prefs.cardGlassOpacity, 0.01f)
    org.junit.Assert.assertFalse(prefs.stealthPrivacyMode)
    org.junit.Assert.assertTrue(prefs.useCardBackgroundImage)
  }

  @Test
  fun `encode and decode note image paths`() {
    val paths = listOf("/data/user/0/app/files/note_images/a.jpg", "/data/user/0/app/files/note_images/b.png")
    val encoded = com.example.data.media.NoteMediaHelper.encodeImagePaths(paths)
    val decoded = com.example.data.media.NoteMediaHelper.decodeImagePaths(encoded)
    assertEquals(paths, decoded)
    assertEquals(emptyList<String>(), com.example.data.media.NoteMediaHelper.decodeImagePaths(""))
  }

  @Test
  fun `copy note text places formatted content in clipboard`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val copied = com.example.data.media.NoteMediaHelper.copyNoteTextToClipboard(
      context = context,
      title = "Judul Uji",
      content = "Isi catatan uji"
    )
    org.junit.Assert.assertTrue(copied)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
    assertEquals("Judul Uji\n\nIsi catatan uji", clipText)
  }

  @Test
  fun `encode and decode up to 10 media blocks with text below each image`() {
    val blocks = (1..12).map { index ->
      com.example.data.media.NoteMediaBlock(
        id = "block_$index",
        imagePath = "/data/user/0/app/files/note_images/img_$index.jpg",
        text = "Teks di bawah gambar $index"
      )
    }
    val encoded = com.example.data.media.NoteMediaHelper.encodeMediaBlocks(blocks)
    val decoded = com.example.data.media.NoteMediaHelper.decodeMediaBlocks(
      contentBlocksRaw = encoded,
      legacyContent = "",
      legacyImagePathsRaw = ""
    )
    assertEquals(10, decoded.size)
    assertEquals("Teks di bawah gambar 1", decoded.first().text)
    assertEquals("Teks di bawah gambar 10", decoded.last().text)
  }

  @Test
  fun `copy selected text places blocked text in clipboard`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val copied = com.example.data.media.NoteMediaHelper.copySelectedTextToClipboard(
      context = context,
      selectedText = "Teks diblok"
    )
    org.junit.Assert.assertTrue(copied)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
    assertEquals("Teks diblok", clipText)
  }
}
