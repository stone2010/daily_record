package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun DiaryTheme(
    themeColor: String = "Indigo",
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val lightColorScheme = when (themeColor) {
        "Amber", "WarmAmber" -> lightColorScheme(
            primary = WarmAmberPrimary,
            onPrimary = Color.White,
            primaryContainer = WarmAmberContainer,
            onPrimaryContainer = WarmAmberOnContainer,
            secondary = WarmAmberSecondary,
            onSecondary = Color.White,
            secondaryContainer = WarmAmberContainer,
            onSecondaryContainer = WarmAmberOnContainer,
            background = WarmAmberBg,
            onBackground = Color(0xFF2C1A04),
            surface = WarmAmberSurface,
            onSurface = Color(0xFF2C1A04),
            surfaceVariant = Color(0xFFF7EED3),
            onSurfaceVariant = Color(0xFF6B4B1B),
            outlineVariant = Color(0xFFE8D7B5)
        )
        "Parchment", "古风墨香" -> lightColorScheme(
            primary = ParchmentPrimary,
            onPrimary = Color.White,
            primaryContainer = ParchmentContainer,
            onPrimaryContainer = ParchmentOnContainer,
            secondary = ParchmentSecondary,
            onSecondary = Color.White,
            secondaryContainer = ParchmentContainer,
            onSecondaryContainer = ParchmentOnContainer,
            background = ParchmentBg,
            onBackground = Color(0xFF2B1D0C),
            surface = ParchmentSurface,
            onSurface = Color(0xFF2B1D0C),
            surfaceVariant = Color(0xFFE8DDD0),
            onSurfaceVariant = Color(0xFF5C4731),
            outlineVariant = Color(0xFFD8C7B2)
        )
        "Cyberpunk", "赛博夜空" -> lightColorScheme(
            primary = Color(0xFF0077B6),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0F7FC),
            onPrimaryContainer = Color(0xFF002538),
            secondary = CyberSecondary,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF3E8FF),
            onSecondaryContainer = Color(0xFF3B0066),
            background = Color(0xFFF4F5FB),
            onBackground = Color(0xFF0D0C1D),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0D0C1D),
            surfaceVariant = Color(0xFFE9ECF8),
            onSurfaceVariant = Color(0xFF3D3B54),
            outlineVariant = Color(0xFFCFD3E8)
        )
        "Matcha", "Emerald", "清新抹茶" -> lightColorScheme(
            primary = MatchaPrimary,
            onPrimary = Color.White,
            primaryContainer = MatchaContainer,
            onPrimaryContainer = MatchaOnContainer,
            secondary = MatchaSecondary,
            onSecondary = Color.White,
            secondaryContainer = MatchaContainer,
            onSecondaryContainer = MatchaOnContainer,
            background = MatchaBg,
            onBackground = Color(0xFF0D2818),
            surface = MatchaSurface,
            onSurface = Color(0xFF0D2818),
            surfaceVariant = Color(0xFFD2E8D7),
            onSurfaceVariant = Color(0xFF234E35),
            outlineVariant = Color(0xFFBFDCC6)
        )
        "Rose", "MorandiPink", "莫兰迪柔粉" -> lightColorScheme(
            primary = MorandiPinkPrimary,
            onPrimary = Color.White,
            primaryContainer = MorandiPinkContainer,
            onPrimaryContainer = MorandiPinkOnContainer,
            secondary = MorandiPinkSecondary,
            onSecondary = Color.White,
            secondaryContainer = MorandiPinkContainer,
            onSecondaryContainer = MorandiPinkOnContainer,
            background = MorandiPinkBg,
            onBackground = Color(0xFF330F17),
            surface = MorandiPinkSurface,
            onSurface = Color(0xFF330F17),
            surfaceVariant = Color(0xFFEBD3D7),
            onSurfaceVariant = Color(0xFF5E2733),
            outlineVariant = Color(0xFFE0C1C7)
        )
        "Mono", "极简黑白" -> lightColorScheme(
            primary = MonoPrimary,
            onPrimary = Color.White,
            primaryContainer = MonoContainer,
            onPrimaryContainer = MonoOnContainer,
            secondary = MonoSecondary,
            onSecondary = Color.White,
            secondaryContainer = MonoContainer,
            onSecondaryContainer = MonoOnContainer,
            background = MonoBg,
            onBackground = Color(0xFF121212),
            surface = MonoSurface,
            onSurface = Color(0xFF121212),
            surfaceVariant = Color(0xFFEEEEEE),
            onSurfaceVariant = Color(0xFF424242),
            outlineVariant = Color(0xFFCCCCCC)
        )
        "Teal", "深海翠青" -> lightColorScheme(
            primary = GoogleTealPrimary,
            onPrimary = Color.White,
            primaryContainer = GoogleTealContainer,
            onPrimaryContainer = GoogleTealOnContainer,
            secondary = GoogleTealSecondary,
            onSecondary = Color.White,
            secondaryContainer = GoogleTealContainer,
            onSecondaryContainer = GoogleTealOnContainer,
            background = GoogleSurfaceLight,
            onBackground = GoogleTextPrimary,
            surface = GoogleSurfaceContainerLowest,
            onSurface = GoogleTextPrimary,
            surfaceVariant = GoogleSurfaceContainerLow,
            onSurfaceVariant = GoogleTextSecondary,
            outlineVariant = GoogleOutlineVariant
        )
        else -> lightColorScheme( // Indigo (Default)
            primary = GoogleBluePrimary,
            onPrimary = Color.White,
            primaryContainer = GoogleBlueContainer,
            onPrimaryContainer = GoogleBlueOnContainer,
            secondary = GoogleBlueSecondary,
            onSecondary = Color.White,
            secondaryContainer = GoogleBlueContainer,
            onSecondaryContainer = GoogleBlueOnContainer,
            background = GoogleSurfaceLight,
            onBackground = GoogleTextPrimary,
            surface = GoogleSurfaceContainerLowest,
            onSurface = GoogleTextPrimary,
            surfaceVariant = GoogleSurfaceContainerLow,
            onSurfaceVariant = GoogleTextSecondary,
            outlineVariant = GoogleOutlineVariant
        )
    }

    val darkColorScheme = if (themeColor == "Cyberpunk" || themeColor == "赛博夜空") {
        darkColorScheme(
            primary = CyberPrimary,
            onPrimary = Color.Black,
            primaryContainer = CyberContainer,
            onPrimaryContainer = Color(0xFFE0AFA0),
            secondary = CyberSecondary,
            onSecondary = Color.White,
            background = CyberBg,
            onBackground = Color(0xFFE2E2F5),
            surface = CyberSurface,
            onSurface = Color(0xFFE2E2F5),
            surfaceVariant = Color(0xFF21203B),
            onSurfaceVariant = Color(0xFFB0B0D0),
            outlineVariant = Color(0xFF38365C)
        )
    } else {
        val (primaryColor, secondaryColor) = when (themeColor) {
            "Teal", "深海翠青" -> GoogleTealPrimary to GoogleTealSecondary
            "Amber", "WarmAmber" -> WarmAmberPrimary to WarmAmberSecondary
            "Parchment" -> ParchmentPrimary to ParchmentSecondary
            "Matcha", "Emerald" -> MatchaPrimary to MatchaSecondary
            "Rose", "MorandiPink" -> MorandiPinkPrimary to MorandiPinkSecondary
            "Mono" -> MonoPrimary to MonoSecondary
            else -> GoogleBluePrimary to GoogleBlueSecondary
        }
        darkColorScheme(
            primary = secondaryColor,
            onPrimary = Color.Black,
            primaryContainer = primaryColor,
            onPrimaryContainer = Color.White,
            secondary = primaryColor,
            onSecondary = Color.White,
            background = Color(0xFF131314),
            onBackground = Color(0xFFE3E2E6),
            surface = Color(0xFF1E1F20),
            onSurface = Color(0xFFE3E2E6),
            surfaceVariant = Color(0xFF282A2C),
            onSurfaceVariant = Color(0xFFC4C7C5),
            outlineVariant = Color(0xFF444746)
        )
    }

    val colors = if (darkTheme) darkColorScheme else lightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}


