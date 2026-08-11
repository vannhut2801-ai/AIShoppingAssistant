package com.example.aishoppingassistant.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.example.aishoppingassistant.presentation.main.MainActivity
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.ui.theme.AIShoppingTheme
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class AuthActivity : ComponentActivity() {

    companion object {
        private const val TAG = "AuthActivity"
    }

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            when {
                result.resultCode == RESULT_OK && result.data != null -> {
                    try {
                        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                        val account = task.getResult(ApiException::class.java)
                        val idToken = account?.idToken
                        if (idToken != null) {
                            Log.d(TAG, "Got Google idToken, signing in with Firebase")
                            viewModel.signInWithGoogle(idToken)
                        } else {
                            Log.e(TAG, getString(R.string.str_idtoken_is_null_â_708791))
                            Toast.makeText(
                                this,
                                getString(R.string.str_lái_khãng_láºy_äæác_ccefdb),
                                Toast.LENGTH_LONG
                            ).show()
                            viewModel.clearError()
                        }
                    } catch (e: ApiException) {
                        Log.e(TAG, "Google Sign-In failed: ${e.statusCode} - ${e.message}", e)
                        val msg = when (e.statusCode) {
                            CommonStatusCodes.DEVELOPER_ERROR ->
                                getString(R.string.auth_error_google_config)
                            CommonStatusCodes.NETWORK_ERROR ->
                                getString(R.string.str_lái_mạng_vui_lòng_33b09e)
                            else -> "ÄÄƒng nháº­p Google tháº¥t báº¡i (${e.statusCode})"
                        }
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                        viewModel.clearError()
                    }
                }
                result.resultCode == RESULT_CANCELED -> {
                    Log.d(TAG, "User cancelled Google Sign-In")
                }
                else -> {
                    Log.e(TAG, "Google Sign-In result: code=${result.resultCode}, data=${result.data}")
                    Toast.makeText(this@AuthActivity, getString(R.string.auth_error_google_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }

        setContent {
            AIShoppingTheme {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthenticated = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                    onGoogleSignInClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val intent = viewModel.getGoogleSignInIntent()
                                withContext(Dispatchers.Main) {
                                    googleSignInLauncher.launch(intent)
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed to get Google Sign-In intent", e)
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        this@AuthActivity,
                                        "KhÃ´ng thá»ƒ khá»Ÿi táº¡o Google Sign-In: ${e.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
