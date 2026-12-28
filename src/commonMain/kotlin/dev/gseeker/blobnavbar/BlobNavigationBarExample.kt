package dev.gseeker.blobnavbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

private val exampleItems = listOf(
    BlobNavItem("home", "Home", Icons.Default.Home),
    BlobNavItem("search", "Search", Icons.Default.Search),
    BlobNavItem("profile", "Profile", Icons.Default.Person)
)

@Composable
fun BlobNavigationBarExample() {
    var selectedKey by remember { mutableStateOf(exampleItems.first().key) }

    MaterialTheme {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Selected: $selectedKey")
            }
            BlobNavigationBar(
                items = exampleItems,
                selectedKey = selectedKey,
                onItemSelected = { selectedKey = it }
            )
        }
    }
}
