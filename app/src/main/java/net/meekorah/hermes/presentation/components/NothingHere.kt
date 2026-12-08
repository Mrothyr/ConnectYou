package net.meekorah.hermes.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.component.FormaEmptyState
import net.meekorah.hermes.R

@Composable
fun NothingHere(modifier: Modifier = Modifier) {
    FormaEmptyState(
        icon = Icons.Default.ImportContacts,
        title = stringResource(R.string.nothing_here),
        modifier = modifier
    )
}
