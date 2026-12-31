package com.example.hp.bmi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import com.example.hp.bmi.R
import com.example.hp.bmi.domain.BmiCategory

data class CategoryColors(
    val container: Color,
    val content: Color,
    val accent: Color,
)

@Composable
fun BmiCategory.label(): String = stringResource(
    when (this) {
        BmiCategory.UNDERWEIGHT -> R.string.category_underweight
        BmiCategory.NORMAL -> R.string.category_normal
        BmiCategory.OVERWEIGHT -> R.string.category_overweight
        BmiCategory.OBESE -> R.string.category_obese
    },
)

@Composable
fun BmiCategory.categoryColors(): CategoryColors {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    return when (this) {
        BmiCategory.UNDERWEIGHT -> if (isDark) {
            CategoryColors(
                container = Color(0xFF17375F),
                content = Color(0xFFC7DEFF),
                accent = Color(0xFF78AEFF),
            )
        } else {
            CategoryColors(
                container = Color(0xFFE7F0FF),
                content = Color(0xFF174E9E),
                accent = Color(0xFF1D5FBF),
            )
        }

        BmiCategory.NORMAL -> if (isDark) {
            CategoryColors(
                container = Color(0xFF163C28),
                content = Color(0xFFB7EAC7),
                accent = Color(0xFF57C47C),
            )
        } else {
            CategoryColors(
                container = Color(0xFFE2F4E8),
                content = Color(0xFF135D31),
                accent = Color(0xFF176B3A),
            )
        }

        BmiCategory.OVERWEIGHT -> if (isDark) {
            CategoryColors(
                container = Color(0xFF493311),
                content = Color(0xFFFFDCA1),
                accent = Color(0xFFF2B44D),
            )
        } else {
            CategoryColors(
                container = Color(0xFFFFF0D6),
                content = Color(0xFF7A4900),
                accent = Color(0xFF9A5B00),
            )
        }

        BmiCategory.OBESE -> if (isDark) {
            CategoryColors(
                container = Color(0xFF4A1D1A),
                content = Color(0xFFFFB4AB),
                accent = Color(0xFFFF8A80),
            )
        } else {
            CategoryColors(
                container = Color(0xFFFCE8E6),
                content = Color(0xFF8C1D18),
                accent = Color(0xFFB3261E),
            )
        }
    }
}
