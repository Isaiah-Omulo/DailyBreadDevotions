package com.nyandori.dailybreaddevotions.features.explore

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nyandori.dailybreaddevotions.core.data.model.BibleViewModel
import com.nyandori.dailybreaddevotions.core.data.model.entities.bible.VerseEntity
import com.nyandori.dailybreaddevotions.core.data.repository.BibleRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReaderScreen(viewModel: BibleViewModel) {
    val chapterContent by viewModel.chapterContent.collectAsState()
    val title by viewModel.currentChapterTitle.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(title) })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(
                items = chapterContent,
                // Key is crucial for performance and state preservation
                key = { content ->
                    when (content) {
                        is BibleRepository.ChapterContent.Heading -> "heading_${content.entity.id}"
                        is BibleRepository.ChapterContent.Verse -> "verse_${content.entity.id}"
                    }
                }
            ) { content ->
                // This 'when' statement displays the correct composable for each item type
                when (content) {
                    is BibleRepository.ChapterContent.Heading -> HeadingItem(text = content.entity.text)
                    is BibleRepository.ChapterContent.Verse -> VerseItem(verse = content.entity)
                }
            }
        }
    }
}

@Composable
fun VerseItem(verse: VerseEntity) {
    Text(
        modifier = Modifier.padding(bottom = 8.dp),
        text = buildAnnotatedString {
            withStyle(
                style = SpanStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            ) {
                append("${verse.verse} ")
            }
            withStyle(
                style = SpanStyle(
                    fontSize = 16.sp,

                )
            ) {
                append(verse.text)
            }
        }
    )
}

@Composable
fun HeadingItem(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
    )
}