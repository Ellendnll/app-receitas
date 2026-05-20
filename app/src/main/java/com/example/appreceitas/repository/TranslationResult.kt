package com.example.appreceitas.repository

data class TranslationResult(

    val translatedIngredients: String,

    val invalidIngredients: List<String>
)