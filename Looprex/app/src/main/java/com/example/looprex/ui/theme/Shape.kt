package com.example.looprex.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    // Extra Small: Chips, badges pequeños
    extraSmall = RoundedCornerShape(4.dp),

    // Small: Botones pequeños, tags
    small = RoundedCornerShape(8.dp),

    // Medium: Cards de productos, botones principales
    medium = RoundedCornerShape(12.dp),

    // Large: Dialogs, bottom sheets
    large = RoundedCornerShape(16.dp),

    // Extra Large: Modales, pantallas completas
    extraLarge = RoundedCornerShape(24.dp)
)

// ============================================
// SHAPES PERSONALIZADAS (E-COMMERCE)
// ============================================

// Para cards de productos (suaves, modernos)
val ProductCardShape = RoundedCornerShape(16.dp)

// Para imágenes de productos (más redondeadas)
val ProductImageShape = RoundedCornerShape(12.dp)

// Para botones principales (CTA)
val ButtonShape = RoundedCornerShape(12.dp)

// Para botones secundarios (más suaves)
val ButtonSecondaryShape = RoundedCornerShape(20.dp)

// Para inputs/textfields
val TextFieldShape = RoundedCornerShape(12.dp)

// Para searchbar (muy redondeado)
val SearchBarShape = RoundedCornerShape(24.dp)

// Para badges (ofertas, nuevo, etc.)
val BadgeShape = RoundedCornerShape(6.dp)

// Para chips de filtros
val ChipShape = RoundedCornerShape(20.dp)

// Para bottom navigation bar
val BottomNavShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = 0.dp,
    bottomEnd = 0.dp
)

// Para dialogs y modales
val DialogShape = RoundedCornerShape(20.dp)

// Para bottom sheets
val BottomSheetShape = RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomStart = 0.dp,
    bottomEnd = 0.dp
)

// Para elementos circulares (avatares, iconos)
val CircleShape = RoundedCornerShape(50)

// Para elementos completamente cuadrados (sin redondeo)
val RectangleShape = RoundedCornerShape(0.dp)

// Para cards con solo esquinas superiores redondeadas
val TopRoundedShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = 0.dp,
    bottomEnd = 0.dp
)

// Para cards con solo esquinas inferiores redondeadas
val BottomRoundedShape = RoundedCornerShape(
    topStart = 0.dp,
    topEnd = 0.dp,
    bottomStart = 16.dp,
    bottomEnd = 16.dp
)

// Para categorías destacadas (muy suaves)
val CategoryCardShape = RoundedCornerShape(20.dp)

// Para banners o carousels
val BannerShape = RoundedCornerShape(16.dp)

// Para floating action buttons
val FABShape = RoundedCornerShape(16.dp)

// Para toast/snackbar personalizados
val SnackbarShape = RoundedCornerShape(12.dp)

// ============================================
// SHAPES POR TAMAÑO (ALTERNATIVA)
// ============================================

object AppShapes {
    // Extra pequeño (4dp)
    val extraSmall = RoundedCornerShape(4.dp)

    // Pequeño (8dp)
    val small = RoundedCornerShape(8.dp)

    // Medio (12dp)
    val medium = RoundedCornerShape(12.dp)

    // Grande (16dp)
    val large = RoundedCornerShape(16.dp)

    // Extra grande (24dp)
    val extraLarge = RoundedCornerShape(24.dp)

    // Círculo completo
    val circle = RoundedCornerShape(50)

    // Sin bordes
    val rectangle = RoundedCornerShape(0.dp)
}

// ============================================
// SHAPES ASIMÉTRICAS (DISEÑOS MODERNOS)
// ============================================

// Card con esquina superior derecha más redondeada
val AsymmetricCardShape = RoundedCornerShape(
    topStart = 8.dp,
    topEnd = 24.dp,
    bottomStart = 8.dp,
    bottomEnd = 8.dp
)

// Para diseños creativos (esquina única destacada)
val CreativeShape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = 4.dp,
    bottomStart = 4.dp,
    bottomEnd = 24.dp
)