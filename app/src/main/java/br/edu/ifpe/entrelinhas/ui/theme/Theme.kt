package br.edu.ifpe.entrelinhas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = OnPrimaryWhite,
    secondary = RosaSuave,
    background = Color(0xFFFDFBFF),
    surface = Color(0xFFFDFBFF),
    onSurface = TextoEscuro,
    onSurfaceVariant = TextoSecundario,
    outlineVariant = ChipNeutroFundo,
    error = NegativoTexto,
    errorContainer = NegativoFundo
)

private val DarkColors = darkColorScheme(
    primary = PrimaryPurpleDark,
    onPrimary = Color.Black,
    secondary = RosaSuave,
    background = BackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = TextoSecundarioDark,
    outlineVariant = Color(0xFF333333),
    error = Color(0xFFCF6679),
    errorContainer = Color(0xFF4B0009)
)

@Composable
fun EntreLinhasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useClassicFont: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val typography = if (useClassicFont) ClassicTypography else Typography

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
