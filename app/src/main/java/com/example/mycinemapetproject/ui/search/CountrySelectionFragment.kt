package com.example.mycinemapetproject.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentSelectionBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CountrySelectionFragment : Fragment() {

    private var _binding: FragmentSelectionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by activityViewModels()

    private lateinit var adapter: SelectionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.titleText.text = getString(R.string.search_settings_country)
        binding.inputFilter.hint = getString(R.string.search_enter_country)
        binding.backButton.setOnClickListener { findNavController().navigateUp() }

        val all = viewModel.uiState.value.availableCountries
        val currentId = viewModel.uiState.value.filters.countryId ?: ANY_ID

        val anyItem = SelectionAdapter.Item(ANY_ID, getString(R.string.search_any_country))

        adapter = SelectionAdapter { item ->
            findNavController().previousBackStackEntry?.savedStateHandle?.apply {
                set("selected_country_id", item.id)
                set("selected_country_name", item.name)
            }
            findNavController().navigateUp()
        }

        binding.recyclerItems.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerItems.adapter = adapter
        adapter.submit(
            listOf(anyItem) + all.map { SelectionAdapter.Item(it.id, it.country) },
            currentId
        )

        binding.inputFilter.doAfterTextChanged { text ->
            val q = text?.toString().orEmpty()
            adapter.submit(
                listOf(anyItem) + all
                    .filter { it.country.contains(q, ignoreCase = true) }
                    .map { SelectionAdapter.Item(it.id, it.country) },
                currentId
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ANY_ID = -1
    }
}