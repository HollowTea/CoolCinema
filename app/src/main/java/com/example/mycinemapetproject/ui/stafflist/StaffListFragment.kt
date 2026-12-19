package com.example.mycinemapetproject.ui.stafflist

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.databinding.FragmentStaffListBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openStaffDetails
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StaffListFragment : Fragment() {

    private var _binding: FragmentStaffListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StaffListViewModel by viewModels()

    private val adapter by lazy {
        StaffFullAdapter(
            showCharacter = viewModel.uiState.value.type == StaffListType.ACTORS,
            onStaffClick = { member -> openStaffDetails(member.staffId) }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStaffListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecycler()
        observeViewModel()
        applyBottomNavInsets(binding.recyclerStaff, fraction = 0.7f)
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupRecycler() {
        binding.recyclerStaff.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@StaffListFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: StaffListUiState) {
        if (state.errorMessage != null) {
            Log.e("StaffList", "Error: ${state.errorMessage}")
        }

        binding.progressBar.isVisible = state.isLoading

        binding.titleText.text = getString(state.titleRes)
        binding.filmTitleText.text = state.filmTitle

        val hasStaff = state.staff.isNotEmpty()
        val showEmpty = state.isEmpty && !state.isLoading
        val showError = state.isError && !state.isLoading

        binding.recyclerStaff.isVisible = hasStaff
        binding.emptyText.isVisible = showEmpty
        binding.errorText.isVisible = false

        if (showError && isAdded) {
            ErrorBottomSheet.show(parentFragmentManager)
        }

        if (hasStaff) {
            adapter.submitList(state.staff)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}