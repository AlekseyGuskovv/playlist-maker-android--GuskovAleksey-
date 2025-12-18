package com.example.playlistmaker.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.example.playlistmaker.R

@Composable
fun SearchScreen(
    modifier: Modifier,
    viewModel: SearchViewModel,
    onTrackClick: (Long) -> Unit
) {
    val screenState by viewModel.searchScreenState.collectAsState()
    val history by viewModel.history.collectAsState()

    var text by remember { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current

    fun runSearch(query: String) {
        val q = query.trim()
        if (q.isEmpty()) return
        keyboard?.hide()
        viewModel.search(q)
    }

    Column(
        modifier = Modifier
            .padding(top = 48.dp, start = 16.dp, end = 16.dp)
            .fillMaxWidth()
    ) {

        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                // ❗️Не запускаем поиск на каждый ввод.
                // Если очистили поле — сбрасываем состояние.
                if (text.isBlank()) {
                    viewModel.reset()
                }
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.search_txt),
                    color = Color(0xFFAEAFB4)
                )
            },
            leadingIcon = {
                IconButton(onClick = { runSearch(text) }) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_icon)
                    )
                }
            },
            trailingIcon = {
                if (text.isNotEmpty()) {
                    androidx.compose.material3.Icon(
                        modifier = Modifier.clickable {
                            text = ""
                            viewModel.reset()
                            keyboard?.hide()
                        },
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(R.string.search_clear)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { runSearch(text) }
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // ✅ Если поле пустое — показываем историю (если она есть)
        if (text.isBlank() && history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "История поиска",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF9E9E9E)
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = modifier.fillMaxSize()) {
                items(history) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                text = item
                                runSearch(item)
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // ✅ ИКОНКА ИСТОРИИ (15x15)
                        Image(
                            painter = painterResource(id = R.drawable.history), // твоя иконка
                            contentDescription = "History",
                            modifier = Modifier.size(15.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = item,
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp)
                }
            }

            return
        }

        when (screenState) {
            is SearchState.Initial -> {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.search_initial))
                }
            }

            is SearchState.Searching -> {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is SearchState.Success -> {
                val tracks = (screenState as SearchState.Success).list
                LazyColumn(modifier = modifier.fillMaxSize()) {
                    items(tracks.size) { index ->
                        TrackListItem(
                            track = tracks[index],
                            onClick = { onTrackClick(tracks[index].id) },
                            onLongClick = null
                        )
                        HorizontalDivider(thickness = 0.5.dp)
                    }
                }
            }

            is SearchState.NothingFound -> {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(top = 102.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.not_search),
                            contentDescription = stringResource(R.string.nothing_found),
                            modifier = Modifier.size(120.dp)
                        )

                        Text(
                            text = stringResource(R.string.nothing_found),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            modifier = Modifier.padding(top = 20.dp)
                        )
                    }
                }
            }

            is SearchState.Fail -> {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(top = 102.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.searcherror),
                            contentDescription = stringResource(R.string.search_error),
                            modifier = Modifier.size(120.dp)
                        )

                        Text(
                            text = stringResource(R.string.connection_error),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            modifier = Modifier.padding(top = 20.dp)
                        )

                        Text(
                            text = stringResource(R.string.connection_error2),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 25.dp)
                        )

                        Button(
                            onClick = { viewModel.retry() },
                            modifier = Modifier.padding(top = 24.dp)
                        ) {
                            Text(text = stringResource(R.string.refresh))
                        }
                    }
                }
            }
        }
    }
}
