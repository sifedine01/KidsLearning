package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.DataSource
import com.yourcompany.kidslearning.data.model.Language
import com.yourcompany.kidslearning.data.model.Letter
import com.yourcompany.kidslearning.ui.adapters.LetterAdapter
import com.yourcompany.kidslearning.ui.customviews.TracingCanvasView
import com.yourcompany.kidslearning.utils.SoundPlayer
import com.yourcompany.kidslearning.utils.ProgressManager

class TracingWithDrawerFragment : Fragment() {

    private lateinit var soundPlayer: SoundPlayer
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var tracingCanvas: TracingCanvasView
    private lateinit var letterAdapter: LetterAdapter
    private lateinit var language: Language
    private var currentLetterId: Int = 1
    private var currentLetter: Letter? = null
    private lateinit var allLetters: List<Letter>
    
    companion object {
        fun newInstance(language: Language, letterId: Int): TracingWithDrawerFragment {
            return TracingWithDrawerFragment().apply {
                arguments = Bundle().apply {
                    putString("LANGUAGE", language.name)
                    putInt("LETTER_ID", letterId)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val languageStr = arguments?.getString("LANGUAGE") ?: "FRENCH"
        language = Language.valueOf(languageStr)
        currentLetterId = arguments?.getInt("LETTER_ID") ?: 1
        
        allLetters = when (language) {
            Language.FRENCH -> DataSource.getFrenchLetters()
            Language.ARABIC -> DataSource.getArabicLetters()
        }
        
        // Load saved progress if no specific letter was requested
        if (currentLetterId == 1) {
            val savedIndex = ProgressManager.getCurrentIndex(
                requireContext(),
                ProgressManager.getTracingKey(language.name.lowercase())
            )
            if (savedIndex < allLetters.size) {
                currentLetterId = allLetters[savedIndex].id
            }
        }
        
        soundPlayer = SoundPlayer(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tracing_with_drawer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        drawerLayout = view.findViewById(R.id.drawer_layout)
        tracingCanvas = view.findViewById(R.id.tracing_canvas)

        setupButtons(view)
        setupDrawer(view)
        loadLetter()
    }

    private fun setupButtons(view: View) {
        view.findViewById<ImageView>(R.id.btn_back)?.setOnClickListener {
            soundPlayer.playSound("click")
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btn_grid)?.setOnClickListener {
            soundPlayer.playSound("click")
            drawerLayout.openDrawer(GravityCompat.START)
        }

        view.findViewById<ImageView>(R.id.btn_sound)?.setOnClickListener {
            currentLetter?.let { letter ->
                soundPlayer.playSound(letter.soundFileName.substringBefore("."))
            }
        }

        view.findViewById<CardView>(R.id.btn_previous)?.setOnClickListener {
            soundPlayer.playSound("click")
            tracingCanvas.undo()
        }

        view.findViewById<CardView>(R.id.btn_redraw)?.setOnClickListener {
            soundPlayer.playSound("click")
            tracingCanvas.clear()
        }

        view.findViewById<CardView>(R.id.btn_next)?.setOnClickListener {
            soundPlayer.playSound("click")
            navigateToNextLetter()
        }
    }

    private fun setupDrawer(view: View) {
        val drawerRecyclerView = view.findViewById<RecyclerView>(R.id.drawer_alphabet_grid)
        letterAdapter = LetterAdapter { letter ->
            soundPlayer.playSound("click")
            drawerLayout.closeDrawer(GravityCompat.START)
            currentLetterId = letter.id
            loadLetter()
        }
        
        drawerRecyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = letterAdapter
        }
        
        letterAdapter.submitList(allLetters)
    }

    private fun loadLetter() {
        currentLetter = allLetters.find { it.id == currentLetterId }
        currentLetter?.let { letter ->
            view?.findViewById<TextView>(R.id.letter_display)?.text = letter.char
            view?.findViewById<TextView>(R.id.text_letter_to_trace)?.text = letter.char
            
            tracingCanvas.clear()
        }
    }

    private fun navigateToNextLetter() {
        val currentIndex = allLetters.indexOfFirst { it.id == currentLetterId }
        if (currentIndex < allLetters.size - 1) {
            val nextIndex = currentIndex + 1
            currentLetterId = allLetters[nextIndex].id
            
            // Save progress (increment by 1 to show completion of current letter)
            ProgressManager.saveCurrentIndex(
                requireContext(),
                ProgressManager.getTracingKey(language.name.lowercase()),
                nextIndex + 1
            )
            
            loadLetter()
        } else {
            // All letters completed, save full progress and go back to home
            ProgressManager.saveCurrentIndex(
                requireContext(),
                ProgressManager.getTracingKey(language.name.lowercase()),
                allLetters.size
            )
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}