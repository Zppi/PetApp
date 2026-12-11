package com.example.api.ui.navigation

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.api.PetApp
import com.example.api.data.AuthEvents
import com.example.api.ui.screens.auth.LoginScreen
import com.example.api.ui.screens.auth.RegisterScreen
import com.example.api.ui.screens.auth.SplashScreen
import com.example.api.ui.screens.owners.OwnerDetailScreen
import com.example.api.ui.screens.owners.OwnersScreen
import com.example.api.ui.screens.pets.CreatePetScreen
import com.example.api.ui.screens.pets.EditPetScreen
import com.example.api.ui.screens.pets.MyPetsScreen
import com.example.api.ui.screens.pets.PetDetailScreen
import com.example.api.ui.screens.profile.ProfileScreen

@Composable
fun PetNavigation(){
    val container = (LocalContext.current.applicationContext as PetApp).container
    val activity = LocalActivity.current

    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AuthEvents.sessionExpired.collect {
            if (navigator.current !in listOf(Splash, Login, Register)){
                navigator.replaceAll(Login)
                Toast.makeText(context, "Tu sesion expiro, inicia sesion de nuevo", Toast.LENGTH_LONG).show()
            }
        }
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (currentTab != null){
                NavigationBar {
                    TopLevelDestination.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == currentTab,
                            onClick = {if (tab != currentTab) navigator.switchTab(tab)},
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavDisplay(
            modifier = Modifier.padding(padding),
            backStack = backStack,
            onBack = {if (!navigator.goBack()) activity?.finish()},
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<Splash>{
                    SplashScreen(
                        tokenManager = container.tokenManager,
                        onResult = {hayToken ->
                            navigator.replaceAll(if (hayToken) MyPets else Login)
                        }
                    )
                }
                entry<Login>{
                    LoginScreen(
                        onLoggedIn = {navigator.replaceAll(MyPets)},
                        onRegisterClick = {navigator.navigate(Register)}
                    )
                }
                entry<Register>{
                    RegisterScreen(
                        onBack = {navigator.goBack()},
                        onRegistered = {navigator.replaceAll(MyPets)}
                    )
                }
                entry<MyPets>{
                    MyPetsScreen(
                        onPetClick = {kind, id -> navigator.navigate(PetDetail(kind, id))},
                        onAddClick = {kind -> navigator.navigate(CreatePet(kind))}
                    )
                }

                entry<CreatePet>{ key ->
                    CreatePetScreen(
                        kind = key.kind,
                        onBack = {navigator.goBack()},
                        onSaved = {kind, id -> navigator.replaceTop(PetDetail(kind, id))}
                    )
                }

                entry<PetDetail>{ key ->
                    PetDetailScreen(
                        kind = key.kind,
                        id = key.id,
                        onBack = {navigator.goBack()},
                        onEdit = {kind, id -> navigator.navigate(EditPet(kind, id))},
                        onOwnerClick = {id -> navigator.navigate(OwnerDetail(id))}
                    )
                }

                entry<EditPet> { key ->
                    EditPetScreen (
                        kind = key.kind,
                        id = key.id,
                        onBack = {navigator.goBack()}
                    )
                }
                entry<Owners>{
                    OwnersScreen(
                        onOwnerClick = {id -> navigator.navigate(OwnerDetail(id))}
                    )
                }
                entry<Profile>{
                    ProfileScreen(
                        onSessionClosed = {navigator.replaceAll(Login)}
                    )
                }

                entry< OwnerDetail> { key ->
                    OwnerDetailScreen (
                        id= key.id,
                        onBack = {navigator.goBack()},
                        onPetClick = { kind, id -> navigator.navigate(PetDetail(kind, id)) },
                        onEditProfile = {navigator.switchTab(TopLevelDestination.PROFILE)}
                    )

                }
            }
        )
    }
}