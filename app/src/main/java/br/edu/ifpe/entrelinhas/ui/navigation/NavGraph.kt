package br.edu.ifpe.entrelinhas.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.edu.ifpe.entrelinhas.data.repository.AuthRepository
import br.edu.ifpe.entrelinhas.ui.features.abertura.TelaAbertura
import br.edu.ifpe.entrelinhas.ui.features.estoque.TelaEstoque
import br.edu.ifpe.entrelinhas.ui.features.home.TelaPedidos
import br.edu.ifpe.entrelinhas.ui.features.login.TelaLogin
import br.edu.ifpe.entrelinhas.ui.features.produtos.TelaProdutos

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // Se este aparelho já tem uma conta logada, pula o login
    val jaLogada = remember { AuthRepository().usuarioAtual != null }

    NavHost(
        navController = navController,
        startDestination = if (jaLogada) NavTarget.Splash.route else NavTarget.Login.route
    ) {
        composable(NavTarget.Login.route) {
            TelaLogin(
                onLogado = {
                    navController.navigate(NavTarget.Splash.route) {
                        popUpTo(NavTarget.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavTarget.Splash.route) {
            TelaAbertura(navController = navController)
        }

        composable(NavTarget.Home.route) {
            TelaPedidos(navController = navController)
        }

        composable(NavTarget.Estoque.route) {
            TelaEstoque(navController = navController)
        }

        composable(NavTarget.Produtos.route) {
            TelaProdutos(navController = navController)
        }
    }
}