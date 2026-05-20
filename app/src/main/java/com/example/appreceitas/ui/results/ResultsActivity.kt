package com.example.appreceitas.ui.results

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appreceitas.adapter.RecipeAdapter
import com.example.appreceitas.api.RetrofitClient
import com.example.appreceitas.databinding.ActivityResultsBinding
import kotlinx.coroutines.launch
import android.content.Intent
import com.example.appreceitas.ui.details.DetailsActivity
import com.example.appreceitas.R
import com.example.appreceitas.ui.favorites.FavoritesActivity
import com.example.appreceitas.ui.home.HomeActivity
import com.example.appreceitas.BuildConfig
import com.example.appreceitas.repository.IngredientTranslator
import com.example.appreceitas.repository.TranslationResult

class ResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityResultsBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupBackButton()

        setupBottomNavigation()

        loadRecipes()
    }

    private fun loadRecipes() {

        val ingredients =
            intent.getStringExtra("ingredients")
                ?: ""

        lifecycleScope.launch {

            binding.progressBar.visibility =
                android.view.View.VISIBLE

            try {

                // TRADUZ INGREDIENTES
                val translationResult =

                    IngredientTranslator.translateIngredients(
                        ingredients
                    )

                val translatedIngredients =
                    translationResult.translatedIngredients

                // MOSTRA INGREDIENTES INVÁLIDOS
                if (
                    translationResult.invalidIngredients.isNotEmpty()
                ) {

                    Toast.makeText(
                        this@ResultsActivity,

                        "Ingredientes não reconhecidos: ${
                            translationResult.invalidIngredients
                                .joinToString(", ")
                        }",

                        Toast.LENGTH_LONG
                    ).show()
                }

                // EVITA BUSCA VAZIA
                if (translatedIngredients.isEmpty()) {

                    binding.progressBar.visibility =
                        android.view.View.GONE

                    Toast.makeText(
                        this@ResultsActivity,
                        "Nenhum ingrediente válido encontrado",
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                // BUSCA RECEITAS
                val recipes =

                    RetrofitClient.api
                        .getRecipesByIngredients(

                            ingredients =
                                translatedIngredients,

                            apiKey =
                                BuildConfig
                                    .SPOONACULAR_API_KEY
                        )

                binding.recyclerRecipes.layoutManager =
                    LinearLayoutManager(
                        this@ResultsActivity
                    )

                binding.recyclerRecipes.adapter =
                    RecipeAdapter(recipes) { recipe ->

                        val intent = Intent(
                            this@ResultsActivity,
                            DetailsActivity::class.java
                        )

                        intent.putExtra(
                            "recipeId",
                            recipe.id
                        )

                        startActivity(intent)
                    }

                binding.progressBar.visibility =
                    android.view.View.GONE

            } catch (e: Exception) {

                binding.progressBar.visibility =
                    android.view.View.GONE

                Toast.makeText(
                    this@ResultsActivity,
                    "Erro: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                e.printStackTrace()
            }
        }
    }

    private fun setupBackButton() {

        binding.buttonBack.setOnClickListener {
            finish()
        }
    }

    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId =
            R.id.menuHome

        binding.bottomNavigation.setOnItemSelectedListener {

            when(it.itemId) {

                R.id.menuFavorites -> {

                    startActivity(
                        Intent(
                            this,
                            FavoritesActivity::class.java
                        )
                    )

                    true
                }

                R.id.menuHome -> {

                    startActivity(
                        Intent(
                            this,
                            HomeActivity::class.java
                        )
                    )

                    finish()

                    true
                }

                R.id.menuProfile -> {

                    Toast.makeText(
                        this,
                        "Perfil em breve 👤",
                        Toast.LENGTH_SHORT
                    ).show()

                    true
                }

                else -> false
            }
        }
    }

}