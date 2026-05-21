package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StreetwearProduct
import com.example.ui.theme.*
import kotlin.math.roundToInt

// --- Streetwear Premium Header ---
@Composable
fun StreetwearHeader(
    title: String,
    subtitle: String? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title.uppercase(),
                color = Color.White,
                fontSize = 24.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = AcidGreen,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
        if (trailingIcon != null) {
            IconButton(
                onClick = onTrailingClick,
                modifier = Modifier
                    .border(1.dp, MidnightSleek, CircleShape)
                    .background(DarkCharcoal, CircleShape)
                    .testTag("header_action_button")
            ) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = "Header Action",
                    tint = AcidGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// --- Dynamic Matching Streetwear Product Card ---
@Composable
fun StreetwearCard(
    product: StreetwearProduct,
    onClick: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(product.gradientStart.toLong(16)),
            Color(product.gradientEnd.toLong(16))
        ),
        start = Offset(0f, 0f),
        end = Offset(300f, 400f)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .border(1.dp, MidnightSleek, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            // Visual Image Frame with Personalization Match Tag
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(gradient)
            ) {
                // Interactive Match Indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        .border(1.dp, AcidGreen, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${product.score}% MATCH",
                        color = AcidGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Visual Representation Graphic (Streetwear Vector Shape)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = product.imagePlaceholderText,
                        fontSize = 58.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "#${product.category.uppercase()}",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Info Area
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${product.price.toInt()}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    
                    // Small category pill
                    Box(
                        modifier = Modifier
                            .background(MidnightSleek, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = product.fit,
                            color = MutedGrey,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- High-Fashion Slide-to-Buy checkout slider ---
@Composable
fun SlideToBuy(
    onSlideComplete: () -> Unit
) {
    val width = 280.dp
    val boxHeight = 56.dp
    var dragAmount by remember { mutableStateOf(0f) }
    val dragLimit = 200f // Swipe limit

    Box(
        modifier = Modifier
            .width(width)
            .height(boxHeight)
            .clip(RoundedCornerShape(28.dp))
            .background(MidnightSleek)
            .border(1.dp, AcidGreen, RoundedCornerShape(28.dp))
            .padding(4.dp)
            .testTag("slide_checkout_slider")
    ) {
        // Background textual hint
        Text(
            text = "SLIDE TO CHECKOUT >>",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.align(Alignment.Center)
        )

        // Sliding knob
        Box(
            modifier = Modifier
                .offset { IntOffset(dragAmount.roundToInt(), 0) }
                .size(48.dp)
                .clip(CircleShape)
                .background(AcidGreen)
                .clickable { }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragAmount >= dragLimit) {
                                dragAmount = dragLimit
                                onSlideComplete()
                            } else {
                                dragAmount = 0f
                            }
                        },
                        onHorizontalDrag = { change, dragAmountDelta ->
                            change.consume()
                            dragAmount = (dragAmount + dragAmountDelta).coerceIn(0f, dragLimit)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = "Slide Knob",
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// --- Visual Category Filter Chips ---
@Composable
fun StreetwearCategories(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) AcidGreen else DarkCharcoal)
                        .border(1.dp, if (isSelected) AcidGreen else MidnightSleek, RoundedCornerShape(8.dp))
                        .clickable { onCategorySelected(cat) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("category_chip_$cat")
                ) {
                    Text(
                        text = cat.uppercase(),
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

// --- Visual Search presets selection ---
@Composable
fun VisualPresetCard(
    name: String,
    imageDesc: String,
    emoji: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .padding(6.dp)
            .border(1.dp, MidnightSleek, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("visual_preset_$name"),
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                name,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                imageDesc,
                color = MutedGrey,
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- Admin Analytic Badge ---
@Composable
fun AdminStatBadge(title: String, value: String, isAccent: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(DarkCharcoal)
            .border(1.dp, if (isAccent) AcidGreen else MidnightSleek, RoundedCornerShape(10.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                color = if (isAccent) AcidGreen else Color.White,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black
            )
        }
    }
}
