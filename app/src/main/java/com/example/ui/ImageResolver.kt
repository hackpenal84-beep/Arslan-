package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

@DrawableRes
fun resolveLocalDrawableRes(imageKey: String): Int {
    return when (imageKey) {
        "res:img_hero_flagship" -> R.drawable.img_hero_flagship_1798638667995
        "res:img_hero_fashion" -> R.drawable.img_hero_fashion_1798638668958
        "res:img_prod_electronics" -> R.drawable.img_prod_electronics_1798638668788
        "res:img_prod_fashion" -> R.drawable.img_prod_fashion_1798638668862
        "res:img_prod_home_beauty" -> R.drawable.img_prod_home_beauty_1798638668958
        "res:img_p_phone" -> R.drawable.img_p_phone
        "res:img_p_headphones" -> R.drawable.img_p_headphones
        "res:img_p_laptop" -> R.drawable.img_p_laptop
        "res:img_p_earbuds" -> R.drawable.img_p_earbuds
        "res:img_p_watch" -> R.drawable.img_p_watch
        "res:img_p_shoes" -> R.drawable.img_p_shoes
        "res:img_p_sunglasses" -> R.drawable.img_p_sunglasses
        "res:img_p_scarf" -> R.drawable.img_p_scarf
        "res:img_p_serum" -> R.drawable.img_p_serum
        "res:img_p_espresso" -> R.drawable.img_p_espresso
        "res:img_p_diffuser" -> R.drawable.img_p_diffuser
        "res:ic_arl_mart_logo" -> R.drawable.ic_arl_mart_icon_1798638667712
        else -> R.drawable.img_prod_electronics_1798638668788
    }
}

val presetImageOptions = listOf(
    "Smartphone" to "res:img_p_phone",
    "Headphones" to "res:img_p_headphones",
    "Laptop" to "res:img_p_laptop",
    "Earbuds" to "res:img_p_earbuds",
    "Watch" to "res:img_p_watch",
    "Shoes" to "res:img_p_shoes",
    "Sunglasses" to "res:img_p_sunglasses",
    "Silk Scarf" to "res:img_p_scarf",
    "Skincare Serum" to "res:img_p_serum",
    "Espresso Maker" to "res:img_p_espresso",
    "Aroma Diffuser" to "res:img_p_diffuser",
    "Tech Hero" to "res:img_hero_flagship",
    "Fashion Hero" to "res:img_hero_fashion",
    "Home Hero" to "res:img_prod_home_beauty"
)

@Composable
fun ArlImage(
    imageKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val isLocal = imageKey.startsWith("res:")
    val model: Any = when {
        isLocal -> resolveLocalDrawableRes(imageKey)
        imageKey.startsWith("file://") || imageKey.startsWith("content://") -> Uri.parse(imageKey)
        imageKey.startsWith("http://") || imageKey.startsWith("https://") -> imageKey
        else -> R.drawable.img_prod_electronics_1798638668788
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resolveLocalDrawableRes(if (isLocal) imageKey else "res:img_p_phone"))
    } else null

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter ?: painterResource(R.drawable.img_prod_electronics_1798638668788),
        contentScale = contentScale,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

fun openExternalAffiliateUrl(context: Context, rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    val safeUrl = if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
        trimmed
    } else {
        "https://$trimmed"
    }
    val uri = runCatching { Uri.parse(safeUrl) }.getOrNull() ?: return false
    val scheme = uri.scheme?.lowercase() ?: return false
    if (scheme != "http" && scheme != "https") return false
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
