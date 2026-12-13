package com.vijay.rickmorty.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vijay.rickmorty.R
import com.vijay.rickmorty.domain.model.CharacterStatus
import com.vijay.rickmorty.ui.theme.StatusAlive
import com.vijay.rickmorty.ui.theme.StatusDead
import com.vijay.rickmorty.ui.theme.StatusUnknown

/** "● Alive · Human". The dot color comes from the theme's semantic status colors. */
@Composable
fun StatusLabel(status: CharacterStatus, species: String, modifier: Modifier = Modifier) {
    val (color, labelRes) = when (status) {
        CharacterStatus.ALIVE -> StatusAlive to R.string.status_alive
        CharacterStatus.DEAD -> StatusDead to R.string.status_dead
        CharacterStatus.UNKNOWN -> StatusUnknown to R.string.status_unknown
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color = color, shape = CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "${stringResource(labelRes)} · $species",
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
