package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_clear_text
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_magnifying_glass
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_x
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape26dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
) {
    val c = LocalAppColors.current

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = placeholder },
        textStyle = BodyLargeMedium.copy(color = c.textPrimary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        singleLine = true,
        cursorBrush = SolidColor(c.primaryMain),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .appGlass(RoundedCornerShape26dp, blurRadius = 14.dp, hasShadow = false)
                    .padding(start = 16.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_magnifying_glass),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = c.primaryMain,
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(text = placeholder, color = c.textMuted, style = BodyLargeMedium)
                    }
                    innerTextField()
                }
                if (query.isNotEmpty()) {
                    AppIconButton(
                        icon = Res.drawable.ic_x,
                        contentDescription = stringResource(Res.string.action_clear_text),
                        onClick = { onQueryChange("") },
                        tint = c.textMuted,
                        iconSize = 18.dp,
                    )
                }
            }
        },
    )
}

@Composable
fun AppSearchStub(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val icon = painterResource(Res.drawable.ic_magnifying_glass)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .appGlass(RoundedCornerShape26dp, blurRadius = 14.dp, hasShadow = false)
            .onClick(shape = RoundedCornerShape26dp, action = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = label
            }
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.size(22.dp).drawIcon(icon) { c.primaryMain })
        Text(text = label, color = c.textMuted, style = BodyLarge)
    }
}

@Composable
private fun AppSearchFieldSamples() {
    AppSearchField(query = "", onQueryChange = {}, placeholder = "Tìm văn khấn, kinh")
    AppSearchField(query = "rằm", onQueryChange = {}, placeholder = "Tìm văn khấn, kinh")
    AppSearchStub(label = "Tìm kinh, chú", onClick = {})
}

@Preview(widthDp = 360)
@Composable
private fun AppSearchFieldPreview() {
    AppPreviewBox { AppSearchFieldSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppSearchFieldDarkPreview() {
    AppPreviewBox(isDark = true) { AppSearchFieldSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSearchFieldLargeFontPreview() {
    AppPreviewBox { AppSearchFieldSamples() }
}
