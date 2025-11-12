package com.example.playlistmaker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import com.example.playlistmaker.ui.theme.YSDisplay
import com.example.playlistmaker.ui.theme.YSRegular

class SearchActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlaylistMakerTheme {
                SearchScreen(
                    onBackClick = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun SearchScreen(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Назад",
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Поиск",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = YSDisplay,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SearchOblast()
    }
}

@Composable
fun SearchOblast() {
    var textSearch by remember { mutableStateOf("") }

    TextField(
        value = textSearch,
        onValueChange = { newValue ->
            textSearch = newValue
        },
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Поиск",
                fontFamily = YSRegular,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFAEAFB4)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Поиск",
                tint = Color(0xFFAEAFB4)
            )
        },
        trailingIcon = {
            if (textSearch.isNotEmpty()) {
                IconButton(
                    onClick = {
                        textSearch = ""
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Очистить поиск",
                        tint = Color(0xFFAEAFB4),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = Color(0xFFE6E8EB),
            focusedContainerColor = Color(0xFFE6E8EB),
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color(0xFFAEAFB4),
            cursorColor = Color(0xFF3772E7),
            unfocusedTextColor = Color.Black,
            focusedTextColor = Color.Black
        ),
        shape = RoundedCornerShape(12.dp)
    )
}