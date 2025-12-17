package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.database.ContentType
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.model.Vocabulary
import com.yourcompany.kidslearning.utils.SoundPlayer
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory

class WordBuildingFragment : Fragment() {

    private lateinit var viewModel: LearningViewModel
    private lateinit var soundPlayer: SoundPlayer
    
    private var language: String = "french"
    private var currentWord: Vocabulary? = null
    private var currentWordIndex = 0
    private var allWords: List<Vocabulary> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        language = arguments?.getString("LANGUAGE_KEY") ?: "french"

        val database = AppDatabase.getDatabase(requireContext())
        val progressDao = database.progressDao()
        val jsonDataSource = JsonDataSource(requireContext())

        val factory = LearningViewModelFactory(jsonDataSource, progressDao)
        viewModel = ViewModelProvider(this, factory)[LearningViewModel::class.java]
        soundPlayer = SoundPlayer(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_word_building, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupButtons(view)
        loadWords()
    }

    private fun setupButtons(view: View) {
        view.findViewById<ImageView>(R.id.btn_back)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }



        view.findViewById<androidx.cardview.widget.CardView>(R.id.btn_next)?.setOnClickListener {
            navigateToNextWord()
        }

        view.findViewById<androidx.cardview.widget.CardView>(R.id.btn_sound)?.setOnClickListener {
            currentWord?.let { word ->
                soundPlayer.playSound(word.imageFileName)
            }
        }

        // Setup letter buttons
        setupLetterButtons(view)
    }

    private fun setupLetterButtons(view: View) {
        val lettersContainer = view.findViewById<LinearLayout>(R.id.letters_container)
        
        for (i in 0 until lettersContainer.childCount) {
            val cardView = lettersContainer.getChildAt(i) as androidx.cardview.widget.CardView
            cardView.setOnClickListener {
                handleLetterClick(i)
            }
        }
    }

    private fun handleLetterClick(letterIndex: Int) {
        // Simple implementation - could be enhanced with drag and drop
        currentWord?.let { word ->
            if (letterIndex < word.word.length) {
                val letter = word.word[letterIndex]
                // Update UI to show letter placement
                // This is a simplified version - full implementation would handle word building logic
            }
        }
    }

    private fun loadWords() {
        viewModel.getAllVocabulary().observe(viewLifecycleOwner) { vocabulary ->
            val filteredWords = vocabulary.filter { it.language == language }
            allWords = filteredWords
            if (filteredWords.isNotEmpty()) {
                currentWord = filteredWords[currentWordIndex]
                updateWordDisplay()
            }
        }
    }

    private fun updateWordDisplay() {
        // Update the UI with current word
        // This would involve setting the word image, letters, etc.
        // Implementation depends on the specific UI components in the layout
    }

    private fun navigateToNextWord() {
        if (currentWordIndex < allWords.size - 1) {
            // Mark current word as completed
            currentWord?.let { word ->
                viewModel.markWordCompleted(word.id, language, ContentType.WORD)
            }
            
            currentWordIndex++
            currentWord = allWords[currentWordIndex]
            updateWordDisplay()
        } else {
            // All words completed, go back to home
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}