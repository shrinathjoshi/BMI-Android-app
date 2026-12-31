package com.example.hp.bmi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hp.bmi.R
import com.example.hp.bmi.domain.BmiCategory
import com.example.hp.bmi.ui.theme.categoryColors
import com.example.hp.bmi.ui.theme.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button),
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
    )
}

@Composable
fun CategoryBadge(
    category: BmiCategory,
    modifier: Modifier = Modifier,
) {
    val colors = category.categoryColors()

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = colors.container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(colors.accent, CircleShape),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = category.label(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.content,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun BmiRangeBar(
    bmi: Double,
    modifier: Modifier = Modifier,
) {
    val categories = BmiCategory.entries
    val colors = categories.map { it.categoryColors() }
    val ringColor = MaterialTheme.colorScheme.surface
    val markerColor = MaterialTheme.colorScheme.onSurface
    val rangeDescription = stringResource(R.string.result_range_description)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics { contentDescription = rangeDescription },
    ) {
        val minBmi = 15.0
        val maxBmi = 35.0
        val trackHeight = 8.dp.toPx()
        val centerY = size.height / 2f
        val trackTop = centerY - trackHeight / 2f
        val cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)

        val trackPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = trackTop,
                    right = size.width,
                    bottom = centerY + trackHeight / 2f,
                    cornerRadius = cornerRadius,
                ),
            )
        }

        val boundaries = listOf(15.0 to 18.5, 18.5 to 25.0, 25.0 to 30.0, 30.0 to 35.0)

        clipPath(trackPath) {
            var x = 0f
            boundaries.forEachIndexed { index, (start, end) ->
                val segmentWidth = size.width * ((end - start) / (maxBmi - minBmi)).toFloat()
                drawRect(
                    color = colors[index].accent,
                    topLeft = Offset(x, trackTop),
                    size = Size(segmentWidth, trackHeight),
                )
                x += segmentWidth
            }
        }

        val clampedBmi = bmi.coerceIn(minBmi, maxBmi)
        val markerX = size.width * ((clampedBmi - minBmi) / (maxBmi - minBmi)).toFloat()

        drawCircle(
            color = ringColor,
            radius = 9.dp.toPx(),
            center = Offset(markerX, centerY),
        )
        drawCircle(
            color = markerColor,
            radius = 5.5.dp.toPx(),
            center = Offset(markerX, centerY),
        )
    }
}

@Composable
fun RangeLabels(
    activeCategory: BmiCategory? = null,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(
        BmiCategory.UNDERWEIGHT to R.string.result_range_underweight,
        BmiCategory.NORMAL to R.string.result_range_normal,
        BmiCategory.OVERWEIGHT to R.string.result_range_overweight,
        BmiCategory.OBESE to R.string.result_range_obese,
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labels.forEach { (category, labelRes) ->
            val isActive = category == activeCategory
            Text(
                text = stringResource(labelRes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) {
                    category.categoryColors().content
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
            )
        }
    }
}
