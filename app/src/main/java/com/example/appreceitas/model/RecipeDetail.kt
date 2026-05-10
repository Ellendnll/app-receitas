package com.example.appreceitas.model

data class RecipeDetail(

    val id: Int,

    val title: String,

    val image: String,

    val instructions: String?,

    val extendedIngredients: List<Ingredient>
)

data class Ingredient(

    val original: String
)