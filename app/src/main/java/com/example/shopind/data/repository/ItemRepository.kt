package com.example.shopind.data.repository

import com.example.shopind.data.model.Item
import com.example.shopind.data.model.Profile
import com.example.shopind.utils.supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage

class ItemRepository {

    suspend fun getAllItems(): List<Item> =
        supabase.from("items")
            .select()
            .decodeList<Item>()

    suspend fun getItemById(id: String): Item =
        supabase.from("items")
            .select { filter { eq("id", id) } }
            .decodeSingle<Item>()

    suspend fun insertItem(item: Item) {
        supabase.from("items").insert(item)
    }

    suspend fun updateItem(item: Item) {
        supabase.from("items")
            .update(item) { filter { eq("id", item.id) } }
    }

    suspend fun deleteItem(id: String) {
        supabase.from("items")
            .delete { filter { eq("id", id) } }
    }

    suspend fun uploadImage(
        userId: String,
        imageBytes: ByteArray,
        fileName: String
    ): String {
        val path = "$userId/$fileName"
        supabase.storage.from("items").upload(path, imageBytes) {
            upsert = true
        }
        return supabase.storage.from("items").publicUrl(path)
    }

    suspend fun getProfile(userId: String): Profile =
        supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingle<Profile>()

    suspend fun getUserItems(userId: String): List<Item> =
        supabase.from("items")
            .select { filter { eq("user_id", userId) } }
            .decodeList<Item>()
}
