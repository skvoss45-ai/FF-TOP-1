package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.VaultCloudRepository
import com.example.data.VaultPreferencesRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.screens.VaultForgeScreen
import com.example.ui.theme.VaultForgeTheme
import com.example.ui.viewmodel.VaultViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VaultForgeTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    val authState by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = authState
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val context = LocalContext.current.applicationContext
            val scope = rememberCoroutineScope()
            val credentialManager = remember(context) { CredentialManager.create(context) }

            val cloudRepository = remember(user.uid) {
                VaultCloudRepository(
                    db = FirebaseFirestore.getInstance(
                        context.getString(R.string.firestore_database_id)
                    )
                )
            }
            val prefsRepository = remember(context) {
                VaultPreferencesRepository(context)
            }

            val vaultViewModel: VaultViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        VaultViewModel(
                            cloudRepository = cloudRepository,
                            prefsRepository = prefsRepository,
                            currentUserId = user.uid
                        )
                    }
                }
            )

            VaultForgeScreen(
                viewModel = vaultViewModel,
                onSignOut = {
                    signOutUser(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}
