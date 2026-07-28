package com.gerson.appahorrape.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.gerson.appahorrape.R

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    contentDescription: String? = "AhorraPe"
) {
    Image(
        painter = painterResource(id = R.drawable.logo_ahorrape_horizontal),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        alignment = Alignment.CenterStart,
        modifier = modifier
    )
}
