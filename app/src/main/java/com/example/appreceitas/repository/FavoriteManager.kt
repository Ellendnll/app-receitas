package com.example.appreceitas.repository

import android.content.Context
import com.example.appreceitas.model.Recipe
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class FavoriteManager(
    private val context: Context
) {

    private val sharedPreferences =
        context.getSharedPreferences(
            "favorites",
            Context.MODE_PRIVATE
        )

    private val gson = Gson()

    // SALVAR FAVORITO
    fun saveFavorite(recipe: Recipe) {

        val favorites = getFavorites().toMutableList()

        // Evita duplicados
        val alreadyExists =
            favorites.any { it.id == recipe.id }

        if (!alreadyExists) {

            favorites.add(recipe)

            val json =
                gson.toJson(favorites)

            sharedPreferences.edit()
                .putString("favorites_list", json)
                .apply()
        }
    }

    // PEGAR FAVORITOS
    fun getFavorites(): List<Recipe> {

        val json =
            sharedPreferences.getString(
                "favorites_list",
                null
            )

        if (json.isNullOrEmpty()) {
            return emptyList()
        }

        val type =
            object : TypeToken<List<Recipe>>() {}.type

        return gson.fromJson(json, type)
    }
    fun isFavorite(recipeId: Int): Boolean {

        return getFavorites().any {

            it.id == recipeId
        }
    }
    fun removeFavorite(recipeId: Int) {

        val favorites =
            getFavorites().toMutableList()

        favorites.removeAll {

            it.id == recipeId
        }

        val json =
            gson.toJson(favorites)

        sharedPreferences.edit()
            .putString(
                "favorites_list",
                json
            )
            .apply()
    }
}