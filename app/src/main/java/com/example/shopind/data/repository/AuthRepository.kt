package com.example.shopind.data.repository

import com.example.shopind.utils.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from

class AuthRepository {

    suspend fun login(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun register(email: String, password: String, fullName: String) {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        val userId = supabase.auth.currentUserOrNull()?.id ?: return
        supabase.from("profiles").insert(
            mapOf(
                "id" to userId,
                "full_name" to fullName
            )
        )
    }

    suspend fun logout() {
        supabase.auth.signOut()
    }

    fun getCurrentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    fun getCurrentUserEmail(): String? = supabase.auth.currentUserOrNull()?.email

    fun isLoggedIn(): Boolean = supabase.auth.currentUserOrNull() != null
}