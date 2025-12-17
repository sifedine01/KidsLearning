package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.yourcompany.kidslearning.R

class SimpleHomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Simple click listeners without complex logic
        view.findViewById<CardView>(R.id.card_french_letters)?.setOnClickListener {
            Toast.makeText(context, "French Letters clicked!", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<CardView>(R.id.card_french_words)?.setOnClickListener {
            Toast.makeText(context, "French Words clicked!", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<CardView>(R.id.card_arabic_letters)?.setOnClickListener {
            Toast.makeText(context, "Arabic Letters clicked!", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<CardView>(R.id.card_arabic_words)?.setOnClickListener {
            Toast.makeText(context, "Arabic Words clicked!", Toast.LENGTH_SHORT).show()
        }
    }
}