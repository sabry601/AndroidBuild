package com.example.routersapp

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.routersapp.model.RouterEntry
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.database.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RoutersViewModel(application: Application) : AndroidViewModel(application) {

    // ── Admin Auth State ──────────────────────────────────────────────────────
    var isAuthenticated by mutableStateOf(false)
    var isCheckingSession by mutableStateOf(true)
    var loginUsername by mutableStateOf("")
    var loginPassword by mutableStateOf("")
    var loginError by mutableStateOf("")
    var isLoginLoading by mutableStateOf(false)

    // ── Routers State (/hotspot_routers) ──────────────────────────────────────
    var routers by mutableStateOf<List<RouterEntry>>(emptyList())
    var isLoading by mutableStateOf(false)
    var isSaving by mutableStateOf(false)
    var isConnected by mutableStateOf(false)
    var searchQuery by mutableStateOf("")

    var feedbackMessage by mutableStateOf<String?>(null)
    var feedbackIsError by mutableStateOf(false)

    // ── Add / Edit Sheet & Delete Dialog State ────────────────────────────────
    var showEditorSheet by mutableStateOf(false)
    var editingOriginalKey by mutableStateOf<String?>(null)
    var formName by mutableStateOf("")
    var formIp by mutableStateOf("")
    var formRouterUser by mutableStateOf("admin")
    var formRouterPass by mutableStateOf("")
    var formAppUser by mutableStateOf("1111")
    var formAppPass by mutableStateOf("1111")
    var formError by mutableStateOf<String?>(null)

    var routerPendingDelete by mutableStateOf<RouterEntry?>(null)

    private var routersRef: DatabaseReference? = null
    private var routersListener: ValueEventListener? = null
    private var feedbackJob: Job? = null

    val filteredRouters: List<RouterEntry>
        get() = routers.filter { it.matchesQuery(searchQuery) }

    init {
        checkPersistedAdminSession()
    }

    private fun getDb(): FirebaseDatabase? {
        return try {
            FirebaseDatabase.getInstance()
        } catch (_: Exception) {
            try {
                FirebaseDatabase.getInstance(FirebaseApp.getInstance())
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun checkPersistedAdminSession() {
        val current = try { FirebaseAuth.getInstance().currentUser } catch (_: Exception) { null }
        if (current == null) {
            isAuthenticated = false
            isCheckingSession = false
            return
        }
        current.getIdToken(true)
            .addOnSuccessListener {
                verifyAdminRole(current.uid, fromInteractiveLogin = false)
            }
            .addOnFailureListener {
                isAuthenticated = false
                isCheckingSession = false
            }
    }

    fun loginAdmin() {
        val raw = loginUsername.trim()
        val pass = loginPassword
        if (raw.isBlank() || pass.isBlank()) {
            loginError = "يرجى إدخال اسم المستخدم وكلمة المرور"
            return
        }

        loginError = ""
        isLoginLoading = true
        val email = if (raw.contains("@")) raw else "$raw@gmail.com"

        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { res ->
                val uid = res.user?.uid.orEmpty()
                if (uid.isBlank()) {
                    isLoginLoading = false
                    loginError = "تعذر إتمام تسجيل الدخول"
                    return@addOnSuccessListener
                }
                verifyAdminRole(uid, fromInteractiveLogin = true)
            }
            .addOnFailureListener { e ->
                isLoginLoading = false
                loginError = mapAuthError(e)
            }
    }

    private fun verifyAdminRole(uid: String, fromInteractiveLogin: Boolean) {
        val db = getDb()
        if (db == null) {
            isLoginLoading = false
            isCheckingSession = false
            loginError = "تعذر الاتصال بقاعدة البيانات"
            return
        }

        db.getReference("users").child(uid).get()
            .addOnSuccessListener { snapshot ->
                isLoginLoading = false
                isCheckingSession = false
                val role = snapshot.child("role").getValue(String::class.java)?.trim().orEmpty()
                if (!role.equals("admin", ignoreCase = true)) {
                    signOut()
                    loginError = "هذا التطبيق مخصص لحسابات المسؤول (Admin) فقط"
                    return@addOnSuccessListener
                }
                loginError = ""
                if (fromInteractiveLogin) loginPassword = ""
                isAuthenticated = true
                attachRoutersListener()
            }
            .addOnFailureListener {
                isLoginLoading = false
                isCheckingSession = false
                if (fromInteractiveLogin) {
                    loginError = "تعذر التحقق من صلاحيات المسؤول"
                } else {
                    isAuthenticated = false
                }
            }
    }

    fun signOut() {
        detachRoutersListener()
        try { FirebaseAuth.getInstance().signOut() } catch (_: Exception) {}
        isAuthenticated = false
        isConnected = false
        routers = emptyList()
        showEditorSheet = false
        routerPendingDelete = null
        loginPassword = ""
    }

    private fun attachRoutersListener() {
        detachRoutersListener()
        val db = getDb() ?: return
        isLoading = true
        val ref = db.getReference("hotspot_routers")
        routersRef = ref

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                isLoading = false
                isConnected = true
                val list = mutableListOf<RouterEntry>()
                for (child in snapshot.children) {
                    val key = child.key?.trim().orEmpty()
                    if (key.isEmpty()) continue
                    val ip = child.child("ip").value?.toString()?.trim().orEmpty()
                    val u = child.child("username").value?.toString()?.trim().orEmpty().ifBlank { "admin" }
                    val p = child.child("password").value?.toString()?.trim().orEmpty()
                    val appU = child.child("app_username").value?.toString()?.trim().orEmpty()
                    val appP = child.child("app_password").value?.toString()?.trim().orEmpty()
                    list.add(
                        RouterEntry(
                            key = key,
                            ip = ip,
                            username = u,
                            password = p,
                            appUsername = appU,
                            appPassword = appP
                        )
                    )
                }
                routers = list.sortedBy { it.key.lowercase() }
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
                isConnected = false
                showFeedback("تعذر تحميل قائمة الراوترات، تحقق من الإنترنت والصلاحيات", isError = true)
            }
        }
        routersListener = listener
        ref.addValueEventListener(listener)
    }

    private fun detachRoutersListener() {
        try { routersListener?.let { routersRef?.removeEventListener(it) } } catch (_: Exception) {}
        routersListener = null
        routersRef = null
    }

    fun openAddSheet() {
        editingOriginalKey = null
        formName = ""
        formIp = ""
        formRouterUser = "admin"
        formRouterPass = ""
        formAppUser = "1111"
        formAppPass = "1111"
        formError = null
        showEditorSheet = true
    }

    fun openEditSheet(router: RouterEntry) {
        editingOriginalKey = router.key
        formName = router.key
        formIp = router.ip
        formRouterUser = router.username
        formRouterPass = router.password
        formAppUser = router.appUsername
        formAppPass = router.appPassword
        formError = null
        showEditorSheet = true
    }

    fun closeEditorSheet() {
        if (isSaving) return
        showEditorSheet = false
        formError = null
    }

    fun saveRouter() {
        val cleanName = formName.trim()
        val cleanIp = formIp.trim()
        val cleanRouterUser = formRouterUser.trim().ifBlank { "admin" }
        val cleanRouterPass = formRouterPass.trim()
        val cleanAppUser = formAppUser.trim()
        val cleanAppPass = formAppPass.trim()

        if (cleanName.isBlank()) {
            formError = "يرجى إدخال اسم الراوتر"
            return
        }
        val forbiddenChars = listOf('.', '#', '$', '[', ']', '/')
        if (forbiddenChars.any { cleanName.contains(it) }) {
            formError = "اسم الراوتر لا يمكن أن يحتوي على الرموز . # $ [ ] /"
            return
        }
        if (cleanIp.isBlank()) {
            formError = "يرجى إدخال عنوان IP للراوتر"
            return
        }

        val origKey = editingOriginalKey
        val isRename = origKey != null && origKey != cleanName
        if ((origKey == null || isRename) && routers.any { it.key.equals(cleanName, ignoreCase = false) }) {
            formError = "يوجد راوتر آخر بنفس هذا الاسم بالفعل"
            return
        }

        val db = getDb()
        if (db == null) {
            formError = "تعذر الاتصال بقاعدة البيانات"
            return
        }

        formError = null
        isSaving = true

        val payload = mapOf<String, Any>(
            "ip" to cleanIp,
            "username" to cleanRouterUser,
            "password" to cleanRouterPass,
            "app_username" to cleanAppUser,
            "app_password" to cleanAppPass
        )

        val rootRef = db.getReference("hotspot_routers")
        val task = if (isRename && origKey != null) {
            // Atomic rename: create new key and remove old key together
            rootRef.updateChildren(mapOf<String, Any?>(cleanName to payload, origKey to null))
        } else {
            rootRef.child(cleanName).setValue(payload)
        }

        task.addOnSuccessListener {
            isSaving = false
            showEditorSheet = false
            val msg = if (origKey == null) "تمت إضافة الراوتر ($cleanName) بنجاح" else "تم تحديث الراوتر ($cleanName) بنجاح"
            showFeedback(msg, isError = false)
        }.addOnFailureListener {
            isSaving = false
            formError = "تعذر حفظ البيانات، تأكد من الاتصال بالإنترنت وصلاحيات المسؤول"
        }
    }

    fun requestDelete(router: RouterEntry) {
        routerPendingDelete = router
    }

    fun dismissDelete() {
        routerPendingDelete = null
    }

    fun confirmDelete() {
        val target = routerPendingDelete ?: return
        routerPendingDelete = null
        val db = getDb() ?: run {
            showFeedback("تعذر الاتصال بقاعدة البيانات", isError = true)
            return
        }

        db.getReference("hotspot_routers").child(target.key).removeValue()
            .addOnSuccessListener {
                showFeedback("تم حذف الراوتر (${target.key}) بنجاح", isError = false)
            }
            .addOnFailureListener {
                showFeedback("تعذر حذف الراوتر، تحقق من الإنترنت والصلاحيات", isError = true)
            }
    }

    private fun showFeedback(message: String, isError: Boolean) {
        feedbackMessage = message
        feedbackIsError = isError
        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            delay(3500)
            feedbackMessage = null
        }
    }

    private fun mapAuthError(e: Exception?): String {
        val lower = (e?.localizedMessage ?: e?.message ?: "").lowercase()
        return when {
            e is FirebaseAuthInvalidCredentialsException || e is FirebaseAuthInvalidUserException ||
                lower.contains("credential") || lower.contains("password") || lower.contains("no user record") ->
                "اسم المستخدم أو كلمة المرور غير صحيحة"
            lower.contains("network") || lower.contains("timeout") || lower.contains("connection") ->
                "تعذر الاتصال بالخادم، تحقق من الإنترنت"
            else -> "تعذر تسجيل الدخول، يرجى المحاولة مرة أخرى"
        }
    }

    override fun onCleared() {
        super.onCleared()
        feedbackJob?.cancel()
        detachRoutersListener()
    }
}
