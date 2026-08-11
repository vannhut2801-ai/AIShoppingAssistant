package com.example.aishoppingassistant.presentation.auth

import com.example.aishoppingassistant.R
import android.content.Intent
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.usecase.*
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class AuthState {
    object Loading : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val sendPasswordResetEmailUseCase: SendPasswordResetEmailUseCase,
    private val updateDisplayNameUseCase: UpdateDisplayNameUseCase,
    private val googleSignInClient: GoogleSignInClient,
    private val clearCartUseCase: ClearCartUseCase
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(FirebaseAuth.getInstance().currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        FirebaseAuth.getInstance().addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
            _authState.value = if (firebaseAuth.currentUser != null) {
                AuthState.Authenticated
            } else {
                AuthState.Unauthenticated
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error(context.getString(R.string.str_vui_lòng_nhập_đầy_deebbe))
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            signInUseCase(email, password)
                .onSuccess { /* AuthStateListener sẽ tự cập nhật -> Authenticated */ }
                .onFailure { _authState.value = AuthState.Error(it.message ?: context.getString(R.string.auth_error_login_failed)) }
        }
    }

    fun register(email: String, password: String, name: String) {
        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            _authState.value = AuthState.Error(context.getString(R.string.str_vui_lòng_nhập_đầy_506c90))
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error(context.getString(R.string.str_mật_khẩu_phải_ít_0f6556))
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            signUpUseCase(email, password)
                .onSuccess {
                    updateDisplayNameUseCase(name)
                    /* AuthStateListener sẽ tự cập nhật -> Authenticated */
                }
                .onFailure { _authState.value = AuthState.Error(it.message ?: context.getString(R.string.auth_error_register_failed)) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            clearCartUseCase()
            signOutUseCase()
            /* AuthStateListener sẽ tự cập nhật -> Unauthenticated */
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error(context.getString(R.string.str_vui_lòng_nhập_email_4fab6d))
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            sendPasswordResetEmailUseCase(email)
                .onSuccess {
                    _authState.value = AuthState.Unauthenticated
                }
                .onFailure { _authState.value = AuthState.Error(it.message ?: context.getString(R.string.str_không_thể_gửi_email_9d7bd6)) }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential).await()
                /* AuthStateListener sẽ tự cập nhật -> Authenticated */
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: context.getString(R.string.auth_error_google_failed))
            }
        }
    }

    suspend fun getGoogleSignInIntent(): Intent {
        // Sign out first to force account chooser
        try {
            googleSignInClient.signOut().await()
        } catch (_: Exception) {
            // Non-critical, proceed
        }
        return googleSignInClient.signInIntent
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }
}
