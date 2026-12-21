package net.thunderbird.feature.navigation.drawer.dropdown.ui.folder

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextLabelLarge
import net.thunderbird.components.ui.bolt.organism.drawer.NavigationDrawerItem
import net.thunderbird.feature.navigation.drawer.dropdown.R

private val GMAIL_CATEGORY_ITEMS = listOf(
    "promotions" to R.string.navigation_drawer_dropdown_category_promotions,
    "social" to R.string.navigation_drawer_dropdown_category_social,
    "updates" to R.string.navigation_drawer_dropdown_category_updates,
    "forums" to R.string.navigation_drawer_dropdown_category_forums,
)

@Composable
internal fun GmailCategoryItems(
    onCategoryClick: (category: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        for ((category, titleRes) in GMAIL_CATEGORY_ITEMS) {
            NavigationDrawerItem(
                label = {
                    TextLabelLarge(
                        text = stringResource(titleRes),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                },
                selected = false,
                onClick = { onCategoryClick(category) },
                modifier = Modifier.fillMaxWidth(),
                icon = { Icon(imageVector = Icons.Outlined.Folder) },
            )
        }
    }
}
