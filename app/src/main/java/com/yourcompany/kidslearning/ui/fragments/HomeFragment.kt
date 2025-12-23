package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.DataSource
import com.yourcompany.kidslearning.data.model.Language
import com.yourcompany.kidslearning.utils.ProgressManager
import com.yourcompany.kidslearning.utils.SoundPlayer

class HomeFragment : Fragment() {

    private lateinit var soundPlayer: SoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundPlayer = SoundPlayer(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupNavigation(view)
        updateProgressDisplays(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { updateProgressDisplays(it) }
    }

    private fun setupNavigation(view: View) {
        view.findViewById<CardView>(R.id.card_french_letters)?.setOnClickListener {
            soundPlayer.playSound("click")
            navigateToAlphabet(Language.FRENCH)
        }
        
        view.findViewById<CardView>(R.id.card_french_words)?.setOnClickListener {
            soundPlayer.playSound("click")
            navigateToWordBuilding(Language.FRENCH)
        }
        
        view.findViewById<CardView>(R.id.card_arabic_letters)?.setOnClickListener {
            soundPlayer.playSound("click")
            navigateToAlphabet(Language.ARABIC)
        }
        
        view.findViewById<CardView>(R.id.card_arabic_words)?.setOnClickListener {
            soundPlayer.playSound("click")
            navigateToWordBuilding(Language.ARABIC)
        }
    }

    private fun updateProgressDisplays(view: View) {
        // French Letters Progress
        val frenchLettersProgress = ProgressManager.getCurrentIndex(
            requireContext(),
            ProgressManager.getTracingKey("french")
        )
        val frenchLettersTotal = DataSource.getFrenchLetters().size
        val frenchLettersPercent = ((frenchLettersProgress.coerceAtMost(frenchLettersTotal).toFloat() / frenchLettersTotal) * 100).toInt()
        view.findViewById<TextView>(R.id.progress_french_letters)?.text = "${frenchLettersPercent}%"

        // French Words Progress
        val frenchWordsProgress = ProgressManager.getCurrentIndex(
            requireContext(),
            ProgressManager.getSpellingKey("french")
        )
        val frenchWordsTotal = DataSource.getFrenchVocabulary().size
        val frenchWordsPercent = ((frenchWordsProgress.coerceAtMost(frenchWordsTotal).toFloat() / frenchWordsTotal) * 100).toInt()
        view.findViewById<TextView>(R.id.progress_french_words)?.text = "${frenchWordsPercent}%"

        // Arabic Letters Progress
        val arabicLettersProgress = ProgressManager.getCurrentIndex(
            requireContext(),
            ProgressManager.getTracingKey("arabic")
        )
        val arabicLettersTotal = DataSource.getArabicLetters().size
        val arabicLettersPercent = ((arabicLettersProgress.coerceAtMost(arabicLettersTotal).toFloat() / arabicLettersTotal) * 100).toInt()
        view.findViewById<TextView>(R.id.progress_arabic_letters)?.text = "${arabicLettersPercent}%"

        // Arabic Words Progress
        val arabicWordsProgress = ProgressManager.getCurrentIndex(
            requireContext(),
            ProgressManager.getSpellingKey("arabic")
        )
        val arabicWordsTotal = DataSource.getArabicVocabulary().size
        val arabicWordsPercent = ((arabicWordsProgress.coerceAtMost(arabicWordsTotal).toFloat() / arabicWordsTotal) * 100).toInt()
        view.findViewById<TextView>(R.id.progress_arabic_words)?.text = "${arabicWordsPercent}%"
    }

    private fun navigateToAlphabet(language: Language) {
        val fragment = AlphabetGridFragment.newInstance(language)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
    
    private fun navigateToWordBuilding(language: Language) {
        val fragment = WordBuildingFragment.newInstance(language)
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