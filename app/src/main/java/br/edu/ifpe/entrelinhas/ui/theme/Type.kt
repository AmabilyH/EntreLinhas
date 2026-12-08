package br.edu.ifpe.entrelinhas.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R

val FonteCaligrafica = FontFamily(
    Font(R.font.greatvibes_regular)
)

val FonteClassica = FontFamily(
    Font(R.font.courgette_regular)
)

// Tipografia padrão do Material 3
val Typography = Typography()

// Typography customizada para o tema clássico/masculino
val ClassicTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp
    ),
    // Adicione outros estilos se necessário
)
