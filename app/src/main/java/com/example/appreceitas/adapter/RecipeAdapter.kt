package com.example.appreceitas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appreceitas.R
import com.example.appreceitas.databinding.ItemRecipeBinding
import com.example.appreceitas.model.Recipe
import com.example.appreceitas.repository.FavoriteManager

class RecipeAdapter(

    private val recipes: List<Recipe>,

    private val onRecipeClick: (Recipe) -> Unit

) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(
        val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecipeViewHolder {

        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: RecipeViewHolder,
        position: Int
    ) {

        val recipe = recipes[position]

        val favoriteManager =
            FavoriteManager(holder.itemView.context)

        // VERIFICA SE É FAVORITO
        var isFavorite =
            favoriteManager.isFavorite(recipe.id)

        // DEFINE ÍCONE INICIAL
        if (isFavorite) {

            holder.binding.buttonFavorite.setImageResource(
                R.drawable.ic_favorite
            )

        } else {

            holder.binding.buttonFavorite.setImageResource(
                R.drawable.ic_favorite_border
            )
        }

        // TÍTULO
        holder.binding.textRecipeTitle.text =
            recipe.title

        // IMAGEM
        Glide.with(holder.itemView.context)
            .load(recipe.image)
            .into(holder.binding.imageRecipe)

        // CLIQUE NO CARD
        holder.itemView.setOnClickListener {

            onRecipeClick(recipe)
        }

        // CLIQUE FAVORITO
        holder.binding.buttonFavorite.setOnClickListener {

            if (isFavorite) {

                favoriteManager.removeFavorite(recipe.id)

                holder.binding.buttonFavorite.setImageResource(
                    R.drawable.ic_favorite_border
                )

                Toast.makeText(
                    holder.itemView.context,
                    "Receita removida dos favoritos",
                    Toast.LENGTH_SHORT
                ).show()

                isFavorite = false

            } else {

                favoriteManager.saveFavorite(recipe)

                holder.binding.buttonFavorite.setImageResource(
                    R.drawable.ic_favorite
                )

                Toast.makeText(
                    holder.itemView.context,
                    "Receita adicionada aos favoritos ❤️",
                    Toast.LENGTH_SHORT
                ).show()

                isFavorite = true
            }
        }
    }

    override fun getItemCount(): Int {

        return recipes.size
    }
}