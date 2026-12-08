package br.edu.ifpe.entrelinhas.ui.features.login

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifpe.entrelinhas.R
import coil.compose.AsyncImage

@Composable
fun DialogoConta(
    email: String?,
    onSair: () -> Unit,
    onFechar: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val prefs by viewModel.userPreferences.collectAsState()
    
    // Estados locais para garantir digitação fluida sem bugs de cursor
    var localAppName by remember { mutableStateOf(prefs.appName) }
    var localPrefix by remember { mutableStateOf(prefs.ownerPrefix) }
    var localOwnerName by remember { mutableStateOf(prefs.ownerName) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        viewModel.updateProfilePhoto(uri?.toString())
    }

    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = MaterialTheme.colorScheme.surface,
        confirmButton = {
            TextButton(onClick = {
                // Salva todas as alterações de uma vez ao fechar
                viewModel.updateAppName(localAppName)
                viewModel.updateOwnerPrefix(localPrefix)
                viewModel.updateOwnerName(localOwnerName)
                onFechar()
            }) { 
                Text(stringResource(R.string.fechar), color = MaterialTheme.colorScheme.primary) 
            }
        },
        dismissButton = {
            TextButton(onClick = onSair) { 
                Text(stringResource(R.string.conta_sair), color = MaterialTheme.colorScheme.error) 
            }
        },
        title = { 
            Text(
                stringResource(R.string.conta_titulo), 
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            ) 
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Foto de Perfil
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { launcher.launch("image/*") },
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
                            contentDescription = null,
                            modifier = Modifier.size(60.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White)
                    }
                }

                Text(
                    text = email ?: stringResource(R.string.conta_sem_email),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedTextField(
                    value = localAppName,
                    onValueChange = { localAppName = it },
                    label = { Text("Nome do Aplicativo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = localPrefix,
                        onValueChange = { localPrefix = it },
                        label = { Text("Prefixo") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = localOwnerName,
                        onValueChange = { localOwnerName = it },
                        label = { Text("Nome") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tema Escuro", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Mudar cores do app", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = prefs.useDarkTheme,
                        onCheckedChange = { viewModel.toggleDarkTheme(it) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fonte Clássica", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Visual mais sério/masculino", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = prefs.useClassicFont,
                        onCheckedChange = { viewModel.toggleClassicFont(it) }
                    )
                }
            }
        }
    )
}
