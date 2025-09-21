package com.example.eduspark

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class WordFragment : Fragment() {
    private var word: String? = null
    private var imageUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            word = it.getString(ARG_WORD)
            imageUrl = it.getString(ARG_IMAGE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.item_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val wordText = view.findViewById<TextView>(R.id.tv_game)
        val image = view.findViewById<ImageView>(R.id.img_buah)

        wordText.text = word

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val connector = URL(imageUrl).openConnection() as HttpURLConnection
                connector.doInput = true
                connector.connect()
                val inputstream = connector.inputStream
                val bitmap = BitmapFactory.decodeStream(inputstream)

                withContext(Dispatchers.Main) {
                    image.setImageBitmap(bitmap)
                }
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    companion object {
        private const val ARG_WORD = "word"
        private const val ARG_IMAGE = "image"

        fun newInstance(word: String, imageUrl: String) =
            WordFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_WORD, word)
                    putString(ARG_IMAGE, imageUrl)
                }
            }
    }
}