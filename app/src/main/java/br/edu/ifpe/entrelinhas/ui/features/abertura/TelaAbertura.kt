package br.edu.ifpe.entrelinhas.ui.features.abertura

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.ui.features.login.SettingsViewModel
import br.edu.ifpe.entrelinhas.ui.navigation.NavTarget
import br.edu.ifpe.entrelinhas.ui.theme.*
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun TelaAbertura(
    navController: NavController,
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val prefs by settingsViewModel.userPreferences.collectAsState()
    val frases = stringArrayResource(R.array.frases_abertura)
    val frase = remember { frases.random() }

    LaunchedEffect(Unit) {
        delay(2500)
        navController.navigate(NavTarget.Home.route) {
            popUpTo(NavTarget.Splash.route) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (prefs.useDarkTheme) FundoAberturaDark else FundoAbertura)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Box(
            modifier = Modifier
                .size(200.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(48.dp),
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary
                )
                .clip(RoundedCornerShape(48.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            if (prefs.profilePhotoUri != null) {
                AsyncImage(
                    model = prefs.profilePhotoUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.icone_entrelinhas),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Olá ${prefs.ownerName}!",
            fontFamily = if (prefs.useClassicFont) FonteClassica else FonteCaligrafica,
            fontSize = 64.sp,
            color = OnPrimaryWhite,
            textAlign = TextAlign.Center,
            lineHeight = 70.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = frase,
            fontSize = 18.sp,
            color = if (prefs.useDarkTheme) OnPrimaryWhite.copy(alpha = 0.8f) else RoxoProfundo.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        PontinhosCarregando()

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
private fun PontinhosCarregando() {
    val transicao = rememberInfiniteTransition(label = "pontinhos")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) { indice ->
            val alfa by transicao.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(indice * 200)
                ),
                label = "ponto$indice"
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .alpha(alfa)
                    .background(OnPrimaryWhite, CircleShape)
            )
        }
    }
}
