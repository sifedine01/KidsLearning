package com.yourcompany.kidslearning.ui.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.google.android.flexbox.FlexboxLayout
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.DataSource
import com.yourcompany.kidslearning.data.model.Language
import com.yourcompany.kidslearning.data.model.Vocabulary
import com.yourcompany.kidslearning.utils.SoundPlayer
import com.yourcompany.kidslearning.utils.ProgressManager

class WordBuildingFragment : Fragment() {

    private lateinit var soundPlayer: SoundPlayer
    private lateinit var language: Language
    private var currentWord: Vocabulary? = null
    private var currentWordIndex = 0
    private var allWords: List<Vocabulary> = emptyList()
    private var userInput = mutableListOf<Char>()
    private var availableLetters = mutableListOf<Char>()
    
    companion object {
        fun newInstance(language: Language): WordBuildingFragment {
            return WordBuildingFragment().apply {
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
        
        // Load saved progress
        currentWordIndex = ProgressManager.getCurrentIndex(
            requireContext(), 
            ProgressManager.getSpellingKey(language.name.lowercase())
        )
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
            soundPlayer.playSound("click")
            parentFragmentManager.popBackStack()
        }

        view.findViewById<CardView>(R.id.btn_next)?.setOnClickListener {
            soundPlayer.playSound("click")
            navigateToNextWord()
        }

        view.findViewById<CardView>(R.id.btn_sound)?.setOnClickListener {
            currentWord?.let { word ->
                soundPlayer.playSound(word.soundFileName.substringBefore("."))
            }
        }
    }

    private fun loadWords() {
        allWords = when (language) {
            Language.FRENCH -> DataSource.getFrenchVocabulary()
            Language.ARABIC -> DataSource.getArabicVocabulary()
        }
        
        if (allWords.isNotEmpty()) {
            currentWord = allWords[currentWordIndex]
            updateWordDisplay()
        }
    }

    private fun updateWordDisplay() {
        currentWord?.let { word ->
            // Update word image
            val imageView = view?.findViewById<ImageView>(R.id.word_image)
            val imageResId = resources.getIdentifier(word.imageFileName.substringBefore("."), "drawable", requireContext().packageName)
            imageView?.setImageResource(imageResId)
            
            // Update word text
            view?.findViewById<TextView>(R.id.word_name)?.text = word.word
            
            // Reset game state
            userInput.clear()
            availableLetters = word.word.toCharArray().toMutableList()
            
            // Generate dynamic letters and slots
            generateDynamicLetters(word.word)
            generateWordSlots(word.word)
            
            // Disable next button until word is completed
            view?.findViewById<CardView>(R.id.btn_next)?.isEnabled = false
        }
    }
    
    private fun generateDynamicLetters(word: String) {
        val lettersContainer = view?.findViewById<FlexboxLayout>(R.id.letters_container)
        lettersContainer?.removeAllViews()
        
        // Get shuffled letters from the word
        val letters = word.toCharArray().toList().shuffled()
        
        // Colors for letter buttons
        val colors = listOf(
            "#8B9D7F", "#6BBAB1", "#F4B565", "#C78383", 
            "#9C7BB5", "#7BB59C", "#B57B7B", "#7B9CB5"
        )
        
        letters.forEachIndexed { index, letter ->
            // Create CardView for each letter
            val cardView = CardView(requireContext()).apply {
                layoutParams = FlexboxLayout.LayoutParams(180, 180).apply {
                    setMargins(16, 16, 16, 16)
                }
                radius = 32f
                cardElevation = 8f
                isClickable = true
                isFocusable = true
            }
            
            // Create inner LinearLayout
            val innerLayout = LinearLayout(requireContext()).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                setBackgroundColor(Color.parseColor(colors[index % colors.size]))
            }
            
            // Create TextView for letter
            val textView = TextView(requireContext()).apply {
                text = letter.toString()
                textSize = 36f
                setTextColor(Color.WHITE)
                gravity = android.view.Gravity.CENTER
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            
            // Add click listener
            cardView.setOnClickListener {
                soundPlayer.playSound("click")
                onLetterClicked(letter, cardView)
            }
            
            // Assemble the views
            innerLayout.addView(textView)
            cardView.addView(innerLayout)
            lettersContainer?.addView(cardView)
        }
    }
    
    private fun onLetterClicked(letter: Char, cardView: CardView) {
        if (userInput.size < currentWord?.word?.length ?: 0) {
            // Add letter to user input
            userInput.add(letter)
            
            // Disable the clicked letter
            cardView.alpha = 0.5f
            cardView.isEnabled = false
            
            // Update word slots
            updateWordSlots()
            
            // Check if word is complete
            if (userInput.size == currentWord?.word?.length) {
                checkWordCompletion()
            }
        }
    }
    
    private fun generateWordSlots(word: String) {
        val slotsContainer = view?.findViewById<LinearLayout>(R.id.word_slots_container)
        slotsContainer?.removeAllViews()
        
        // Set RTL for Arabic
        if (language == Language.ARABIC) {
            slotsContainer?.layoutDirection = View.LAYOUT_DIRECTION_RTL
        } else {
            slotsContainer?.layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        
        word.forEach { _ ->
            val slotView = TextView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(120, 120).apply {
                    setMargins(16, 16, 16, 16)
                }
                text = "_"
                textSize = 36f
                gravity = android.view.Gravity.CENTER
                setTextColor(Color.WHITE)
                background = null // Transparent background
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            slotsContainer?.addView(slotView)
        }
    }
    
    private fun updateWordSlots() {
        val slotsContainer = view?.findViewById<LinearLayout>(R.id.word_slots_container)
        
        for (i in 0 until (slotsContainer?.childCount ?: 0)) {
            val slotView = slotsContainer?.getChildAt(i) as? TextView
            slotView?.let {
                if (i < userInput.size) {
                    it.text = userInput[i].toString()
                    it.setTextColor(Color.WHITE)
                } else {
                    it.text = "_"
                    it.setTextColor(Color.WHITE)
                }
                it.background = null // Keep transparent
            }
        }
    }
    
    private fun checkWordCompletion() {
        val correctWord = currentWord?.word ?: ""
        val userWord = userInput.joinToString("")
        
        if (userWord.equals(correctWord, ignoreCase = true)) {
            // Correct word - show green slots
            showCorrectWord()
            view?.findViewById<CardView>(R.id.btn_next)?.isEnabled = true
        } else {
            // Wrong word - reset after delay
            showIncorrectWord()
        }
    }
    
    private fun showCorrectWord() {
        val slotsContainer = view?.findViewById<LinearLayout>(R.id.word_slots_container)
        
        for (i in 0 until (slotsContainer?.childCount ?: 0)) {
            val slotView = slotsContainer?.getChildAt(i) as? TextView
            slotView?.setTextColor(Color.parseColor("#4CAF50")) // Green text
            slotView?.background = null // Keep transparent
        }
    }
    
    private fun showIncorrectWord() {
        val slotsContainer = view?.findViewById<LinearLayout>(R.id.word_slots_container)
        
        // Show red text briefly
        for (i in 0 until (slotsContainer?.childCount ?: 0)) {
            val slotView = slotsContainer?.getChildAt(i) as? TextView
            slotView?.setTextColor(Color.parseColor("#F44336")) // Red text
            slotView?.background = null // Keep transparent
        }
        
        // Reset after 1 second
        view?.postDelayed({
            resetWord()
        }, 1000)
    }
    
    private fun resetWord() {
        userInput.clear()
        
        // Re-enable all letter buttons
        val lettersContainer = view?.findViewById<FlexboxLayout>(R.id.letters_container)
        for (i in 0 until (lettersContainer?.childCount ?: 0)) {
            val cardView = lettersContainer?.getChildAt(i) as? CardView
            cardView?.alpha = 1.0f
            cardView?.isEnabled = true
        }
        
        // Reset slots
        updateWordSlots()
        
        // Disable next button
        view?.findViewById<CardView>(R.id.btn_next)?.isEnabled = false
    }

    private fun navigateToNextWord() {
        if (currentWordIndex < allWords.size - 1) {
            currentWordIndex++
            // Save progress (increment by 1 to show completion of current word)
            ProgressManager.saveCurrentIndex(
                requireContext(),
                ProgressManager.getSpellingKey(language.name.lowercase()),
                currentWordIndex + 1
            )
            currentWord = allWords[currentWordIndex]
            updateWordDisplay()
        } else {
            // All words completed, save full progress and go back to home
            ProgressManager.saveCurrentIndex(
                requireContext(),
                ProgressManager.getSpellingKey(language.name.lowercase()),
                allWords.size
            )
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}