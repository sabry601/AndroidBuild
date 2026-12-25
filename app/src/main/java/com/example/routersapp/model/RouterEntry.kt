package com.example.routersapp.model

import java.util.Locale

data class RouterEntry(
    val key: String = "",
    val ip: String = "",
    val username: String = "admin",
    val password: String = "",
    val appUsername: String = "",
    val appPassword: String = ""
) {
    fun matchesQuery(query: String): Boolean {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return true
        return key.lowercase(Locale.ROOT).contains(q) ||
            ip.lowercase(Locale.ROOT).contains(q) ||
            username.lowercase(Locale.ROOT).contains(q) ||
            appUsername.lowercase(Locale.ROOT).contains(q)
    }
}
