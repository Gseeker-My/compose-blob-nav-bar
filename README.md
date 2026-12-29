# Compose Blob Navigation Bar

An animated, pill-shaped bottom navigation bar for Compose Multiplatform. The selected item rises into a smooth blob indicator. The component reads colors from `MaterialTheme` and accepts your own labels, icons, and selected state.

## Demo

Copy [`BlobNavigationBarExample.kt`](src/commonMain/kotlin/dev/gseeker/blobnavbar/BlobNavigationBarExample.kt) into a Compose Multiplatform app to see a complete three-tab example. The example includes state management and switches the visible screen label and icon when a tab is selected.

A phone, narrow-screen, and tablet preview is included for `BlobNavigationBarExamplePreview`.

## Use it

Copy [`BlobNavigationBar.kt`](src/commonMain/kotlin/dev/gseeker/blobnavbar/BlobNavigationBar.kt) into your app's `commonMain` source set. Your app needs Compose Foundation, Material 3, and the Material icons you choose. With a Compose Multiplatform version catalog, these are typically provided by `compose.foundation`, `compose.material3`, and `compose.materialIconsExtended`.

Create items with a stable key, display label, and `ImageVector`, then keep the selected key in your app state:

```kotlin
private val navigationItems = listOf(
    BlobNavItem(key = "home", label = "Home", icon = Icons.Default.Home),
    BlobNavItem(key = "search", label = "Search", icon = Icons.Default.Search),
    BlobNavItem(key = "profile", label = "Profile", icon = Icons.Default.Person),
)

@Composable
fun AppNavigation() {
    var selectedKey by remember { mutableStateOf(navigationItems.first().key) }

    Column(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.weight(1f).fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val selectedItem = navigationItems.first { it.key == selectedKey }
            Text(selectedItem.label)
        }

        BlobNavigationBar(
            items = navigationItems,
            selectedKey = selectedKey,
            onItemSelected = { selectedKey = it },
        )
    }
}
```

Place the bar at the bottom of your screen, after the content area. It requires at least two items.

## API

```kotlin
data class BlobNavItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun BlobNavigationBar(
    items: List<BlobNavItem>,
    selectedKey: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxBarHeight: Dp = navBarHeight,
    maxItemWidth: Dp = 96.dp,
)
```

## Documentation

- [![Nav bar blob geometry](docs/preview.png)](https://gseeker-my.github.io/compose-blob-nav-bar/) - **[Launch Interactive Blob Geometry Tool](https://gseeker-my.github.io/compose-blob-nav-bar/)**
- ![App preview](docs/navbar-geometry.svg)

## Customize

The bar uses `MaterialTheme.colorScheme.primary` for the bar and indicator, `background` for the selected circle, and `primaryContainer` for inactive icons. Wrap your app in `MaterialTheme` to customize its appearance.

Adjust `navBarHeight` and `navBarPadding` in `BlobNavigationBar.kt`, or use `maxBarHeight` and `maxItemWidth` on `BlobNavigationBar`, to change the dimensions.

This component is adapted from the navigation bar in [Gseeker-My/Talosha](https://github.com/Gseeker-My/Talosha/blob/Master/composeApp/src/commonMain/kotlin/com/example/talosha/core/navigation/MainScreenNavBar.kt), with app-specific route, item, and theme dependencies removed.

## License

MIT. See [LICENSE](LICENSE).
