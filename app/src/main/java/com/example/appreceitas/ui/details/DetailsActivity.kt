package com.example.appreceitas.ui.details

import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.appreceitas.BuildConfig
import com.example.appreceitas.R
import com.example.appreceitas.api.RetrofitClient
import com.example.appreceitas.databinding.ActivityDetailsBinding
import com.example.appreceitas.model.Recipe
import com.example.appreceitas.repository.FavoriteManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.launch

class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityDetailsBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        setupBackButton()

        loadRecipeDetails()
    }

    private fun loadRecipeDetails() {

        val recipeId =
            intent.getIntExtra(
                "recipeId",
                0
            )

        lifecycleScope.launch {

            binding.progressBar.visibility =
                View.VISIBLE

            try {

                val recipe =
                    RetrofitClient.api.getRecipeDetails(

                        id = recipeId,

                        apiKey =
                            BuildConfig
                                .SPOONACULAR_API_KEY
                    )

                val favoriteManager =
                    FavoriteManager(
                        this@DetailsActivity
                    )

                // TÍTULO
                binding.textTitle.text =
                    recipe.title

                // IMAGEM
                Glide.with(this@DetailsActivity)
                    .load(recipe.image)
                    .into(binding.imageRecipe)

                // INGREDIENTES

                translateIngredients(
                    recipe.extendedIngredients
                )

                // INSTRUÇÕES
                val instructionsText =

                    cleanInstructions(
                        recipe.instructions
                    )

                translateInstructions(
                    instructionsText
                )

                // FAVORITOS
                var isFavorite =
                    favoriteManager.isFavorite(
                        recipe.id
                    )

                updateFavoriteIcon(
                    isFavorite
                )

                binding.buttonFavorite
                    .setOnClickListener {

                        val recipeToSave =
                            Recipe(

                                id = recipe.id,

                                title = recipe.title,

                                image = recipe.image
                            )

                        if (isFavorite) {

                            favoriteManager
                                .removeFavorite(
                                    recipe.id
                                )

                            Toast.makeText(
                                this@DetailsActivity,
                                "Receita removida dos favoritos",
                                Toast.LENGTH_SHORT
                            ).show()

                            isFavorite = false

                        } else {

                            favoriteManager
                                .saveFavorite(
                                    recipeToSave
                                )

                            Toast.makeText(
                                this@DetailsActivity,
                                "Receita adicionada aos favoritos ❤️",
                                Toast.LENGTH_SHORT
                            ).show()

                            isFavorite = true
                        }

                        updateFavoriteIcon(
                            isFavorite
                        )
                    }

                binding.progressBar.visibility =
                    View.GONE

            } catch (e: Exception) {

                binding.progressBar.visibility =
                    View.GONE

                Toast.makeText(
                    this@DetailsActivity,
                    "Erro ao carregar receita",
                    Toast.LENGTH_LONG
                ).show()

                e.printStackTrace()
            }
        }
    }

    // LIMPA HTML DAS INSTRUÇÕES
    private fun cleanInstructions(
        instructions: String?
    ): String {

        if (
            instructions.isNullOrEmpty()
        ) {

            return "Esta receita não possui modo de preparo disponível."
        }

        return Html.fromHtml(
            instructions,
            Html.FROM_HTML_MODE_COMPACT
        ).toString()
    }

    // TRADUZ E FORMATA INSTRUÇÕES
    private fun translateInstructions(
        text: String
    ) {

        binding.textInstructions.text =
            "Traduzindo modo de preparo..."

        val options =

            TranslatorOptions.Builder()

                .setSourceLanguage(
                    TranslateLanguage.ENGLISH
                )

                .setTargetLanguage(
                    TranslateLanguage.PORTUGUESE
                )

                .build()

        val translator =
            Translation.getClient(options)

        translator.downloadModelIfNeeded()

            .addOnSuccessListener {

                translator.translate(text)

                    .addOnSuccessListener { translatedText ->

                        val formattedText =

                            formatSteps(
                                translatedText
                            )

                        binding.textInstructions.text =
                            formattedText
                    }

                    .addOnFailureListener {

                        binding.textInstructions.text =
                            text
                    }
            }

            .addOnFailureListener {

                binding.textInstructions.text =
                    text
            }
    }

    // TRADUZ INGREDIENTES
    private fun translateIngredients(
        ingredients: List<com.example.appreceitas.model.Ingredient>
    ) {

        binding.textIngredients.text =
            "Traduzindo ingredientes..."

        val options =

            TranslatorOptions.Builder()

                .setSourceLanguage(
                    TranslateLanguage.ENGLISH
                )

                .setTargetLanguage(
                    TranslateLanguage.PORTUGUESE
                )

                .build()

        val translator =
            Translation.getClient(options)

        translator.downloadModelIfNeeded()

            .addOnSuccessListener {

                val translatedIngredients =
                    mutableListOf<String>()

                var translatedCount = 0

                ingredients.forEach { ingredient ->

                    val originalText =
                        ingredient.original

                    // PRESERVA NÚMEROS E MEDIDAS
                    val regex =

                        Regex(
                            """^([\d/.,]+)?\s*([a-zA-Z]+)?\s*(.*)$"""
                        )

                    val match =
                        regex.find(originalText)

                    val amount =
                        match?.groupValues?.get(1)
                            ?.trim()
                            ?: ""

                    val unit =
                        match?.groupValues?.get(2)
                            ?.trim()
                            ?: ""

                    val description =
                        match?.groupValues?.get(3)
                            ?.trim()
                            ?: originalText

                    // SE NÃO EXISTIR DESCRIÇÃO,
                    // A "UNIT" VIRA O INGREDIENTE
                    var finalUnit = unit
                    var finalDescription = description

                    if (
                        finalDescription.isEmpty()
                    ) {

                        finalDescription = finalUnit
                        finalUnit = ""
                    }

                    // DICIONÁRIO DE MEDIDAS
                    val unitDictionary = mapOf(

                        "slice" to "fatia",
                        "slices" to "fatias",

                        "cup" to "xícara",
                        "cups" to "xícaras",

                        "tablespoon" to "colher de sopa",
                        "tablespoons" to "colheres de sopa",

                        "teaspoon" to "colher de chá",
                        "teaspoons" to "colheres de chá",

                        "clove" to "dente",
                        "cloves" to "dentes",

                        "large" to "grandes",
                        "larges" to "grandes",

                        "fresh" to "frescos",

                        "inch" to "polegadas",
                        "inches" to "polegadas",

                        "whole" to "inteiro",

                        "package" to "pacote",

                        "block" to "bloco",

                        "strips" to "tiras",


                    )

                    val translatedUnit =

                        unitDictionary[
                            finalUnit.lowercase()
                        ] ?: unit

                    // TRADUZ SOMENTE DESCRIÇÃO
                    translator.translate(description)

                        .addOnSuccessListener { translatedDescription ->

                            val finalText =

                                buildString {

                                    append("• ")

                                    if (amount.isNotEmpty()) {

                                        append(amount)
                                        append(" ")
                                    }

                                    if (translatedUnit.isNotEmpty()) {

                                        append(translatedUnit)
                                        append(" ")
                                    }

                                    append(translatedDescription)
                                }

                            translatedIngredients.add(
                                finalText
                            )

                            translatedCount++

                            if (
                                translatedCount ==
                                ingredients.size
                            ) {

                                binding.textIngredients.text =

                                    translatedIngredients
                                        .joinToString("\n")
                            }
                        }

                        .addOnFailureListener {

                            translatedIngredients.add(
                                "• $originalText"
                            )

                            translatedCount++

                            if (
                                translatedCount ==
                                ingredients.size
                            ) {

                                binding.textIngredients.text =

                                    translatedIngredients
                                        .joinToString("\n")
                            }
                        }
                }
            }

            .addOnFailureListener {

                binding.textIngredients.text =
                    ingredients.joinToString("\n") {

                        "• ${it.original}"
                    }
            }
    }

    // ORGANIZA ETAPAS DO PREPARO
    private fun formatSteps(
        text: String
    ): String {

        val steps =

            text.split(".")

                .map { step ->

                    step.trim()
                }

                .filter { step ->

                    step.isNotEmpty()
                }

        return steps.mapIndexed { index, step ->

            "${index + 1}. $step."
        }

            .joinToString("\n\n")
    }

    private fun updateFavoriteIcon(
        isFavorite: Boolean
    ) {

        if (isFavorite) {

            binding.buttonFavorite
                .setImageResource(
                    R.drawable.ic_favorite
                )

        } else {

            binding.buttonFavorite
                .setImageResource(
                    R.drawable.ic_favorite_border
                )
        }
    }

    private fun setupBackButton() {

        binding.buttonBack
            .setOnClickListener {

                finish()
            }
    }
}