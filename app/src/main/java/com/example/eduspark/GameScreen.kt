package com.example.eduspark

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GameScreen : AppCompatActivity() {
    private var wordAdapter: WordAdapter? = null
    private var currentWord: String? = null
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_screen)

        val viewPager = findViewById<ViewPager2>(R.id.viewpage)
        val btnNext = findViewById<Button>(R.id.btn_next)
        val btnPrev = findViewById<Button>(R.id.btn_prev)

        refresh()

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentWord = wordAdapter?.getWordAt(position)
                Log.d("DEBUG", "Kata di halaman $position: $currentWord")
            }
        })

        btnNext.setOnClickListener {
            checkAnswer(viewPager)
            nextPage(viewPager)
        }

        btnPrev.setOnClickListener {
            prevPage(viewPager)
        }
    }

    private fun refresh() {
        val viewPager = findViewById<ViewPager2>(R.id.viewpage)
        val sharedPreferences = getSharedPreferences("user_preferences", MODE_PRIVATE)
        val idgame = sharedPreferences.getInt("id", 0)

        GlobalScope.launch(Dispatchers.IO) {
            val connector = URL("http://10.0.2.2:5000/api/words/$idgame").openConnection() as HttpURLConnection
            val data = connector.inputStream.bufferedReader().readText()
            val response = JSONArray(data)

            GlobalScope.launch(Dispatchers.Main) {
                wordAdapter = WordAdapter(this@GameScreen, response)
                viewPager.adapter = wordAdapter

                if (response.length() > 0) {
                    currentWord = wordAdapter?.getWordAt(0)
                    Log.d("DEBUG", "Kata awal: $currentWord")
                }
            }
        }
    }

    private fun checkAnswer(viewPager: ViewPager2) {
        val userAnswer = findViewById<TextView>(R.id.et_game).text.toString().trim()
        if (currentWord != null) {
            if (userAnswer.equals(currentWord, ignoreCase = true)) {
                score += 10
                Toast.makeText(this, "Benar! Skor: $score", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Jawaban salah! Kata yang benar: $currentWord", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun prevPage(viewPager: ViewPager2) {
        val prevPage = viewPager.currentItem - 1
        if (prevPage >= 0) {
            viewPager.setCurrentItem(prevPage, true)
        }
    }

    private fun nextPage(viewPager: ViewPager2) {
        val nextPage = viewPager.currentItem + 1
        if (nextPage < (viewPager.adapter?.itemCount ?: 0)) {
            viewPager.setCurrentItem(nextPage, true)
        } else {
            val sharedPreferences = getSharedPreferences("game_data", MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.putInt("totalPoint", score)
            editor.apply()
            val intent = Intent(this, ScoreScreen::class.java)
            startActivity(intent)
        }
    }
}

class WordAdapter(fragmentActivity: FragmentActivity, private val dataWord: JSONArray) :
    FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return dataWord.length()
    }

    private fun shuffleString(input: String): String {
        return input.toList().shuffled().joinToString("")
    }

    override fun createFragment(position: Int): Fragment {
        val item = dataWord.getJSONObject(position)
        val word = item.getString("word")
        val shuffledWord = shuffleString(word)
        Log.d("DEBUG", "Adapter (Position $position): '$word'")

        return WordFragment.newInstance(
            shuffledWord,
            "http://10.0.2.2:5000/images/" + item.getString("image")
        )
    }

    fun getWordAt(position: Int): String {
        val word = dataWord.getJSONObject(position).getString("word").trim()
        Log.d("DEBUG", "Word from Adapter (Position $position): '$word'")
        return word
    }
}
