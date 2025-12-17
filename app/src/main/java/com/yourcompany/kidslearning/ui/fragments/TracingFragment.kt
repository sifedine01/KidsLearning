package com.yourcompany.kidslearning.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.database.AppDatabase
import com.yourcompany.kidslearning.data.database.ContentType
import com.yourcompany.kidslearning.data.json.JsonDataSource
import com.yourcompany.kidslearning.data.model.Letter
import com.yourcompany.kidslearning.ui.customviews.TracingCanvasView
import com.yourcompany.kidslearning.utils.SoundPlayer
import com.yourcompany.kidslearning.viewmodel.LearningViewModel
import com.yourcompany.kidslearning.viewmodel.LearningViewModelFactory
import kotlinx.coroutines.launch

class TracingFragment : Fragment() {

    private lateinit var tracingCanvasView: TracingCanvasView
    private lateinit var viewModel: LearningViewModel
    private lateinit var soundPlayer: SoundPlayer
    private var currentLetter: Letter? = null

    var onLetterCompleted: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentLetter = arguments?.getParcelable("LETTER_OBJECT")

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
        return inflater.inflate(R.layout.fragment_tracing, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tracingCanvasView = view.findViewById(R.id.tracing_canvas)
        val letterTextView: TextView = view.findViewById(R.id.text_letter_to_trace)

        currentLetter?.let { letter ->
            letterTextView.text = letter.char
            tracingCanvasView.setLetterToTrace(letter.tracingPoints)

            tracingCanvasView.onLetterCompleted = {
                lifecycleScope.launch {
                    try {
                        viewModel.markLetterComplete(letter.id, letter.language, ContentType.LETTER)
                    } catch (e: Exception) {
                        // Handle database error gracefully
                    }
                }

                soundPlayer.playSound("success_sound")
                onLetterCompleted?.invoke()
            }
        }
    }

    fun clearTracingCanvas() {
        if (::tracingCanvasView.isInitialized) {
            tracingCanvasView.clearCanvas()
        }
    }

    fun repeatSound() {
        currentLetter?.soundFileName?.let { fileName ->
            soundPlayer.playSound(fileName)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}