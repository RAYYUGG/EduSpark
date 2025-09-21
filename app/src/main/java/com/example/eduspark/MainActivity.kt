package com.example.eduspark

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        refresh()
    }

    private fun refresh() {
        val recyclerView = findViewById<RecyclerView>(R.id.rv_home)
        GlobalScope.launch(Dispatchers.IO) {
            val connector = URL("http://10.0.2.2:5000/api/games").openConnection() as HttpURLConnection
            val data = connector.inputStream.bufferedReader().readText()
            val response = JSONArray(data)

            GlobalScope.launch(Dispatchers.Main) {
                recyclerView.adapter = GameAdapter(response, this@MainActivity)
                recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
            }
        }
    }

    class GameAdapter(val dataGame: JSONArray, val mainActivity: MainActivity): RecyclerView.Adapter<GameAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View, val mainActivity: MainActivity): RecyclerView.ViewHolder(itemView) {
            fun bind(data: JSONObject) {
                val gametext = itemView.findViewById<TextView>(R.id.tv_gamescreen)
                val typetext = itemView.findViewById<TextView>(R.id.tv_type)
                val playertext = itemView.findViewById<TextView>(R.id.tv_player)
                val card = itemView.findViewById<CardView>(R.id.card)

                val idgame = data.getInt("id")
                gametext.text = data.getString("name")
                typetext.text = data.getString("category")
                playertext.text = data.getInt("totalPlayer").toString() + " " + "Players"

                card.setOnClickListener {
                    val intent = Intent(itemView.context, GameScreen::class.java)
                    itemView.context.startActivity(intent)
                    val sharedPreferences = itemView.context.getSharedPreferences("user_preferences", MODE_PRIVATE)
                    val editor = sharedPreferences.edit()
                    editor.putInt("id", idgame)
                    editor.apply()
                }
            }
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameAdapter.ViewHolder {
            val Layout = LayoutInflater.from(parent.context).inflate(R.layout.item_home, parent, false)
            val View = ViewHolder(Layout, mainActivity)
            return View
        }

        override fun onBindViewHolder(holder: GameAdapter.ViewHolder, position: Int) {
            val item = dataGame.getJSONObject(position)
            holder.bind(item)
        }

        override fun getItemCount(): Int {
            return dataGame.length()
        }

    }
}