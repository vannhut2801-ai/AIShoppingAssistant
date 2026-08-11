package com.example.aishoppingassistant.presentation.auth

import com.example.aishoppingassistant.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aishoppingassistant.ui.theme.*
import androidx.compose.ui.res.stringResource

// ─── Theme colors extracted from design ─────────────────────────────
private val PurpleBrand = Color(0xFF6C5CE7)
private val PurpleLight = Color(0xFFA29BFE)
private val PurpleBg = Color(0xFFF3F1FF)
private val TextPrimary = Color(0xFF1A1A2E)
private val TextSecondary = Color(0xFF6B7280)
private val FieldBorder = Color(0xFFE5E7EB)
private val FieldBg = Color(0xFFF9FAFB)
private val CardWhite = Color(0xFFFFFFFF)
private val DividerGray = Color(0xFFE5E7EB)
private val GoogleBlue = Color(0xFF4285F4)
private val GoogleRed = Color(0xFFEA4335)
private val GoogleYellow = Color(0xFFFBBC05)
private val GoogleGreen = Color(0xFF34A853)

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit,
    onBack: (() -> Unit)? = null,
    onGoogleSignInClick: () -> Unit = {}
) {
    val authState by viewModel.authState.collectAsState()
    var isLoginMode by remember { mutableStateOf(true) }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onAuthenticated()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .imePadding()
        ) {
            // ── Back button ──────────────────────────────────────
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Welcome Header ───────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isLoginMode) "Welcome Back!" else "Create Account",
                        style = TextStyle(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.06f),
                                offset = Offset(0f, 2f),
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "to AI Shopping Assistant",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = PurpleBrand
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isLoginMode)
                            "Sign in to continue and get the best\nshopping experience with AI."
                        else
                            "Create your account and enjoy\npersonalized AI shopping.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                }

                // ── 3D-style Illustration ───────────────────────
                Spacer(modifier = Modifier.width(20.dp))
                AIShoppingIllustration()
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Form Card ────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // ── Name field (register only) ──────────────
                    AnimatedVisibility(
                        visible = !isLoginMode,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        Column {
                            FormField(
                                label = "Full Name",
                                value = name,
                                onValueChange = { name = it; viewModel.clearError() },
                                placeholder = "Enter your full name",
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // ── Email field ─────────────────────────────
                    FormField(
                        label = "Email",
                        value = email,
                        onValueChange = { email = it; viewModel.clearError() },
                        placeholder = "Enter your email",
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // ── Password field ──────────────────────────
                    FormField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it; viewModel.clearError() },
                        placeholder = "Enter your password",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.size(20.dp)) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (isLoginMode) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() },
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    // ── Forgot password (login only) ────────────
                    if (isLoginMode) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(
                                onClick = { showForgotPasswordDialog = true },
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "Forgot password?",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = PurpleBrand
                                )
                            }
                        }
                    }

                    // ── Confirm Password (register only) ────────
                    AnimatedVisibility(
                        visible = !isLoginMode,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            FormField(
                                label = "Confirm Password",
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; viewModel.clearError() },
                                placeholder = "Re-enter your password",
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }, modifier = Modifier.size(20.dp)) {
                                        Icon(
                                            if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null,
                                            tint = TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                },
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                isError = confirmPassword.isNotEmpty() && password != confirmPassword,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                            )
                            if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                                Text(
                                    "Passwords don't match",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                                )
                            }
                        }
                    }

                    // ── Error message ───────────────────────────
                    AnimatedVisibility(visible = authState is AuthState.Error) {
                        val errorMsg = (authState as? AuthState.Error)?.message ?: ""
                        Text(
                            text = errorMsg,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ── Sign In / Sign Up button ────────────────
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            if (isLoginMode) {
                                viewModel.login(email, password)
                            } else {
                                if (password != confirmPassword) return@Button
                                viewModel.register(email, password, name)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurpleBrand,
                            disabledContainerColor = PurpleBrand.copy(alpha = 0.5f)
                        ),
                        enabled = authState !is AuthState.Loading
                    ) {
                        if (authState is AuthState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isLoginMode) "Sign In" else "Sign Up",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ── Divider "or continue with" ──────────────
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = DividerGray,
                            thickness = 1.dp
                        )
                        Text(
                            text = "  or continue with  ",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = DividerGray,
                            thickness = 1.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ── Google button ───────────────────────────
                    OutlinedButton(
                        onClick = onGoogleSignInClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DividerGray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        enabled = authState !is AuthState.Loading
                    ) {
                        // Google "G" logo
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "G",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoogleBlue,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "Google",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Toggle login / register ────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLoginMode) "Don't have an account?" else "Already have an account?",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isLoginMode) "Sign Up" else "Sign In",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleBrand,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isLoginMode = !isLoginMode
                            viewModel.clearError()
                        }
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ── Forgot Password Dialog ──────────────────────────────────
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(stringResource(R.string.auth_reset_password_title), fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Column {
                    Text(
                        "Enter your email to receive a password reset link.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = { Text(stringResource(R.string.admin_col_email)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleBrand,
                            focusedLabelColor = PurpleBrand,
                            cursorColor = PurpleBrand
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetPassword(forgotEmail)
                    showForgotPasswordDialog = false
                }) {
                    Text(stringResource(R.string.auth_send_btn), color = PurpleBrand, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ─── Reusable form field ──────────────────────────────────────────

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isError: Boolean = false
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder, fontSize = 14.sp, color = TextSecondary.copy(alpha = 0.6f))
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
            isError = isError,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleBrand,
                unfocusedBorderColor = if (isError) MaterialTheme.colorScheme.error else FieldBorder,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                errorContainerColor = FieldBg,
                cursorColor = PurpleBrand,
                focusedLeadingIconColor = PurpleBrand,
                unfocusedLeadingIconColor = TextSecondary
            ),
            textStyle = TextStyle(fontSize = 14.sp, color = TextPrimary)
        )
    }
}

