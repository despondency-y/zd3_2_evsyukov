package com.example.zd3_1_evsyukov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.bumptech.glide.Glide

class MovieDetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_movie_details, container, false)

        val imdbId = arguments?.getString("imdbID")
        val apiKey = arguments?.getString("apiKey")
        val title = arguments?.getString("title")
        val poster = arguments?.getString("poster")

        val titleView: TextView = view.findViewById(R.id.detail_title)
        val infoView: TextView = view.findViewById(R.id.detail_info)
        val plotView: TextView = view.findViewById(R.id.detail_plot)
        val posterView: ImageView = view.findViewById(R.id.detail_poster)
        val closeBtn: Button = view.findViewById(R.id.btn_close_fragment)

        titleView.text = title
        Glide.with(this).load(poster).into(posterView)


        val url = "https://omdbapi.com" + apiKey + "&i=" + imdbId

        val request = JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                val year = response.getString("Year")
                val genre = response.getString("Genre")
                val rating = response.getString("imdbRating")
                val plot = response.getString("Plot")

                infoView.text = "$year | $genre | Рейтинг IMDb: $rating"
                plotView.text = plot
            },
            {
                plotView.text = "Ошибка загрузки описания"
            }
        )
        Volley.newRequestQueue(requireContext()).add(request)


        closeBtn.setOnClickListener {
            parentFragmentManager.beginTransaction().remove(this).commit()
            activity?.findViewById<View>(R.id.fragment_container)?.visibility = View.GONE
        }

        return view
    }
}