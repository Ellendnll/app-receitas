package com.example.appreceitas.ui.details

import com.example.appreceitas.R
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.appreceitas.api.RetrofitClient
import com.example.appreceitas.databinding.ActivityDetailsBinding
import com.example.appreceitas.model.Recipe
import com.example.appreceitas.repository.FavoriteManager
import kotlinx.coroutines.launch
import com.example.appreceitas.BuildConfig


class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailsBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupBackButton()

        loadRecipeDetails()
    }

    private fun loadRecipeDetails() {

        val recipeId =
            intent.getIntExtra("recipeId", 0)

        lifecycleScope.launch {

            binding.progressBar.visibility =
                View.VISIBLE

            try {

                val recipe =
                    RetrofitClient.api.getRecipeDetails(

                        id = recipeId,

                        apiKey = BuildConfig.SPOONACULAR_API_KEY
                    )

                val favoriteManager =
                    FavoriteManager(this@DetailsActivity)

                // TÍTULO
                binding.textTitle.text =
                    recipe.title

                // IMAGEM
                Glide.with(this@DetailsActivity)
                    .load(recipe.image)
                    .into(binding.imageRecipe)

                // INGREDIENTES
                val ingredientsText =
                    recipe.extendedIngredients.joinToString("\n") {

                        "• ${it.original}"
                    }

                binding.textIngredients.text =
                    ingredientsText

                // INSTRUÇÕES
                binding.textInstructions.text =

                    Html.fromHtml(
                        recipe.instructions
                            ?: "Modo de preparo não disponível.",
                        Html.FROM_HTML_MODE_COMPACT
                    )

                // VERIFICA FAVORITO
                var isFavorite =
                    favoriteManager.isFavorite(recipe.id)

                // DEFINE ÍCONE INICIAL
                if (isFavorite) {

                    binding.buttonFavorite.setImageResource(
                        R.drawable.ic_favorite
                    )

                } else {

                    binding.buttonFavorite.setImageResource(
                        R.drawable.ic_favorite_border
                    )
                }

                binding.progressBar.visibility =
                    View.GONE

                // CLIQUE FAVORITO
                binding.buttonFavorite.setOnClickListener {

                    val recipeToSave = Recipe(

                        id = recipe.id,

                        title = recipe.title,

                        image = recipe.image
                    )

                    if (isFavorite) {

                        favoriteManager.removeFavorite(recipe.id)

                        binding.buttonFavorite.setImageResource(
                            R.drawable.ic_favorite_border
                        )

                        Toast.makeText(
                            this@DetailsActivity,
                            "Receita removida dos favoritos",
                            Toast.LENGTH_SHORT
                        ).show()

                        isFavorite = false

                    } else {

                        favoriteManager.saveFavorite(recipeToSave)

                        binding.buttonFavorite.setImageResource(
                            R.drawable.ic_favorite
                        )

                        Toast.makeText(
                            this@DetailsActivity,
                            "Receita adicionada aos favoritos ❤️",
                            Toast.LENGTH_SHORT
                        ).show()

                        isFavorite = true
                    }
                }

            } catch (e: Exception) {

                binding.progressBar.visibility =
                    View.GONE

                Toast.makeText(
                    this@DetailsActivity,
                    "Erro ao carregar detalhes",
                    Toast.LENGTH_SHORT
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
}