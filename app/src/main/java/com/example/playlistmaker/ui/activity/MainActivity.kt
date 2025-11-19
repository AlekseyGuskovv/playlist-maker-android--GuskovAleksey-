package com.example.playlistmaker.ui.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import com.example.playlistmaker.ui.theme.YSDisplay
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.ui.theme.YSRegular


enum class Navigate {
    MAIN,
    SEARCH,
    SETTINGS
}

@Composable
fun PlaylistHost(navController: NavHostController) {
    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.getViewModelFactory()
    )
    val navigateSEARCH: () -> Unit = {
        navController.navigate(Navigate.SEARCH.name)
    }

    val navigateSETTINGS: () -> Unit = {
        navController.navigate(Navigate.SETTINGS.name)
    }

    val navigateMAIN: () -> Unit = {
        navController.navigateUp()
    }

    NavHost(
        navController = navController,
        startDestination = Navigate.MAIN.name
    ) {
        composable(Navigate.MAIN.name) {
            MainScreen(
                search = navigateSEARCH,
                settings = navigateSETTINGS
            )
        }

        composable(Navigate.SEARCH.name) {
            SearchScreen(
                viewModel = searchViewModel,
                modifier = Modifier
            )
        }

        composable(Navigate.SETTINGS.name) {
            SettingsScreen(
                onBackClick = navigateMAIN
            )
        }
    }
}
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlaylistMakerTheme {
                val navController = rememberNavController()
                PlaylistHost(navController = navController)
            }
        }
    }
}

@Composable
fun MainScreen(
    search: () -> Unit,
    settings: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3772E7))
    ) {
        Text(
            text = "Playlist maker",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = YSDisplay,
            modifier = Modifier
                .padding(top = 30.dp, start = 20.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp, horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .width(328.dp)
                        .clickable {
                            search()
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        painter = painterResource(id = R.drawable.search),
                        contentDescription = stringResource(R.string.search_txt),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.search_txt),
                        color = Color.Black,
                        fontSize = 22.sp,
                        fontFamily = YSDisplay,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.vector),
                        contentDescription = stringResource(R.string.next),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .width(328.dp)
                        .clickable {},
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        painter = painterResource(id = R.drawable.playlist),
                        contentDescription = stringResource(R.string.playlists),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.playlists),
                        color = Color.Black,
                        fontSize = 22.sp,
                        fontFamily = YSDisplay,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.vector),
                        contentDescription = stringResource(R.string.next),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .width(328.dp)
                        .clickable {},
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        painter = painterResource(id = R.drawable.like),
                        contentDescription = stringResource(R.string.favorite),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.favorite),
                        color = Color.Black,
                        fontSize = 22.sp,
                        fontFamily = YSDisplay,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.vector),
                        contentDescription = stringResource(R.string.next),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .width(328.dp)
                        .clickable {
                            settings()
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        painter = painterResource(id = R.drawable.settings),
                        contentDescription = stringResource(R.string.settings),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.settings),
                        color = Color.Black,
                        fontSize = 22.sp,
                        fontFamily = YSDisplay,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.vector),
                        contentDescription = stringResource(R.string.next),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current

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
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = stringResource(R.string.settings),
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = YSDisplay,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.dark_theme),
                    fontSize = 16.sp,
                    fontFamily = YSRegular,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Switch(
                    checked = false,
                    enabled = true,
                    onCheckedChange = {}
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        share(context)
                    }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.share_app),
                    fontSize = 16.sp,
                    fontFamily = YSRegular,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Icon(
                    painter = painterResource(id = R.drawable.share),
                    contentDescription = stringResource(R.string.share_app),
                    tint = Color(0xFFAEAFB4),
                    modifier = Modifier.size(20.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        contact(context)
                    }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.contact_developers),
                    fontSize = 16.sp,
                    fontFamily = YSRegular,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Icon(
                    painter = painterResource(id = R.drawable.support),
                    contentDescription = stringResource(R.string.contact_developers),
                    tint = Color(0xFFAEAFB4),
                    modifier = Modifier.size(20.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        openUA(context)
                    }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.user_agreement),
                    fontSize = 16.sp,
                    fontFamily = YSRegular,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Icon(
                    painter = painterResource(id = R.drawable.strelkavpravo),
                    contentDescription = stringResource(R.string.user_agreement),
                    tint = Color(0xFFAEAFB4),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
private fun share(context: Context) {
    val shareInt = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_text))
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_app))
    }
    context.startActivity(Intent.createChooser(shareInt, context.getString(R.string.share_app)))
}

private fun contact(context: Context) {
    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:${context.getString(R.string.developer_email)}".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf(context.getString(R.string.developer_email)))
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.emailS))
        putExtra(Intent.EXTRA_TEXT, context.getString(R.string.emailB))
    }
    if (emailIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(Intent.createChooser(emailIntent, context.getString(R.string.contact_developers)))
    } else {
        Toast.makeText(context,context.getString(R.string.error_no_gmail) , Toast.LENGTH_LONG).show()
    }
}

private fun openUA(context: Context) {
    val agreementInt = Intent(Intent.ACTION_VIEW).apply {
        data = context.getString(R.string.urlPracticum).toUri()
    }
    context.startActivity(Intent.createChooser(agreementInt, context.getString(R.string.user_agreement)))
}