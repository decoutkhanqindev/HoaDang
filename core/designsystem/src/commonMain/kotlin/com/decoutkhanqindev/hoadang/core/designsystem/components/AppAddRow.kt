package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_plus
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppAddRow(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .onClick(action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            Spacer(
                modifier = Modifier
                    .size(20.dp)
                    .drawIcon(painterResource(Res.drawable.ic_plus)) { c.primaryMain },
            )
        }
        BasicText(text = text, color = { c.primaryMain }, style = BodyMediumBold)
    }
}

@Composable
private fun AppAddRowSamples() {
    AppGlass(shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            AppCheckRow(text = "Hương, hoa, đèn nến", isChecked = false, onCheckedChange = {})
            AppAddRow(text = "Thêm món", onClick = {})
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppAddRowPreview() {
    AppPreviewBox { AppAddRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppAddRowLargeFontPreview() {
    AppPreviewBox { AppAddRowSamples() }
}
