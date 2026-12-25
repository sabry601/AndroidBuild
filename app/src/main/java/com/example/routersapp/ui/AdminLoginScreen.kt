package com.example.routersapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.routersapp.RoutersViewModel
import com.example.routersapp.ui.components.AuroraBackdrop
import com.example.routersapp.ui.theme.*

@Composable
fun AdminLoginScreen(viewModel: RoutersViewModel) {
    var passwordVisible by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(modifier = Modifier.fillMaxSize()) {
            AuroraBackdrop(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .size(84.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(AuroraCyan, AuroraTeal, AuroraMint))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Router,
                        contentDescription = null,
                        modifier = Modifier.size(42.dp),
                        tint = Color(0xFF04150D)
                    )
                }

                Text(
                    text = "إدارة الراوترات",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = AuroraTextPrimary
                )

                Text(
                    text = "سجل الدخول بحساب المسؤول لإضافة وتعديل وحذف الراوترات",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuroraTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AuroraSurface.copy(alpha = 0.88f)),
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (viewModel.loginError.isNotBlank()) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF230E13)),
                                border = BorderStroke(1.dp, AuroraError.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = AuroraError,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = viewModel.loginError,
                                        color = AuroraError,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = viewModel.loginUsername,
                            onValueChange = { viewModel.loginUsername = it },
                            label = { Text("حساب المسؤول") },
                            singleLine = true,
                            enabled = !viewModel.isLoginLoading,
                            leadingIcon = {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = AuroraCyan)
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AuroraTextPrimary,
                                unfocusedTextColor = AuroraTextPrimary,
                                focusedBorderColor = AuroraCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                                focusedLabelColor = AuroraCyan,
                                unfocusedLabelColor = AuroraTextSecondary,
                                cursorColor = AuroraCyan,
                                focusedContainerColor = AuroraSurfaceElevated.copy(alpha = 0.6f),
                                unfocusedContainerColor = AuroraSurfaceElevated.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        )

                        OutlinedTextField(
                            value = viewModel.loginPassword,
                            onValueChange = { viewModel.loginPassword = it },
                            label = { Text("كلمة المرور") },
                            singleLine = true,
                            enabled = !viewModel.isLoginLoading,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = AuroraCyan)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = AuroraTextSecondary
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { viewModel.loginAdmin() }),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AuroraTextPrimary,
                                unfocusedTextColor = AuroraTextPrimary,
                                focusedBorderColor = AuroraCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                                focusedLabelColor = AuroraCyan,
                                unfocusedLabelColor = AuroraTextSecondary,
                                cursorColor = AuroraCyan,
                                focusedContainerColor = AuroraSurfaceElevated.copy(alpha = 0.6f),
                                unfocusedContainerColor = AuroraSurfaceElevated.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 22.dp)
                        )

                        Button(
                            onClick = { viewModel.loginAdmin() },
                            enabled = !viewModel.isLoginLoading,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (!viewModel.isLoginLoading)
                                            Brush.horizontalGradient(listOf(AuroraCyan, AuroraTeal, AuroraMint))
                                        else
                                            Brush.horizontalGradient(
                                                listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.12f))
                                            )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (viewModel.isLoginLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Text(
                                        text = "تسجيل الدخول",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF0F1522),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
