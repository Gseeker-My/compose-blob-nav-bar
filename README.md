# Compose Blob Navigation Bar

An animated, pill-shaped bottom navigation bar for Compose Multiplatform. The selected item rises into a smooth blob indicator; the component reads colors from `MaterialTheme` and uses your own labels, icons, and navigation state.

## Use it

Copy [`BlobNavigationBar.kt`](src/commonMain/kotlin/dev/gseeker/blobnavbar/BlobNavigationBar.kt) into your app's `commonMain` source set. Your app needs Compose Foundation, Material 3, and the Material icons you choose. With a Compose Multiplatform version catalog, these are typically provided by `compose.foundation`, `compose.material3`, and `compose.materialIconsExtended`.

Create items with a stable key, display label, and `ImageVector`, then keep the selected key in your app's state:

```kotlin
private val navigationItems = listOf(
    BlobNavItem("home", "Home", Icons.Default.Home),
    BlobNavItem("search", "Search", Icons.Default.Search),
    BlobNavItem("profile", "Profile", Icons.Default.Person)
)

@Composable
fun AppNavigation() {
    var selectedKey by remember { mutableStateOf("home") }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            // Show the screen for selectedKey here.
        }
        BlobNavigationBar(
            items = navigationItems,
            selectedKey = selectedKey,
            onItemSelected = { selectedKey = it }
        )
    }
}
```

See [`BlobNavigationBarExample.kt`](src/commonMain/kotlin/dev/gseeker/blobnavbar/BlobNavigationBarExample.kt) for a complete minimal example. Put the bar at the bottom of your screen; it accounts for safe drawing insets itself.

## Documentation

- [![Nav bar blob geometry](docs/preview.png)](https://gseeker-my.github.io/compose-blob-nav-bar/)

**[Launch Interactive Blob Geometry Tool](https://gseeker-my.github.io/compose-blob-nav-bar/)**

- ![App Preview](docs/navbar-geometry.svg)

## Customize

The bar uses `MaterialTheme.colorScheme.primary` for the bar and indicator, `background` for the selected circle, and `primaryContainer` for inactive icons. Wrap your app in `MaterialTheme` to customize its appearance. Adjust `navBarHeight` and `navBarPadding` in the source to change the overall dimensions.

This component is adapted from the navigation bar in [Gseeker-My/Talosha](https://github.com/Gseeker-My/Talosha/blob/Master/composeApp/src/commonMain/kotlin/com/example/talosha/core/navigation/MainScreenNavBar.kt), with the app-specific route, item, and theme dependencies removed.

## License

MIT. See [LICENSE](LICENSE).
