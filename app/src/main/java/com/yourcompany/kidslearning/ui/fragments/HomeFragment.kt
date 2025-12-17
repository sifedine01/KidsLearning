package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.database.ContentType
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory

class HomeFragment : Fragment() {

    private lateinit var viewModel: LearningViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize ViewModel later in onViewCreated to avoid context issues
    }

    private fun initializeViewModel() {
        try {
            val database = AppDatabase.getDatabase(requireContext())
            val progressDao = database.progressDao()
            val jsonDataSource = JsonDataSource(requireContext())

            val factory = LearningViewModelFactory(jsonDataSource, progressDao)
            viewModel = ViewModelProvider(this, factory)[LearningViewModel::class.java]
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Always setup navigation first
        setupNavigation(view)
        
        // Try to initialize ViewModel and progress observers
        try {
            initializeViewModel()
            if (::viewModel.isInitialized) {
                setupProgressObservers(view)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // App will still work without progress tracking
        }
    }

    private fun setupProgressObservers(view: View) {
        val tvArabicLetters = view.findViewById<TextView>(R.id.progress_arabic_letters)
        val tvArabicWords = view.findViewById<TextView>(R.id.progress_arabic_words)
        val tvFrenchLetters = view.findViewById<TextView>(R.id.progress_french_letters)
        val tvFrenchWords = view.findViewById<TextView>(R.id.progress_french_words)

        viewModel.getProgressPercentage("arabic", ContentType.LETTER).observe(viewLifecycleOwner) { percentage ->
            tvArabicLetters?.text = "$percentage% مكتمل"
        }

        viewModel.getProgressPercentage("arabic", ContentType.WORD).observe(viewLifecycleOwner) { percentage ->
            tvArabicWords?.text = "$percentage% مكتمل"
        }

        viewModel.getProgressPercentage("french", ContentType.LETTER).observe(viewLifecycleOwner) { percentage ->
            tvFrenchLetters?.text = "$percentage% complété"
        }

        viewModel.getProgressPercentage("french", ContentType.WORD).observe(viewLifecycleOwner) { percentage ->
            tvFrenchWords?.text = "$percentage% complété"
        }
    }

    private fun setupNavigation(view: View) {
        val navigate = { language: String, contentType: String ->
            if (contentType == ContentType.LETTER) {
                navigateToTracingGame(language)
            } else if (contentType == ContentType.WORD) {
                navigateToSpellingGame(language)
            }
        }

        view.findViewById<CardView>(R.id.card_arabic_letters)?.setOnClickListener {
            navigate("arabic", ContentType.LETTER)
        }
        view.findViewById<CardView>(R.id.card_arabic_words)?.setOnClickListener {
            navigate("arabic", ContentType.WORD)
        }
        view.findViewById<CardView>(R.id.card_french_letters)?.setOnClickListener {
            navigate("french", ContentType.LETTER)
        }
        view.findViewById<CardView>(R.id.card_french_words)?.setOnClickListener {
            navigate("french", ContentType.WORD)
        }
    }

    private fun navigateToTracingGame(language: String) {
        val fragment = AlphabetGridFragment().apply {
            arguments = Bundle().apply {
                putString("LANGUAGE_KEY", language)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun navigateToSpellingGame(language: String) {
        val fragment = WordBuildingFragment().apply {
            arguments = Bundle().apply {
                putString("LANGUAGE_KEY", language)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }


}