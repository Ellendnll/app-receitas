package com.example.appreceitas.ui.favorites

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appreceitas.adapter.RecipeAdapter
import com.example.appreceitas.databinding.ActivityFavoritesBinding
import com.example.appreceitas.repository.FavoriteManager
import com.example.appreceitas.ui.details.DetailsActivity
import com.example.appreceitas.ui.home.HomeActivity

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFavoritesBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupBackButton()

        loadFavorites()
    }

    private fun loadFavorites() {

        val favoriteManager =
            FavoriteManager(this)

        val favorites =
            favoriteManager.getFavorites()

        if (favorites.isEmpty()) {

            binding.textEmpty.visibility =
                android.view.View.VISIBLE

        } else {

            binding.textEmpty.visibility =
                android.view.View.GONE
        }

        binding.recyclerFavorites.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerFavorites.adapter =
            RecipeAdapter(favorites) { recipe ->

                val intent = Intent(
                    this,
                    DetailsActivity::class.java
                )

                intent.putExtra(
                    "recipeId",
                    recipe.id
                )

                startActivity(intent)
            }
    }

    private fun setupBackButton() {

        binding.buttonBack.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    HomeActivity::class.java
                )
            )

            finish()
        }
    }
}