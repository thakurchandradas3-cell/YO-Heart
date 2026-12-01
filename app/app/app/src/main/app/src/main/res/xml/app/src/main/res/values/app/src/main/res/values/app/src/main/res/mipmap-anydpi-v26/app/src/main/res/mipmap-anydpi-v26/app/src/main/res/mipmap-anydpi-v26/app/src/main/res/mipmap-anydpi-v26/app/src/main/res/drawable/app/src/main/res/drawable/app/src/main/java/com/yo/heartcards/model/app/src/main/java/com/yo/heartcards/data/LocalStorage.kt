package com.yo.heartcards.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yo.heartcards.model.CardData
import com.yo.heartcards.model.ReminderItem

class LocalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("yo_heart_storage", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSavedCards(): List<CardData> {
        val json = prefs.getString("saved_cards", null) ?: return emptyList()
        val type = object : TypeToken<List<CardData>>() {}.type
        return runCatching { gson.fromJson<List<CardData>>(json, type) }.getOrDefault(emptyList())
    }

    fun saveCard(card: CardData) {
        val current = getSavedCards().filterNot { it.id == card.id }.toMutableList()
        current.add(0, card)
        prefs.edit().putString("saved_cards", gson.toJson(current)).apply()
    }

    fun deleteCard(id: String) {
        val current = getSavedCards().filterNot { it.id == id }
        prefs.edit().putString("saved_cards", gson.toJson(current)).apply()
    }

    fun getFavoriteIds(): Set<String> =
        prefs.getStringSet("favorite_ids", emptySet())?.toSet() ?: emptySet()

    fun toggleFavorite(id: String): Set<String> {
        val updated = getFavoriteIds().toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        prefs.edit().putStringSet("favorite_ids", updated).apply()
        return updated
    }

    fun getReminders(): List<ReminderItem> {
        val json = prefs.getString("reminders", null) ?: return defaultReminders()
        val type = object : TypeToken<List<ReminderItem>>() {}.type
        return runCatching { gson.fromJson<List<ReminderItem>>(json, type) }.getOrDefault(defaultReminders())
    }

    fun saveReminders(items: List<ReminderItem>) {
        prefs.edit().putString("reminders", gson.toJson(items)).apply()
    }

    private fun defaultReminders() = listOf(
        ReminderItem("r1", "My Favorite Person", "Birthday", 26, 1),
        ReminderItem("r2", "Special Day", "Anniversary", 14, 1)
    )
}
