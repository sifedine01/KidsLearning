package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.DataSource
import com.yourcompany.kidslearning.data.model.Language
import com.yourcompany.kidslearning.ui.adapters.LetterAdapter
import com.yourcompany.kidslearning.utils.SoundPlayer

class AlphabetGridFragment : Fragment() {

    private lateinit var letterAdapter: LetterAdapter
    private lateinit var language: Language
    private lateinit var soundPlayer: SoundPlayer

    companion object {
        fun newInstance(language: Language): AlphabetGridFragment {
            return AlphabetGridFragment().apply {
                arguments = Bundle().apply {
                    putString("LANGUAGE", language.name)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val languageStr = arguments?.getString("LANGUAGE") ?: "FRENCH"
        language = Language.valueOf(languageStr)
        soundPlayer = SoundPlayer(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_alphabet_grid, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupBackButton(view)
        setupRecyclerView(view)
        loadLetters()
    }

    private fun setupBackButton(view: View) {
        view.findViewById<ImageView>(R.id.btn_back)?.setOnClickListener {
            soundPlayer.playSound("click")
            parentFragmentManager.popBackStack()
        }
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.alphabet_grid)
        letterAdapter = LetterAdapter { letter ->
            soundPlayer.playSound("click")
            navigateToTracing(letter.id)
        }
        
        recyclerView.apply {
            layoutManager = GridLayoutManager(context, 4)
            adapter = letterAdapter
        }
    }

    private fun loadLetters() {
        val letters = when (language) {
            Language.FRENCH -> DataSource.getFrenchLetters()
            Language.ARABIC -> DataSource.getArabicLetters()
        }
        letterAdapter.submitList(letters)
    }

    private fun navigateToTracing(letterId: Int) {
        val fragment = TracingWithDrawerFragment.newInstance(language, letterId)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}