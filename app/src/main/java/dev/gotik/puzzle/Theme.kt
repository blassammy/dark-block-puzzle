package dev.gotik.puzzle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

class AppTheme(
    val name: String,
    val label: String,
    val emptyFill: Color,
    val pitDark: Color,
    val pitRight: Color,
    val pitBottom: Color,
    val pitEdge: Float,
    val stoneFill: Color,
    val stoneLeft: Color,
    val stoneTop: Color,
    val stoneShadow: Color,
    val bevel: Float,
    val frameColor: Color,
    val frameFill: Color,
    val frameWidth: Float,
    val ghostColor: Color,
    val bg: Color,
    val titleColor: Color,
    val starColor: Color,
    val subColor: Color,
    val labelColor: Color,
    val valueColor: Color,
    val overlayBg: Color,
    val trayPanel: Color,
    val trayBorder: Color
)

val GotikTheme = AppTheme(
    name = "Gotik",
    label = "GOTİK",
    emptyFill = Color(0xFF060606),
    pitDark = Color(0xFF000000),
    pitRight = Color(0xFF2E2E2E),
    pitBottom = Color(0xFF3A3A3A),
    pitEdge = 0.09f,
    stoneFill = Color(0xFF222222),
    stoneLeft = Color(0xFF323232),
    stoneTop = Color(0xFF3D3D3D),
    stoneShadow = Color(0xFF020202),
    bevel = 0.025f,
    frameColor = Color(0xFF4A4A4A),
    frameFill = Color.Transparent,
    frameWidth = 0.003f,
    ghostColor = Color(0xCC3A3A3A),
    bg = Color(0xFF050505),
    titleColor = Color(0xFFD6D6D6),
    starColor = Color(0xFF9A9A9A),
    subColor = Color(0xFF8E8E8E),
    labelColor = Color(0xFF8F8F8F),
    valueColor = Color(0xFFCECECE),
    overlayBg = Color(0xE6050505),
    trayPanel = Color.Transparent,
    trayBorder = Color.Transparent
)

val AhsapTheme = AppTheme(
    name = "Ahsap",
    label = "AHŞAP",
    emptyFill = Color(0xFF4A210C),
    pitDark = Color(0xFF3A1808),
    pitRight = Color(0xFF3A1808),
    pitBottom = Color(0xFF3A1808),
    pitEdge = 0.04f,
    stoneFill = Color(0xFFD9A566),
    stoneLeft = Color(0xFFEBC38A),
    stoneTop = Color(0xFFEBC38A),
    stoneShadow = Color(0xFFB27A3F),
    bevel = 0.12f,
    frameColor = Color(0xFFA8601E),
    frameFill = Color(0xFF3A1808),
    frameWidth = 0.025f,
    ghostColor = Color(0x99FBE9B0),
    bg = Color(0xFFE9BE85),
    titleColor = Color(0xFF4A210C),
    starColor = Color(0xFF7A4210),
    subColor = Color(0xFF7A4A22),
    labelColor = Color(0xFF7A4A22),
    valueColor = Color(0xFF4A210C),
    overlayBg = Color(0xE6E9BE85),
    trayPanel = Color(0xFF5A2A12),
    trayBorder = Color(0xFF3A1A0A)
)

fun themeByName(n: String): AppTheme = if (n == "Ahsap") AhsapTheme else GotikTheme

var CurrentTheme by mutableStateOf(GotikTheme)
