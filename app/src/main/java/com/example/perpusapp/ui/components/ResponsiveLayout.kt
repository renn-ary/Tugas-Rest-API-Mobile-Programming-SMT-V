package com.example.perpusapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ResponsiveLayout(
    modifier: Modifier = Modifier,
    mobile: @Composable () -> Unit,
    desktop: (@Composable () -> Unit)? = null
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        if (maxWidth >= 768.dp && desktop != null) {
            desktop()
        } else {
            mobile()
        }
    }
}

@Composable
fun ContentMaxWidth(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (maxWidth > 900.dp) {
                        Modifier.fillMaxWidth(0.85f)
                    } else {
                        Modifier.fillMaxWidth()
                    }
                )
        ) {
            content()
        }
    }
}