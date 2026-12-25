package com.example.routersapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.routersapp.RoutersViewModel
import com.example.routersapp.model.RouterEntry
import com.example.routersapp.ui.components.AuroraBackdrop
import com.example.routersapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutersScreen(viewModel: RoutersViewModel) {
    val displayed = viewModel.filteredRouters

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(modifier = Modifier.fillMaxSize()) {
            AuroraBackdrop(modifier = Modifier.fillMaxSize())

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "إدارة الراوترات",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AuroraTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (viewModel.isConnected) AuroraMint else AuroraError)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AuroraCyan.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${viewModel.routers.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AuroraCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.signOut() },
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .clip(CircleShape)
                                    .background(AuroraSurfaceElevated.copy(alpha = 0.75f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "تسجيل الخروج",
                                    tint = AuroraError
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = AuroraSurface.copy(alpha = 0.88f)
                        )
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openAddSheet() },
                        containerColor = AuroraCyan,
                        contentColor = Color(0xFF0F1522),
                        shape = RoundedCornerShape(18.dp),
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("إضافة راوتر", fontWeight = FontWeight.Bold) }
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = { viewModel.searchQuery = it },
                        placeholder = {
                            Text(
                                text = "ابحث بالاسم، IP، أو مستخدم التطبيق...",
                                color = AuroraTextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = AuroraCyan)
                        },
                        trailingIcon = {
                            if (viewModel.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery = "" }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "مسح",
                                        tint = AuroraTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AuroraTextPrimary,
                            unfocusedTextColor = AuroraTextPrimary,
                            focusedBorderColor = AuroraCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                            cursorColor = AuroraCyan,
                            focusedContainerColor = AuroraSurface.copy(alpha = 0.9f),
                            unfocusedContainerColor = AuroraSurface.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Feedback Banner
                    viewModel.feedbackMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        val isErr = viewModel.feedbackIsError
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isErr) Color(0xFF230E13) else Color(0xFF0C1F18)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isErr) AuroraError.copy(alpha = 0.5f) else AuroraMint.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isErr) Icons.Default.ErrorOutline else Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = if (isErr) AuroraError else AuroraMint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isErr) AuroraError else AuroraMint
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Routers List
                    if (viewModel.isLoading && viewModel.routers.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AuroraCyan)
                        }
                    } else if (displayed.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Router,
                                    contentDescription = null,
                                    tint = AuroraTextSecondary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (viewModel.searchQuery.isNotBlank())
                                        "لا توجد نتائج مطابقة للبحث"
                                    else
                                        "لا توجد راوترات بعد - اضغط إضافة راوتر",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AuroraTextSecondary
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(displayed, key = { it.key }) { router ->
                                RouterCard(
                                    router = router,
                                    onEdit = { viewModel.openEditSheet(router) },
                                    onDelete = { viewModel.requestDelete(router) }
                                )
                            }
                        }
                    }
                }
            }

            // Add / Edit Bottom Sheet (opens fully expanded immediately)
            if (viewModel.showEditorSheet) {
                RouterEditorSheet(viewModel = viewModel)
            }

            // Delete Confirmation Dialog
            viewModel.routerPendingDelete?.let { target ->
                DeleteConfirmDialog(
                    router = target,
                    onDismiss = { viewModel.dismissDelete() },
                    onConfirm = { viewModel.confirmDelete() }
                )
            }
        }
    }
}

@Composable
private fun RouterCard(
    router: RouterEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AuroraSurface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AuroraCyan.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Router,
                    contentDescription = null,
                    tint = AuroraCyan,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = router.key,
                    style = MaterialTheme.typography.titleMedium,
                    color = AuroraTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = router.ip.ifBlank { "—" },
                    style = MaterialTheme.typography.labelMedium,
                    color = AuroraCyan,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الراوتر: ${router.username}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AuroraTextSecondary,
                        maxLines = 1
                    )
                    if (router.appUsername.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AuroraMint.copy(alpha = 0.14f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "التطبيق: ${router.appUsername}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraMint,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "تعديل",
                    tint = AuroraCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "حذف",
                    tint = AuroraError,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RouterEditorSheet(viewModel: RoutersViewModel) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showRouterPass by remember { mutableStateOf(false) }
    var showAppPass by remember { mutableStateOf(false) }
    val isEdit = viewModel.editingOriginalKey != null

    ModalBottomSheet(
        onDismissRequest = { viewModel.closeEditorSheet() },
        sheetState = sheetState,
        containerColor = AuroraSurface,
        contentColor = AuroraTextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEdit) "تعديل الراوتر" else "إضافة راوتر جديد",
                    style = MaterialTheme.typography.titleLarge,
                    color = AuroraTextPrimary,
                    fontWeight = FontWeight.Bold
                )

                viewModel.formError?.let { err ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF230E13)),
                        border = BorderStroke(1.dp, AuroraError.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            color = AuroraError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                FormField(
                    value = viewModel.formName,
                    onValueChange = { viewModel.formName = it },
                    label = "اسم الراوتر (الشبكة)",
                    icon = Icons.Default.Router,
                    enabled = !viewModel.isSaving
                )

                FormField(
                    value = viewModel.formIp,
                    onValueChange = { viewModel.formIp = it },
                    label = "عنوان IP",
                    icon = Icons.Default.Lan,
                    keyboardType = KeyboardType.Uri,
                    enabled = !viewModel.isSaving
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormField(
                        value = viewModel.formRouterUser,
                        onValueChange = { viewModel.formRouterUser = it },
                        label = "مستخدم الراوتر",
                        icon = Icons.Default.Person,
                        enabled = !viewModel.isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    FormPasswordField(
                        value = viewModel.formRouterPass,
                        onValueChange = { viewModel.formRouterPass = it },
                        label = "باسورد الراوتر",
                        visible = showRouterPass,
                        onToggleVisible = { showRouterPass = !showRouterPass },
                        enabled = !viewModel.isSaving,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormField(
                        value = viewModel.formAppUser,
                        onValueChange = { viewModel.formAppUser = it },
                        label = "مستخدم التطبيق",
                        icon = Icons.Default.AccountCircle,
                        enabled = !viewModel.isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    FormPasswordField(
                        value = viewModel.formAppPass,
                        onValueChange = { viewModel.formAppPass = it },
                        label = "باسورد التطبيق",
                        visible = showAppPass,
                        onToggleVisible = { showAppPass = !showAppPass },
                        enabled = !viewModel.isSaving,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.closeEditorSheet() },
                        enabled = !viewModel.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("إلغاء", color = AuroraTextSecondary)
                    }
                    Button(
                        onClick = { viewModel.saveRouter() },
                        enabled = !viewModel.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        if (viewModel.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color(0xFF0F1522),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isEdit) "حفظ التعديلات" else "إضافة",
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

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        enabled = enabled,
        leadingIcon = { Icon(icon, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(18.dp)) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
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
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun FormPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onToggleVisible) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    tint = AuroraTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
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
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun DeleteConfirmDialog(
    router: RouterEntry,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = AuroraSurface),
                border = BorderStroke(1.dp, AuroraError.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "حذف الراوتر؟",
                        style = MaterialTheme.typography.titleMedium,
                        color = AuroraTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "هل أنت متأكد من حذف (${router.key}) نهائياً من قاعدة البيانات؟",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إلغاء", color = AuroraTextSecondary)
                        }
                        Button(
                            onClick = onConfirm,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuroraError),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("حذف", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
