package com.yourcompany.kidslearning.ui.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.database.ContentType
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.model.Letter
import com.yourcompany.kidslearning.data.model.Vocabulary
import com.yourcompany.kidslearning.utils.SoundPlayer
import com.yourcompany.kidslearning.utils.ProgressManager
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory
import com.google.android.flexbox.FlexboxLayout
import android.widget.Button
import android.graphics.drawable.GradientDrawable
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class SpellingFragment : Fragment() {

    private lateinit var viewModel: LearningViewModel
    private lateinit var soundPlayer: SoundPlayer
    private lateinit var lettersContainer: FlexboxLayout
    private lateinit var wordInputDisplay: TextView
    private lateinit var btnNext: LinearLayout
    private lateinit var wordImageLarge: ImageView
    private lateinit var btnBack: LinearLayout
    private lateinit var btnStartOver: LinearLayout
    private lateinit var btnRepeatSoundSpelling: LinearLayout
    private lateinit var correctWordName: TextView

    private var language: String = ""
    private var allLetters: List<Letter> = emptyList()
    private var currentWordIndex: Int = 0
    private var currentVocabularyList: List<Vocabulary> = emptyList()

    private var correctWord: String = ""
    private var currentInput: StringBuilder = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        language = arguments?.getString("LANGUAGE_KEY") ?: "french"

        context?.let {
            currentWordIndex = ProgressManager.getCurrentIndex(it, ProgressManager.getSpellingKey(language))
        }

        val database = AppDatabase.getDatabase(requireContext())
        val progressDao = database.progressDao()
        val jsonDataSource = JsonDataSource(requireContext())

        val factory = LearningViewModelFactory(jsonDataSource, progressDao)
        viewModel = ViewModelProvider(this, factory)[LearningViewModel::class.java]
        soundPlayer = SoundPlayer(requireContext())

        viewModel.loadLetters(language).observe(this) { letters ->
            allLetters = letters
            currentVocabularyList = letters.flatMap { it.associatedWords }.distinct()
            loadWord(currentWordIndex)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_spelling, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            lettersContainer = view.findViewById(R.id.letters_container)
            wordInputDisplay = view.findViewById(R.id.word_input_display)
            btnNext = view.findViewById(R.id.btn_next)
            wordImageLarge = view.findViewById(R.id.word_image_large)
            btnBack = view.findViewById(R.id.btn_back)
            btnStartOver = view.findViewById(R.id.btn_start_over_spelling)
            correctWordName = view.findViewById(R.id.correct_word_name)
            btnRepeatSoundSpelling = view.findViewById(R.id.btn_repeat_sound_spelling)

            btnBack.setOnClickListener {
                parentFragmentManager.popBackStack()
            }

            btnStartOver.setOnClickListener {
                resetCurrentProgress()
            }

            btnNext.setOnClickListener {
                goToNextWord()
            }

            btnRepeatSoundSpelling.setOnClickListener {
                repeatWordSound()
            }

            view.findViewById<LinearLayout>(R.id.btn_clear_spelling)?.setOnClickListener {
                clearInput()
            }

        } catch (e: Exception) {
            Toast.makeText(context, "Erreur d'initialisation", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadWord(index: Int) {
        try {
            if (index >= currentVocabularyList.size) {
                wordInputDisplay.text = "Félicitations! Parcours terminé."
                Toast.makeText(context, "Parcours de mots terminé!", Toast.LENGTH_LONG).show()
                btnNext.isEnabled = false
                return
            }

            val vocab = currentVocabularyList[index]
            correctWord = vocab.word.uppercase()

            correctWordName.text = correctWord
            displayImage(vocab.imageFileName)
            clearInput()
            generateLetterButtons(correctWord)

            soundPlayer.playSound(vocab.imageFileName)
        } catch (e: Exception) {
            Toast.makeText(context, "Erreur de chargement du mot", Toast.LENGTH_SHORT).show()
        }
    }

    private fun repeatWordSound() {
        try {
            if (currentWordIndex < currentVocabularyList.size) {
                val vocab = currentVocabularyList[currentWordIndex]
                soundPlayer.playSound(vocab.imageFileName)
            }
        } catch (e: Exception) {
            // Silent fail for sound
        }
    }

    private fun displayImage(imageFileName: String) {
        try {
            val context = requireContext()
            val imageResId = context.resources.getIdentifier(
                imageFileName.substringBeforeLast('.'), "drawable", context.packageName
            )

            if (imageResId != 0) {
                wordImageLarge.setImageResource(imageResId)
            } else {
                wordImageLarge.setImageResource(R.drawable.ic_launcher_background)
            }
        } catch (e: Exception) {
            wordImageLarge.setImageResource(R.drawable.ic_launcher_background)
        }
    }

    private fun generateLetterButtons(word: String) {
        lettersContainer.removeAllViews()
        
        val letters = word.uppercase().toCharArray().toList().shuffled()
        val colors = arrayOf(
            Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"), 
            Color.parseColor("#FF9800"), Color.parseColor("#9C27B0"),
            Color.parseColor("#F44336"), Color.parseColor("#00BCD4")
        )

        for (i in letters.indices) {
            val letter = letters[i]
            val button = Button(requireContext())
            button.text = letter.toString()
            button.textSize = 28f
            button.setTextColor(Color.WHITE)
            
            val drawable = GradientDrawable()
            drawable.shape = GradientDrawable.RECTANGLE
            drawable.cornerRadius = 25f
            drawable.setColor(colors[i % colors.size])
            button.background = drawable
            
            val params = FlexboxLayout.LayoutParams(180, 180)
            params.setMargins(20, 20, 20, 20)
            button.layoutParams = params
            
            button.setOnClickListener {
                onLetterClicked(letter.toString(), button)
            }
            
            lettersContainer.addView(button)
        }
    }

    private fun onLetterClicked(letter: String, button: Button) {
        if (btnNext.isEnabled) return

        currentInput.append(letter)
        wordInputDisplay.text = formatInputDisplay(currentInput.toString(), correctWord.length)
        button.isEnabled = false
        button.alpha = 0.5f
        val grayDrawable = GradientDrawable()
        grayDrawable.shape = GradientDrawable.RECTANGLE
        grayDrawable.cornerRadius = 25f
        grayDrawable.setColor(Color.GRAY)
        button.background = grayDrawable

        checkInputProgress()
    }

    private fun checkInputProgress() {
        val currentTyped = currentInput.toString()

        if (currentTyped.length > correctWord.length || !correctWord.startsWith(currentTyped)) {
            wordInputDisplay.setTextColor(Color.parseColor("#F44336"))
            lifecycleScope.launch {
                delay(500)
                clearInput()
            }
        } else if (currentTyped == correctWord) {
            wordInputDisplay.setTextColor(Color.parseColor("#4CAF50"))
            btnNext.isEnabled = true
            saveCompletionProgress()
        }
    }

    private fun clearInput() {
        currentInput.clear()
        wordInputDisplay.text = formatInputDisplay("", correctWord.length)
        wordInputDisplay.setTextColor(Color.parseColor("#FF9800"))

        val colors = arrayOf(
            Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"), 
            Color.parseColor("#FF9800"), Color.parseColor("#9C27B0"),
            Color.parseColor("#F44336"), Color.parseColor("#00BCD4")
        )
        
        for (i in 0 until lettersContainer.childCount) {
            val button = lettersContainer.getChildAt(i) as Button
            button.isEnabled = true
            button.alpha = 1.0f
            
            val drawable = GradientDrawable()
            drawable.shape = GradientDrawable.RECTANGLE
            drawable.cornerRadius = 25f
            drawable.setColor(colors[i % colors.size])
            button.background = drawable
        }
        btnNext.isEnabled = false
    }

    private fun formatInputDisplay(input: String, length: Int): String {
        val display = StringBuilder()
        for (i in 0 until length) {
            display.append(if (i < input.length) input[i] else '_')
            if (i < length - 1) display.append(" ")
        }
        return display.toString()
    }

    private fun saveCompletionProgress() {
        try {
            val firstChar = correctWord.first().toString()
            val letter = allLetters.find { it.char.uppercase() == firstChar }

            letter?.id?.let { letterId ->
                lifecycleScope.launch {
                    viewModel.markLetterComplete(letterId, language, ContentType.WORD)
                }
            }
        } catch (e: Exception) {
            // Silent fail for progress saving
        }
    }

    private fun goToNextWord() {
        currentWordIndex++

        context?.let {
            ProgressManager.saveCurrentIndex(it, ProgressManager.getSpellingKey(language), currentWordIndex)
        }

        loadWord(currentWordIndex)
    }

    private fun resetCurrentProgress() {
        context?.let {
            ProgressManager.resetProgress(it, ProgressManager.getSpellingKey(language))
            currentWordIndex = 0
            loadWord(currentWordIndex)
            Toast.makeText(it, "Redémarrage!", Toast.LENGTH_SHORT).show()
        }
    }
}