package dev.gseeker.blobnavbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private val exampleItems = listOf(
    BlobNavItem(key = "home", label = "Home", icon = Icons.Default.Home),
    BlobNavItem(key = "search", label = "Search", icon = Icons.Default.Search),
    BlobNavItem(key = "profile", label = "Profile", icon = Icons.Default.Person),
)

/**
 * Complete demo for [BlobNavigationBar].
 *
 * Copy this composable as a starting point for a Compose Multiplatform app.
 */
@Composable
fun BlobNavigationBarExample() {
    var selectedKey by remember { mutableStateOf(exampleItems.first().key) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val selectedItem = exampleItems.first { it.key == selectedKey }

                Icon(
                    imageVector = selectedItem.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp),
                )
                Text(
                    text = selectedItem.label,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }

            BlobNavigationBar(
                items = exampleItems,
                selectedKey = selectedKey,
                onItemSelected = { selectedKey = it },
            )
        }
    }
}

@Preview(name = "Narrow", widthDp = 320)
@Preview(name = "Phone", widthDp = 411)
@Preview(name = "Tablet", widthDp = 800)
@Composable
fun BlobNavigationBarExamplePreview() {
    MaterialTheme {
        BlobNavigationBarExample()
    }
}
