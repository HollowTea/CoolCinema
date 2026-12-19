package com.example.mycinemapetproject.ui.details

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.DialogFragment
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.DialogCreateCollectionBinding

class CreateCollectionDialog(
    private val onDone: (String) -> Unit
) : DialogFragment() {

    private var _binding: DialogCreateCollectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogCreateCollectionBinding.inflate(inflater, container, false)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        val screenWidth = resources.displayMetrics.widthPixels
        val marginPx = (32 * resources.displayMetrics.density).toInt()
        val width = screenWidth - 2 * marginPx

        dialog?.window?.apply {
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawableResource(android.R.color.transparent)
        }

        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        restoreAdjustResizeWhenImeHidden()
    }

    private fun restoreAdjustResizeWhenImeHidden() {
        val decorView = activity?.window?.decorView ?: return

        val currentInsets = ViewCompat.getRootWindowInsets(decorView)
        if (currentInsets?.isVisible(WindowInsetsCompat.Type.ime()) != true) {
            restoreAdjustResize()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(decorView) { _, insets ->
            if (!insets.isVisible(WindowInsetsCompat.Type.ime())) {
                ViewCompat.setOnApplyWindowInsetsListener(decorView, null)
                restoreAdjustResize()
            }
            insets
        }
        ViewCompat.requestApplyInsets(decorView)
    }

    @Suppress("DEPRECATION")
    private fun restoreAdjustResize() {
        activity?.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        binding.etCollectionName.doAfterTextChanged { text ->
            val length = text?.length ?: 0
            binding.charCounter.text = "$length / $MAX_LENGTH"
            val colorRes = if (length >= MAX_LENGTH) R.color.main_blue else R.color.main_gray
            binding.charCounter.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
        }

        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnDone.setOnClickListener {
            val name = binding.etCollectionName.text.toString().trim()
            if (name.isNotEmpty()) {
                onDone(name)
                dismiss()
            } else {
                binding.etCollectionName.error = getString(R.string.collection_dialog_empty_string_error)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MAX_LENGTH = 20
    }
}