package com.example.shopind.utils

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

const val SUPABASE_URL = "https://ghmswmfvrtotqsnponxw.supabase.co"
const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdobXN3bWZ2cnRvdHFzbnBvbnh3Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODA3MjExMzksImV4cCI6MjA5NjI5NzEzOX0.mQqMQyAc1g6qYhLXYRZaTu_-qOViMm97uUtr8AYYdAk"

val supabase = createSupabaseClient(
    supabaseUrl = SUPABASE_URL,
    supabaseKey = SUPABASE_KEY
) {
    install(Auth)
    install(Postgrest)
    install(Storage)
}