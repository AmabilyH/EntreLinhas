package br.edu.ifpe.entrelinhas.ui.features.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.ui.theme.FonteCaligrafica
import br.edu.ifpe.entrelinhas.ui.theme.FonteClassica
import br.edu.ifpe.entrelinhas.ui.theme.FundoAbertura
import br.edu.ifpe.entrelinhas.ui.theme.FundoAberturaDark
import br.edu.ifpe.entrelinhas.ui.theme.NegativoFundo
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.OnPrimaryWhite
import br.edu.ifpe.entrelinhas.ui.theme.RoxoProfundo
import coil.compose.AsyncImage

@Composable
fun TelaLogin(
    onLogado: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val logado by viewModel.logado.collectAsState()
    val carregando by viewModel.carregando.collectAsState()
    val erro by viewModel.erro.collectAsState()
    val prefs by settingsViewModel.userPreferences.collectAsState()
    val contexto = LocalContext.current

    LaunchedEffect(logado) {
        if (logado) onLogado()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (prefs.useDarkTheme) FundoAberturaDark else FundoAbertura)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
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
                    contentDescription = stringResource(R.string.icone_descricao),
                    modifier = Modifier.size(80.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = prefs.appName,
            fontFamily = if (prefs.useClassicFont) FonteClassica else FonteCaligrafica,
            fontSize = 48.sp,
            color = OnPrimaryWhite
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.login_explicacao),
            fontSize = 15.sp,
            color = OnPrimaryWhite.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { viewModel.entrar(contexto) },
            enabled = !carregando,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = RoxoProfundo,
                disabledContainerColor = Color.White.copy(alpha = 0.6f),
                disabledContentColor = RoxoProfundo
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = stringResource(if (carregando) R.string.login_carregando else R.string.login_botao),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (erro) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.login_erro),
                fontSize = 13.sp,
                color = NegativoTexto,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(NegativoFundo)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}
