package com.example.appreceitas.repository

import java.text.Normalizer

object IngredientTranslator {

    private val translations = mapOf(

        // VEGETAIS
        "tomate" to "tomato",
        "tomates" to "tomato",

        "cebola" to "onion",
        "cebola roxa" to "red onion",
        "cebolas" to "onion",

        "alho" to "garlic",
        "alhos" to "garlic",

        "batata" to "potato",
        "batatas" to "potato",

        "batata doce" to "sweet potato",

        "cenoura" to "carrot",
        "cenouras" to "carrot",

        "pepino" to "cucumber",

        "alface" to "lettuce",

        "brocolis" to "broccoli",
        "brócolis" to "broccoli",

        "milho" to "corn",

        "ervilha" to "peas",

        "espinafre" to "spinach",

        "abobrinha" to "zucchini",

        "pimentao" to "bell pepper",
        "pimentão" to "bell pepper",

        "cogumelo" to "mushroom",
        "cogumelos" to "mushroom",

        // FRUTAS
        "banana" to "banana",
        "maca" to "apple",
        "maçã" to "apple",

        "limao" to "lemon",
        "limão" to "lemon",

        "laranja" to "orange",

        "morango" to "strawberry",

        "uva" to "grape",

        "abacaxi" to "pineapple",

        // CARNES
        "frango" to "chicken",

        "carne" to "meat",

        "carne moida" to "ground beef",
        "carne moída" to "ground beef",

        "bife" to "steak",

        "porco" to "pork",

        "costela" to "ribs",

        "bacon" to "bacon",

        "presunto" to "ham",

        "calabresa" to "sausage",

        "linguica" to "sausage",
        "linguiça" to "sausage",

        "peixe" to "fish",

        "atum" to "tuna",

        "camarao" to "shrimp",
        "camarão" to "shrimp",

        // LATICÍNIOS
        "queijo" to "cheese",

        "queijo parmesao" to "parmesan cheese",
        "queijo parmesão" to "parmesan cheese",

        "mussarela" to "mozzarella",
        "muçarela" to "mozzarella",

        "leite" to "milk",

        "creme de leite" to "cream",

        "requeijao" to "cream cheese",
        "requeijão" to "cream cheese",

        "iogurte" to "yogurt",

        "manteiga" to "butter",

        "ovo" to "egg",
        "ovos" to "egg",

        // GRÃOS E MASSAS
        "arroz" to "rice",

        "feijao" to "beans",
        "feijão" to "beans",

        "macarrao" to "pasta",
        "macarrão" to "pasta",

        "espaguete" to "spaghetti",

        "lasanha" to "lasagna",

        "farinha" to "flour",

        "aveia" to "oats",

        "pao" to "bread",
        "pão" to "bread",

        "torrada" to "toast",

        // TEMPEROS
        "sal" to "salt",

        "acucar" to "sugar",
        "açúcar" to "sugar",

        "pimenta" to "pepper",

        "oregano" to "oregano",
        "orégano" to "oregano",

        "salsa" to "parsley",

        "cebolinha" to "green onion",

        "manjericao" to "basil",
        "manjericão" to "basil",

        "canela" to "cinnamon",

        "paprica" to "paprika",
        "páprica" to "paprika",

        // ÓLEOS E MOLHOS
        "azeite" to "olive oil",

        "oleo" to "oil",
        "óleo" to "oil",

        "molho de tomate" to "tomato sauce",

        "ketchup" to "ketchup",

        "mostarda" to "mustard",

        "maionese" to "mayonnaise",

        "shoyu" to "soy sauce",

        // DOCES
        "chocolate" to "chocolate",

        "cacau" to "cocoa",

        "leite condensado" to "condensed milk",

        "granulado" to "sprinkles"
    )

    fun translateIngredients(
        ingredients: String
    ): TranslationResult {

        val translatedList =
            mutableListOf<String>()

        val invalidList =
            mutableListOf<String>()

        ingredients
            .split(",")

            .forEach { ingredient ->

                val normalized =
                    normalizeText(ingredient)

                val translated =
                    translations[normalized]

                if (translated != null) {

                    translatedList.add(translated)

                } else {

                    invalidList.add(
                        ingredient.trim()
                    )
                }
            }

        return TranslationResult(

            translatedIngredients =
                translatedList.joinToString(","),

            invalidIngredients =
                invalidList
        )
    }

    private fun normalizeText(
        text: String
    ): String {

        return Normalizer.normalize(
            text,
            Normalizer.Form.NFD
        )
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase()
            .trim()
    }
}