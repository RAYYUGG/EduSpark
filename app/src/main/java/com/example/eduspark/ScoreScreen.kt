package com.example.eduspark

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ScoreScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_score_screen)

        refresh()
        val scoretext = findViewById<TextView>(R.id.tv_score)
        val sharedPreferences = getSharedPreferences("game_data", MODE_PRIVATE)
        scoretext.text = sharedPreferences.getInt("totalPoint", 0).toString()

        val sharedPreferencesgame = getSharedPreferences("user_preferences", MODE_PRIVATE)
        val gameID = sharedPreferencesgame.getInt("id", 0)

        val nickname = findViewById<TextView>(R.id.et_nickname)

        val btnsubmit = findViewById<Button>(R.id.btn_submit)
        btnsubmit.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val connector = URL("http://10.0.2.2:5000/api/leaderboards").openConnection() as HttpURLConnection
                    val save = JSONObject().apply {
                        put("gameID", gameID)
                        put("nickname", nickname.text.toString())
                        put("totalPoint", scoretext.text)
                    }

                    connector.requestMethod = "POST"
                    connector.setRequestProperty("Content-Type", "application/json")
                    connector.doOutput = true
                    connector.outputStream.use { it.write(save.toString().toByteArray()) }

                    val response = connector.responseCode

                    withContext(Dispatchers.Main) {
                        if (response == HttpURLConnection.HTTP_OK) {
                            Toast.makeText(this@ScoreScreen, "Success save data $response", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@ScoreScreen, "Unsuccess save data $response", Toast.LENGTH_SHORT).show()
                        }
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@ScoreScreen, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    }

    private fun refresh() {
        val recyclerView = findViewById<RecyclerView>(R.id.rv_leaderboard)
        GlobalScope.launch(Dispatchers.IO) {
            val sharedPreferences = getSharedPreferences("user_preferences", MODE_PRIVATE)
            val idgame = sharedPreferences.getInt("id", 0)
            val connector = URL("http://10.0.2.2:5000/api/leaderboards/${idgame}").openConnection() as HttpURLConnection
            val data = connector.inputStream.bufferedReader().readText()
            val response = JSONArray(data)

            GlobalScope.launch(Dispatchers.Main) {
                recyclerView.adapter = LeaderAdapter(response, this@ScoreScreen)
                recyclerView.layoutManager = LinearLayoutManager(this@ScoreScreen)
            }
        }
    }

    class LeaderAdapter(val dataLeader: JSONArray, val scoreScreen: ScoreScreen): RecyclerView.Adapter<LeaderAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View, val scoreScreen: ScoreScreen): RecyclerView.ViewHolder(itemView) {
            fun bind(data: JSONObject) {
                val idtext = itemView.findViewById<TextView>(R.id.tv_id)
                val namatext = itemView.findViewById<TextView>(R.id.tv_namascore)
                val scoretext = itemView.findViewById<TextView>(R.id.score)

                idtext.text = data.getInt("id").toString()
                namatext.text = data.getString("nickname")
                scoretext.text = data.getInt("totalPoint").toString()
            }
        }
        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int,
        ): LeaderAdapter.ViewHolder {
            val Layout = LayoutInflater.from(parent.context).inflate(R.layout.item_score, parent, false)
            val View = ViewHolder(Layout, scoreScreen)
            return View
        }

        override fun onBindViewHolder(holder: LeaderAdapter.ViewHolder, position: Int) {
            val data = dataLeader.getJSONObject(position)
            holder.bind(data)
        }

        override fun getItemCount(): Int {
            return dataLeader.length()
        }

    }
}