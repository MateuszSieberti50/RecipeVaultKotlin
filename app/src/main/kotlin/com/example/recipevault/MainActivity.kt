package com.example.recipevault

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class MainActivity : Activity() {
    private val recipes = ArrayList<Recipe>()
    private var selectedImageUri: Uri? = null
    private var selectedImagePreview: ImageView? = null
    private var currentScreen = Screen.LIST

    private enum class Screen {
        LIST,
        ADD,
        DETAILS
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadRecipes()
        showRecipeList()
    }

    private fun showRecipeList() {
        currentScreen = Screen.LIST
        selectedImageUri = null
        selectedImagePreview = null

        val root = baseLayout()

        val title = titleText("Recipe Vault")
        root.addView(title)

        val subtitle = normalText("Twoja prosta książka z przepisami kulinarnymi.")
        subtitle.gravity = Gravity.CENTER
        root.addView(subtitle)

        val addButton = Button(this)
        addButton.text = "Dodaj nowy przepis"
        root.addView(addButton)

        if (recipes.isEmpty()) {
            val emptyText = normalText("Nie masz jeszcze żadnych przepisów. Kliknij przycisk wyżej i dodaj pierwszy przepis.")
            emptyText.setPadding(0, dp(22), 0, 0)
            root.addView(emptyText)
        } else {
            val listView = ListView(this)
            val listItems = ArrayList<String>()

            for (recipe in recipes) {
                listItems.add(recipe.title + "\n" + makeShort(recipe.ingredients))
            }

            val adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listItems)
            listView.adapter = adapter
            root.addView(
                listView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            )

            listView.setOnItemClickListener { _, _, position, _ ->
                showRecipeDetails(position)
            }
        }

        addButton.setOnClickListener {
            showAddRecipeForm()
        }

        setContentView(root)
    }

    private fun showAddRecipeForm() {
        currentScreen = Screen.ADD
        selectedImageUri = null

        val scrollView = ScrollView(this)
        val root = baseLayout()
        scrollView.addView(root)

        root.addView(titleText("Nowy przepis"))

        selectedImagePreview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setImageResource(android.R.drawable.ic_menu_gallery)
        }
        root.addView(
            selectedImagePreview,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(220)
            )
        )

        val chooseImageButton = Button(this)
        chooseImageButton.text = "Wybierz zdjęcie"
        root.addView(chooseImageButton)

        val titleInput = EditText(this)
        titleInput.hint = "Nazwa przepisu, np. Naleśniki"
        titleInput.setSingleLine(false)
        root.addView(titleInput)

        val ingredientsInput = EditText(this)
        ingredientsInput.hint = "Składniki, najlepiej każdy od nowej linijki"
        ingredientsInput.minLines = 5
        ingredientsInput.gravity = Gravity.TOP
        root.addView(ingredientsInput)

        val descriptionInput = EditText(this)
        descriptionInput.hint = "Opis przygotowania"
        descriptionInput.minLines = 6
        descriptionInput.gravity = Gravity.TOP
        root.addView(descriptionInput)

        val saveButton = Button(this)
        saveButton.text = "Zapisz przepis"
        root.addView(saveButton)

        val backButton = Button(this)
        backButton.text = "Wróć bez zapisywania"
        root.addView(backButton)

        chooseImageButton.setOnClickListener {
            openImagePicker()
        }

        saveButton.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val ingredients = ingredientsInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()

            if (title.isEmpty()) {
                toast("Wpisz nazwę przepisu")
                return@setOnClickListener
            }

            if (ingredients.isEmpty()) {
                toast("Wpisz składniki")
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                toast("Wpisz opis przygotowania")
                return@setOnClickListener
            }

            val imageUriText = selectedImageUri?.toString().orEmpty()
            recipes.add(Recipe(title, ingredients, description, imageUriText))
            saveRecipes()
            toast("Zapisano przepis")
            showRecipeList()
        }

        backButton.setOnClickListener {
            showRecipeList()
        }

        setContentView(scrollView)
    }

    private fun showRecipeDetails(index: Int) {
        if (index < 0 || index >= recipes.size) {
            showRecipeList()
            return
        }

        currentScreen = Screen.DETAILS
        val recipe = recipes[index]

        val scrollView = ScrollView(this)
        val root = baseLayout()
        scrollView.addView(root)

        root.addView(titleText(recipe.title))

        if (recipe.imageUri.isNotEmpty()) {
            val imageView = ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.CENTER_CROP
                try {
                    setImageURI(Uri.parse(recipe.imageUri))
                } catch (_: Exception) {
                    setImageResource(android.R.drawable.ic_menu_report_image)
                }
            }
            root.addView(
                imageView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(260)
                )
            )
        }

        root.addView(sectionHeader("Składniki"))
        root.addView(normalText(recipe.ingredients))

        root.addView(sectionHeader("Przygotowanie"))
        root.addView(normalText(recipe.description))

        val deleteButton = Button(this)
        deleteButton.text = "Usuń przepis"
        root.addView(deleteButton)

        val backButton = Button(this)
        backButton.text = "Wróć do listy"
        root.addView(backButton)

        deleteButton.setOnClickListener {
            if (index >= 0 && index < recipes.size) {
                recipes.removeAt(index)
                saveRecipes()
                toast("Usunięto przepis")
            }
            showRecipeList()
        }

        backButton.setOnClickListener {
            showRecipeList()
        }

        setContentView(scrollView)
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        val imageUri = data?.data
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && imageUri != null) {
            selectedImageUri = imageUri

            try {
                val flags = ((data?.flags ?: 0) and Intent.FLAG_GRANT_READ_URI_PERMISSION)
                contentResolver.takePersistableUriPermission(imageUri, flags)
            } catch (_: Exception) {
                // Nie każdy picker wspiera stałe uprawnienia. Aplikacja dalej działa bez wywalania błędu.
            }

            selectedImagePreview?.setImageURI(imageUri)
        }
    }

    private fun saveRecipes() {
        val array = JSONArray()

        for (recipe in recipes) {
            val jsonObject = JSONObject()
            try {
                jsonObject.put("title", recipe.title)
                jsonObject.put("ingredients", recipe.ingredients)
                jsonObject.put("description", recipe.description)
                jsonObject.put("imageUri", recipe.imageUri)
                array.put(jsonObject)
            } catch (_: JSONException) {
                toast("Błąd zapisu przepisu")
            }
        }

        val preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        preferences.edit().putString(KEY_RECIPES, array.toString()).apply()
    }

    private fun loadRecipes() {
        val preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val json = preferences.getString(KEY_RECIPES, "[]") ?: "[]"
        recipes.clear()

        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val jsonObject = array.getJSONObject(i)
                recipes.add(
                    Recipe(
                        jsonObject.optString("title", "Bez nazwy"),
                        jsonObject.optString("ingredients", ""),
                        jsonObject.optString("description", ""),
                        jsonObject.optString("imageUri", "")
                    )
                )
            }
        } catch (_: JSONException) {
            preferences.edit().remove(KEY_RECIPES).apply()
            toast("Dane były uszkodzone, więc wyczyszczono zapisane przepisy")
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (currentScreen == Screen.ADD || currentScreen == Screen.DETAILS) {
            showRecipeList()
        } else {
            super.onBackPressed()
        }
    }

    private fun baseLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
    }

    private fun titleText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 28f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(12))
        }
    }

    private fun sectionHeader(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 22f
            setPadding(0, dp(20), 0, dp(6))
        }
    }

    private fun normalText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 17f
            setPadding(0, dp(4), 0, dp(10))
        }
    }

    private fun makeShort(text: String): String {
        val cleanText = text.replace("\n", ", ")
        return if (cleanText.length > 75) {
            cleanText.substring(0, 75) + "..."
        } else {
            cleanText
        }
    }

    private fun dp(value: Int): Int {
        val density = resources.displayMetrics.density
        return (value * density + 0.5f).toInt()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private data class Recipe(
        val title: String,
        val ingredients: String,
        val description: String,
        val imageUri: String
    )

    companion object {
        private const val PICK_IMAGE_REQUEST = 1001
        private const val PREFS_NAME = "recipe_vault_storage"
        private const val KEY_RECIPES = "recipes_json"
    }
}
