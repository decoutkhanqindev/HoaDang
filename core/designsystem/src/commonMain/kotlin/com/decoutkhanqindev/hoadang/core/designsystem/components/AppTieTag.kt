package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bodhi
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppTieTag(
    icon: DrawableResource,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .onClick { onClick() }
            .semantics { role = Role.Button }
            .appGlass(RoundedCornerShape16dp)
            .padding(start = 6.dp, top = 12.dp, end = 6.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = text,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
            style = BodyMediumBold,
        )
    }
}

@Composable
private fun AppTieTagSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppTieTag(icon = Res.drawable.hd_mo, text = "Gõ mõ", onClick = {}, modifier = Modifier.weight(1f))
        AppTieTag(icon = Res.drawable.hd_sutra, text = "Tụng kinh", onClick = {}, modifier = Modifier.weight(1f))
        AppTieTag(icon = Res.drawable.hd_bodhi, text = "Thiền", onClick = {}, modifier = Modifier.weight(1f))
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppTieTagPreview() {
    AppPreviewBox { AppTieTagSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppTieTagLargeFontPreview() {
    AppPreviewBox { AppTieTagSamples() }
}
