package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.ui.adapters.LetterAdapter
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory

class AlphabetGridFragment : Fragment() {

    private lateinit var viewModel: LearningViewModel
    private lateinit var letterAdapter: LetterAdapter
    private var language: String = "french"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        language = arguments?.getString("LANGUAGE_KEY") ?: "french"

        val database = AppDatabase.getDatabase(requireContext())
        val progressDao = database.progressDao()
        val jsonDataSource = JsonDataSource(requireContext())

        val factory = LearningViewModelFactory(jsonDataSource, progressDao)
        viewModel = ViewModelProvider(this, factory)[LearningViewModel::class.java]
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
            parentFragmentManager.popBackStack()
        }
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.alphabet_grid)
        letterAdapter = LetterAdapter { letter ->
            navigateToTracing(letter.id)
        }
        
        recyclerView.apply {
            layoutManager = GridLayoutManager(context, 4)
            adapter = letterAdapter
        }
    }

    private fun loadLetters() {
        viewModel.getLettersByLanguage(language).observe(viewLifecycleOwner) { letters ->
            letterAdapter.submitList(letters)
        }
    }

    private fun navigateToTracing(letterId: Int) {
        val fragment = TracingWithDrawerFragment().apply {
            arguments = Bundle().apply {
                putString("LANGUAGE_KEY", language)
                putInt("LETTER_ID", letterId)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}