package com.gerson.appahorrape.data.model

enum class HomeCategoryShortcut(
    val id: String,
    val displayName: String,
    val searchTerms: List<String>
) {
    FRUITS_AND_VEGETABLES(
        id = "fruits_and_vegetables",
        displayName = "Frutas y Verduras",
        searchTerms = listOf(
            "fruta",
            "verdura",
            "manzana",
            "platano",
            "papa",
            "tomate",
            "cebolla",
            "lechuga"
        )
    ),
    PETS(
        id = "pets",
        displayName = "Mascotas",
        searchTerms = listOf(
            "mascota",
            "perro",
            "gato",
            "alimento mascota",
            "comida perro",
            "comida gato"
        )
    ),
    DRINKS(
        id = "drinks",
        displayName = "Bebidas",
        searchTerms = listOf(
            "bebida",
            "agua",
            "gaseosa",
            "jugo",
            "refresco"
        )
    ),
    DAIRY(
        id = "dairy",
        displayName = "Lacteos",
        searchTerms = listOf(
            "lacteo",
            "leche",
            "yogurt",
            "queso",
            "mantequilla"
        )
    ),
    CLEANING(
        id = "cleaning",
        displayName = "Limpieza",
        searchTerms = listOf(
            "limpieza",
            "detergente",
            "lejia",
            "lavavajilla",
            "desinfectante"
        )
    ),
    PERSONAL_CARE(
        id = "personal_care",
        displayName = "Cuidado Personal",
        searchTerms = listOf(
            "cuidado personal",
            "jabon",
            "shampoo",
            "pasta dental",
            "desodorante"
        )
    ),
    BAKERY(
        id = "bakery",
        displayName = "Panaderia",
        searchTerms = listOf(
            "panaderia",
            "pan",
            "tostada",
            "galleta",
            "bizcocho"
        )
    ),
    MEATS(
        id = "meats",
        displayName = "Carnes y Embutidos",
        searchTerms = listOf(
            "carne",
            "embutido",
            "pollo",
            "res",
            "jamon",
            "salchicha"
        )
    ),
    SNACKS(
        id = "snacks",
        displayName = "Snacks",
        searchTerms = listOf(
            "snack",
            "papas",
            "galleta",
            "chocolate",
            "chisito"
        )
    ),
    FROZEN(
        id = "frozen",
        displayName = "Congelados",
        searchTerms = listOf(
            "congelado",
            "helado",
            "hamburguesa congelada",
            "pollo congelado"
        )
    );

    companion object {
        fun fromId(id: String?): HomeCategoryShortcut? {
            return entries.firstOrNull { it.id == id }
        }
    }
}
