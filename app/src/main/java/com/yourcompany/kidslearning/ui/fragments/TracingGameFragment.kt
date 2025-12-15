package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.model.Letter
import com.yourcompany.kidslearning.utils.ProgressManager
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory

class TracingGameFragment : Fragment() {

    private lateinit var viewModel: LearningViewModel
    private var currentLanguage: String = ""
    private var allLetters: List<Letter> = emptyList()
    private var currentLetterIndex: Int = 0
    private lateinit var btnNextLetter: LinearLayout
    private lateinit var btnStartOver: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentLanguage = arguments?.getString("LANGUAGE_KEY") ?: "french"

        context?.let {
            currentLetterIndex = ProgressManager.getCurrentIndex(it, ProgressManager.getTracingKey(currentLanguage))
        }

        val database = AppDatabase.getDatabase(requireContext())
        val progressDao = database.progressDao()
        val jsonDataSource = JsonDataSource(requireContext())

        val factory = LearningViewModelFactory(jsonDataSource, progressDao)
        viewModel = ViewModelProvider(this, factory)[LearningViewModel::class.java]

        viewModel.loadLetters(currentLanguage).observe(this) { letters ->
            allLetters = letters
            loadCurrentLetter()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tracing_game_container, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnNextLetter = view.findViewById(R.id.btn_next_letter)
        btnStartOver = view.findViewById(R.id.btn_start_over)

        // Set Next button disabled initially
        btnNextLetter.isEnabled = false

        btnNextLetter.setOnClickListener {
            goToNextLetter()
        }

        btnStartOver.setOnClickListener {
            resetCurrentProgress()
        }

        view.findViewById<LinearLayout>(R.id.btn_back_to_home)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<LinearLayout>(R.id.btn_repeat_sound_container)?.setOnClickListener {
            (childFragmentManager.findFragmentById(R.id.tracing_fragment_container) as? TracingFragment)?.repeatSound()
        }

        view.findViewById<LinearLayout>(R.id.btn_erase_container)?.setOnClickListener {
            (childFragmentManager.findFragmentById(R.id.tracing_fragment_container) as? TracingFragment)?.clearTracingCanvas()
        }
    }

    private fun loadCurrentLetter() {
        if (allLetters.isEmpty()) return

        if (currentLetterIndex >= allLetters.size) {
            Toast.makeText(context, "Félicitations! Parcours terminé.", Toast.LENGTH_LONG).show()
            btnNextLetter.isEnabled = false
            return
        }

        val currentLetter = allLetters[currentLetterIndex]

        // Disable Next button when loading new letter
        btnNextLetter.isEnabled = false

        val tracingFragment = TracingFragment().apply {
            arguments = Bundle().apply {
                putParcelable("LETTER_OBJECT", currentLetter)
            }
        }

        tracingFragment.onLetterCompleted = {
            onTracingComplete(currentLetter)
        }

        childFragmentManager.beginTransaction()
            .replace(R.id.tracing_fragment_container, tracingFragment)
            .commit()
    }

    private fun onTracingComplete(completedLetter: Letter) {
        Toast.makeText(context, "Excellent! Lettre ${completedLetter.char} terminée", Toast.LENGTH_SHORT).show()
        btnNextLetter.isEnabled = true
    }

    private fun goToNextLetter() {
        currentLetterIndex++

        context?.let {
            ProgressManager.saveCurrentIndex(it, ProgressManager.getTracingKey(currentLanguage), currentLetterIndex)
        }

        loadCurrentLetter()
    }

    private fun resetCurrentProgress() {
        context?.let {
            ProgressManager.resetProgress(it, ProgressManager.getTracingKey(currentLanguage))
            currentLetterIndex = 0
            loadCurrentLetter()
            Toast.makeText(it, "Redémarrage!", Toast.LENGTH_SHORT).show()
        }
    }
}