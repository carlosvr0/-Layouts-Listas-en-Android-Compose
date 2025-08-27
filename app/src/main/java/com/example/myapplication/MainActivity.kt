package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.api.KtorApiClient
import com.example.myapplication.model.User
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ListItem
import coil3.compose.AsyncImage
import android.net.Uri
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.platform.LocalContext



import kotlinx.serialization.Serializable



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NavigationStack()
                }
            }
        }
    }
}

// NAVEGATION -----------------------------------------

sealed class Screen(val route: String) {
    object Main: Screen("main_screen")
    object Detail: Screen("detail_screen")
}

@Composable
fun NavigationStack() {
    val navController = rememberNavController()
    var users by remember { mutableStateOf(listOf<User>()) }

    // consulta al API de usuarios una sola vez
    LaunchedEffect(Unit) {
        users = KtorApiClient().getUsers().users
    }

    // estructura de navegación
    NavHost( navController = navController, startDestination = Screen.Main.route) {

        composable(route = Screen.Main.route) {  // Pantalla de lista
            MainScreen(users = users) { user ->
                navController.navigate(
                    route = Screen.Detail.route + "?userId=${user.id}"
                )
            }
        }

        // Pantalla de detalle
        composable(
            route = Screen.Detail.route + "?userId={userId}",
            arguments = listOf(
                navArgument(name = "userId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull()
            val user = users.find { it.id == userId }
            if (user != null) {
                UserDetailScreen(user = user)
            }
        }
    }
}


// Composable para crear el header de la lista
@Composable
fun Header (users: List<User>) {
    Text(
        text = "Total de usuarios: ${users.size}",
        modifier = Modifier
            .fillMaxWidth().padding(16.dp).statusBarsPadding(),
        style = MaterialTheme.typography.headlineSmall
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    users: List<User>,
    onUserClick: (User) -> Unit
) {
    LazyColumn {
        stickyHeader {
            Surface(color = MaterialTheme.colorScheme.primary) {
                Text(
                    text = "Total usuarios: ${users.size}",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
        items(users, key = { it.id }) { u ->
            ListItem(
                leadingContent = {
                    AsyncImage(
                        model = u.image,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                },
                headlineContent = { Text("${u.firstName} ${u.lastName}") },
                supportingContent = { Text(u.company.name) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUserClick(u) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
            Divider()
        }
    }
}


@Composable
fun UserDetailScreen(user: User) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AsyncImage(
            model = user.image,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(220.dp)
        )

        Text(
            text = "${user.firstName} ${user.lastName}",
            style = MaterialTheme.typography.titleLarge
        )
        Text("Empresa: ${user.company.name}")
        Text("Teléfono: ${user.phone}")
        Text("Email: ${user.email}")
        Text("Edad: ${user.age}  •  Género: ${user.gender}")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { dialPhoneNumber(context, user.phone) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Llamar")
        }
    }
}

fun dialPhoneNumber(context: android.content.Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:$phoneNumber")
    }
    context.startActivity(intent)
}

