package com.example.appreceitas.ui.home

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.appreceitas.databinding.ActivityHomeBinding
import android.content.Intent
import com.example.appreceitas.ui.results.ResultsActivity
import com.example.appreceitas.ui.favorites.FavoritesActivity
import com.example.appreceitas.R
import com.google.android.material.chip.Chip
import android.view.ViewGroup

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    // Lista de ingredientes
    private val ingredientsList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupBottomNavigation()

        setupClicks()
    }

    private fun setupClicks() {

        // BOTÃO ADICIONAR
        binding.buttonAdd.setOnClickListener {

            val input =
                binding.editIngredient.text
                    .toString()
                    .trim()

            // Verifica se está vazio
            if (input.isEmpty()) {

                Toast.makeText(
                    this,
                    "Digite um ingrediente",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Divide ingredientes por vírgula
                val ingredients =

                    input.split(",")

                        .map { ingredient ->

                            ingredient.trim()
                        }

                        .filter { ingredient ->

                            ingredient.isNotEmpty()
                        }

                var addedCount = 0

                val repeatedIngredients =
                    mutableListOf<String>()

                // Processa cada ingrediente
                ingredients.forEach { ingredient ->

                    // Evita repetidos
                    if (
                        !ingredientsList.contains(
                            ingredient
                        )
                    ) {

                        ingredientsList.add(
                            ingredient
                        )

                        addedCount++

                    } else {

                        repeatedIngredients.add(
                            ingredient
                        )
                    }
                }

                // Atualiza chips
                updateIngredientsChips()

                // Limpa campo
                binding.editIngredient.text?.clear()

                // Feedback de sucesso
                if (addedCount > 0) {

                    Toast.makeText(
                        this,

                        "$addedCount ingrediente(s) adicionado(s)",

                        Toast.LENGTH_SHORT
                    ).show()
                }

                // Feedback ingredientes repetidos
                if (repeatedIngredients.isNotEmpty()) {

                    Toast.makeText(
                        this,

                        "Já adicionados: ${
                            repeatedIngredients.joinToString(", ")
                        }",

                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // BOTÃO BUSCAR
        binding.buttonSearch.setOnClickListener {

            if (ingredientsList.isEmpty()) {

                Toast.makeText(
                    this,
                    "Adicione ingredientes primeiro",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val ingredientsString =
                    ingredientsList.joinToString(",")

                val intent = Intent(
                    this,
                    ResultsActivity::class.java
                )

                intent.putExtra(
                    "ingredients",
                    ingredientsString
                )

                startActivity(intent)
            }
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

                    finish()

                    true
                }

                R.id.menuHome -> {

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

    private fun updateIngredientsChips() {

        // Limpa chips antigos
        binding.chipGroupIngredients.removeAllViews()

        // Cria chips novos
        ingredientsList.forEach { ingredient ->

            val chip = Chip(this)

            chip.setChipBackgroundColorResource(
                R.color.green_primary
            )

            chip.setTextColor(resources.getColor(R.color.white))

            chip.setCloseIconTintResource(R.color.white)

            chip.text = ingredient

            chip.setChipBackgroundColorResource(
                R.color.green_light
            )

            chip.setTextColor(
                resources.getColor(R.color.green_dark)
            )

            chip.chipCornerRadius = 40f

            chip.chipStrokeWidth = 0f

            chip.textSize = 14f

            chip.setEnsureMinTouchTargetSize(false)

            chip.closeIconTint =
                android.content.res.ColorStateList.valueOf(
                    resources.getColor(R.color.green_dark)
                )

            // Mostra botão X
            chip.isCloseIconVisible = true

            // Remove ingrediente
            chip.setOnCloseIconClickListener {

                ingredientsList.remove(ingredient)

                updateIngredientsChips()
            }

            val params =
                chip.layoutParams as? ViewGroup.MarginLayoutParams
                    ?: ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )

            params.setMargins(8, 8, 8, 8)

            chip.layoutParams = params

            // Adiciona chip na tela
            binding.chipGroupIngredients.addView(chip)
        }
    }
}