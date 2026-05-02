package com.campus2career.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ==============================================
// Campus2Career — Shape System
// Matches border-radius tokens from globals.css
// ==============================================

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // radius-sm: 0.25rem
    small = RoundedCornerShape(8.dp),        // radius-md: 0.5rem / rounded-lg
    medium = RoundedCornerShape(12.dp),      // radius-lg: 0.75rem / rounded-xl
    large = RoundedCornerShape(16.dp),       // radius-xl: 1rem
    extraLarge = RoundedCornerShape(24.dp),  // radius-2xl: 1.5rem / rounded-[2rem]
)

// Custom shapes used throughout the app
val CardShape = RoundedCornerShape(24.dp)        // rounded-[2rem] = 32dp ~ used for cards
val LargeCardShape = RoundedCornerShape(32.dp)   // rounded-[2rem]
val ExtraLargeCardShape = RoundedCornerShape(40.dp) // rounded-[2.5rem]
val BottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val PillShape = RoundedCornerShape(percent = 50)  // rounded-full
val ChipShape = RoundedCornerShape(percent = 50)   // rounded-full for chips/badges
val InputShape = RoundedCornerShape(16.dp)         // rounded-2xl for inputs
val ButtonShape = RoundedCornerShape(percent = 50) // rounded-full for buttons
