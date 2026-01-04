package com.placards.android

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.placards.android.ui.placard.Placard
import com.placards.android.ui.theme.PlacardsTheme
import com.placards.android.viewmodel.PlacardViewModel
import com.placards.domain.SampleData
import com.placards.mvi.PlacardContract.Effect

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlacardsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PlacardScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacardScreen() {
    val context = LocalContext.current

    // List of item IDs to display
    val itemIds = remember {
        listOf(
            SampleData.sampleItems[0].id,  // Vintage Coffee Table
            SampleData.sampleItems[1].id,  // KitchenAid Stand Mixer
            SampleData.sampleItems[2].id,  // Samsung 55" Smart TV
            SampleData.sampleItems[3].id   // Vintage Record Player
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Placards") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(itemIds, key = { it }) { itemId ->
                PlacardItem(
                    itemId = itemId,
                    onShowToast = { message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun PlacardItem(
    itemId: String,
    onShowToast: (String) -> Unit
) {
    val viewModel: PlacardViewModel = viewModel(
        key = itemId,
        factory = PlacardViewModel.Factory(itemId)
    )
    val state by viewModel.state.collectAsState()

    // Handle side effects
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is Effect.NavigateToContact -> {
                    onShowToast("Contact seller: ${effect.sellerId}")
                }
                is Effect.ShareItem -> {
                    onShowToast("Share: ${effect.item.title}")
                }
                is Effect.ShowError -> {
                    onShowToast(effect.message)
                }
                is Effect.FavoriteAdded -> {
                    onShowToast("Added to favorites")
                }
                is Effect.FavoriteRemoved -> {
                    onShowToast("Removed from favorites")
                }
            }
        }
    }

    Placard(
        state = state,
        onIntent = viewModel::processIntent
    )
}
