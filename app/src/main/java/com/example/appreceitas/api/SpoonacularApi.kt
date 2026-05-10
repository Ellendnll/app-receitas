package com.example.appreceitas.api

import com.example.appreceitas.model.Recipe
import com.example.appreceitas.model.RecipeDetail
import retrofit2.http.GET
import retrofit2.http.Query

interface SpoonacularApi {

    @GET("recipes/findByIngredients")
    suspend fun getRecipesByIngredients(

        @Query("ingredients")
        ingredients: String,

        @Query("number")
        number: Int = 10,

        @Query("apiKey")
        apiKey: String,

        @Query("language")
        language: String = "pt"

    ): List<Recipe>

    @GET("recipes/{id}/information")
    suspend fun getRecipeDetails(

        @retrofit2.http.Path("id")
        id: Int,

        @Query("apiKey")
        apiKey: String,

        @Query("language")
        language: String = "pt"

    ): RecipeDetail
}