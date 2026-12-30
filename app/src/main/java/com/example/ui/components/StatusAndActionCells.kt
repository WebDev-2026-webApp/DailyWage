package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalSheetPalette

@Composable
fun EditingBanner(
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.rateTwoBg)
            .border(1.2.dp, palette.rateTwoBorder, RoundedCornerShape(10.dp))
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = palette.rateTwoFg,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.editing_banner_title),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.rateTwoFg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = onCancelEdit,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("cancel_edit_button"),
        ) {
            Text(
                text = stringResource(R.string.action_cancel_edit),
                style = MaterialTheme.typography.labelLarge,
                color = palette.rateTwoFg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun PaidStatusChip(
    isPaid: Boolean,
    entryLabel: String,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    val desc = stringResource(R.string.toggle_paid_desc, entryLabel)
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(999.dp),
        color = if (isPaid) MaterialTheme.colorScheme.primaryContainer else palette.rateTwoBg,
        border = BorderStroke(
            1.dp,
            if (isPaid) MaterialTheme.colorScheme.primary else palette.rateTwoBorder,
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = desc }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                contentDescription = null,
                tint = if (isPaid) MaterialTheme.colorScheme.primary else palette.rateTwoFg,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(if (isPaid) R.string.status_paid else R.string.status_pending),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isPaid) MaterialTheme.colorScheme.onPrimaryContainer else palette.rateTwoFg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RepeatIconButton(
    entryLabel: String,
    onClick: () -> Unit,
    testTag: String,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = stringResource(R.string.duplicate_entry_desc, entryLabel),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}