// ─── AI Shopping 3D Illustration (Compose-built) ───────────────────

@Composable
private fun AIShoppingIllustration() {
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(160.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background circle glow
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(PurpleBg.copy(alpha = 0.8f), Color.Transparent)
                    )
                )
        )

        // Sneaker (bottom-left)
        Icon(
            Icons.Default.ShoppingBag,
            contentDescription = null,
            tint = Color(0xFFE0E0E0),
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.BottomStart)
                .offset(x = 10.dp, y = (-10).dp)
        )

        // Gift box (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-5).dp, y = 20.dp)
        ) {
            Icon(
                Icons.Default.CardGiftcard,
                contentDescription = null,
                tint = PurpleBrand,
                modifier = Modifier.size(26.dp)
            )
        }

        // Headphones (top-left)
        Icon(
            Icons.Default.Headphones,
            contentDescription = null,
            tint = PurpleLight,
            modifier = Modifier
                .size(24.dp)
                .align(Alignment.TopStart)
                .offset(x = 15.dp, y = 15.dp)
        )

        // Discount tag (right)
        Icon(
            Icons.Default.Discount,
            contentDescription = null,
            tint = Color(0xFFFF6B6B),
            modifier = Modifier
                .size(22.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 5.dp, y = 10.dp)
        )

        // Heart (bottom-right)
        Icon(
            Icons.Default.Favorite,
            contentDescription = null,
            tint = Color(0xFFFF6B81),
            modifier = Modifier
                .size(18.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (-5).dp, y = (-20).dp)
        )

        // Main shopping bag (center)
        Icon(
            Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = PurpleBrand,
            modifier = Modifier.size(44.dp)
        )

        // Sparkle decorations
        Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFFFFD93D),
            modifier = Modifier
                .size(16.dp)
                .align(Alignment.TopCenter)
                .offset(y = 5.dp)
        )
    }
}

