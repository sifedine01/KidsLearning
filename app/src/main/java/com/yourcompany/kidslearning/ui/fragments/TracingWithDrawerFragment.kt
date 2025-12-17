package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.database.ContentType
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.model.Letter
import com.yourcompany.kidslearning.ui.adapters.LetterAdapter
import com.yourcompany.kidslearning.ui.customviews.TracingCanvasView
import com.yourcompany.kidslearning.utils.SoundPlayer
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory

class TracingWithDrawerFragment : Fragment() {

    private lateinit var viewModel: LearningViewModel
    private lateinit var soundPlayer: SoundPlayer
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var tracingCanvas: TracingCanvasView
    private lateinit var letterAdapter: LetterAdapter
    
    private var language: String = "french"
    private var currentLetterId: Int = 1
    private var currentLetter: Letter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        language = arguments?.getString("LANGUAGE_KEY") ?: "french"
        currentLetterId = arguments?.getInt("LETTER_ID") ?: 1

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
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btn_grid)?.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        view.findViewById<ImageView>(R.id.btn_sound)?.setOnClickListener {
            currentLetter?.let { letter ->
                soundPlayer.playSound(letter.soundFileName)
            }
        }

        view.findViewById<androidx.cardview.widget.CardView>(R.id.btn_previous)?.setOnClickListener {
            navigateToPreviousLetter()
        }

        view.findViewById<androidx.cardview.widget.CardView>(R.id.btn_redraw)?.setOnClickListener {
            tracingCanvas.clearCanvas()
        }

        view.findViewById<androidx.cardview.widget.CardView>(R.id.btn_next)?.setOnClickListener {
            navigateToNextLetter()
        }
    }

    private fun setupDrawer(view: View) {
        val drawerRecyclerView = view.findViewById<RecyclerView>(R.id.drawer_alphabet_grid)
        letterAdapter = LetterAdapter { letter ->
            drawerLayout.closeDrawer(GravityCompat.START)
            currentLetterId = letter.id
            loadLetter()
        }
        
        drawerRecyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = letterAdapter
        }

        viewModel.getLettersByLanguage(language).observe(viewLifecycleOwner) { letters ->
            letterAdapter.submitList(letters)
        }
    }

    private fun loadLetter() {
        viewModel.getLetterById(currentLetterId).observe(viewLifecycleOwner) { letter ->
            letter?.let {
                currentLetter = it
                tracingCanvas.setLetter(it)
            }
        }
    }

    private fun navigateToPreviousLetter() {
        viewModel.getLettersByLanguage(language).observe(viewLifecycleOwner) { letters ->
            val currentIndex = letters.indexOfFirst { it.id == currentLetterId }
            if (currentIndex > 0) {
                currentLetterId = letters[currentIndex - 1].id
                loadLetter()
            }
        }
    }

    private fun navigateToNextLetter() {
        viewModel.getLettersByLanguage(language).observe(viewLifecycleOwner) { letters ->
            val currentIndex = letters.indexOfFirst { it.id == currentLetterId }
            if (currentIndex < letters.size - 1) {
                viewModel.markLetterCompleted(currentLetterId, language, ContentType.LETTER)
                currentLetterId = letters[currentIndex + 1].id
                loadLetter()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}