package com.example.zd3_1_evsyukov

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley

class QuestsActivity : FragmentActivity() {

    val API_KEY = "ТВОЙ_КЛЮЧ_OMDB"
    lateinit var rec: RecyclerView
    val allMovies = ArrayList<Quests>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quests)

        rec = findViewById(R.id.recyclers)
        rec.layoutManager = GridLayoutManager(this, 3)

        val btnAction: Button = findViewById(R.id.ch_action)
        val btnComedy: Button = findViewById(R.id.ch_comedy)
        val btnDrama: Button = findViewById(R.id.ch_drama)
        val btnHorror: Button = findViewById(R.id.ch_horror)
        val searchInput: EditText = findViewById(R.id.search_input)

        // Переключение каналов (жанров)
        btnAction.setOnClickListener { loadMovies("Action") }
        btnComedy.setOnClickListener { loadMovies("Comedy") }
        btnDrama.setOnClickListener { loadMovies("Drama") }
        btnHorror.setOnClickListener { loadMovies("Horror") }

        // Поиск по названию фильма из загруженного списка
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                val filteredList = ArrayList<Quests>()

                for (movie in allMovies) {
                    if (movie.title.lowercase().contains(query)) {
                        filteredList.add(movie)
                    }
                }
                rec.adapter = QuestRecycler(this@QuestsActivity, filteredList)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // При открытии экрана загружаем первый канал
        loadMovies("Action")
    }

    // Загрузка фильмов с OMDb API по жанру
    fun loadMovies(genre: String) {
        val url = "https://omdbapi.com" + API_KEY + "&s=" + genre

        val request = JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                allMovies.clear()
                if (response.has("Search")) {
                    val jsonArray = response.getJSONArray("Search")
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        val id = item.getString("imdbID")
                        val title = item.getString("Title")
                        val year = item.getString("Year")
                        val poster = item.getString("Poster")

                        allMovies.add(Quests(id, poster, title, "Год: $year"))
                    }
                }
                rec.adapter = QuestRecycler(this, allMovies)
            },
            {
                Toast.makeText(this, "Ошибка загрузки API", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    // Открытие фрагмента с информацией о фильме
    fun openMovieFragment(movie: Quests) {
        val container = findViewById<View>(R.id.fragment_container)
        container.visibility = View.VISIBLE

        val bundle = Bundle()
        bundle.putString("imdbID", movie.imdbID)
        bundle.putString("apiKey", API_KEY)
        bundle.putString("title", movie.title)
        bundle.putString("poster", movie.image)

        val fragment = MovieDetailsFragment()
        fragment.arguments = bundle

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}