package com.autoguide.app.ui.catalog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.autoguide.app.AutoGuideApp
import com.autoguide.app.R
import com.autoguide.app.databinding.FragmentCatalogBinding
import com.autoguide.app.viewmodel.AppViewModelFactory
import com.autoguide.app.viewmodel.CatalogViewModel
import com.google.android.material.snackbar.Snackbar

class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatalogViewModel by viewModels {
        AppViewModelFactory(requireActivity().application as AutoGuideApp)
    }

    private lateinit var adapter: CarPagingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchAndFilters()
        observeViewModel()

        viewModel.loadInitialCatalog()
    }

    private fun setupRecyclerView() {
        adapter = CarPagingAdapter { carId ->
            val args = Bundle().apply {
                putInt("carId", carId)
            }
            findNavController().navigate(
                R.id.action_catalogFragment_to_carDetailFragment,
                args
            )
        }

        binding.rvCars.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCars.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshCatalog()
        }

        adapter.addLoadStateListener { loadStates ->
            val isNotLoading = loadStates.refresh is LoadState.NotLoading
            val isEmpty = isNotLoading && adapter.itemCount == 0
            val isOfflineEmpty = viewModel.isEmptyOffline.value == true
            val isRefreshing = viewModel.isRefreshing.value == true
            binding.layoutEmptySearch.isVisible = isEmpty && !isOfflineEmpty && !isRefreshing
        }
    }

    private fun setupSearchAndFilters() {
        binding.etSearch.addTextChangedListener { editable ->
            viewModel.setSearchQuery(editable?.toString().orEmpty())
        }

        binding.chipGroupFuel.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedFuel = when (checkedIds.firstOrNull()) {
                R.id.chipPetrol -> "Бензин"
                R.id.chipDiesel -> "Дизель"
                R.id.chipHybrid -> "Гібрид"
                R.id.chipElectric -> "Електро"
                else -> ""
            }
            viewModel.setFuelFilter(selectedFuel)
        }

        binding.btnResetFilters.setOnClickListener {
            binding.etSearch.setText("")
            binding.chipAll.isChecked = true
            viewModel.resetFilters()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.refreshCatalog()
        }
    }

    private fun observeViewModel() {
        viewModel.cars.observe(viewLifecycleOwner) { pagingData ->
            adapter.submitData(viewLifecycleOwner.lifecycle, pagingData)
        }

        viewModel.isRefreshing.observe(viewLifecycleOwner) { refreshing ->
            binding.swipeRefresh.isRefreshing = refreshing
        }

        viewModel.isEmptyOffline.observe(viewLifecycleOwner) { emptyOffline ->
            binding.layoutOfflineError.isVisible = emptyOffline
            binding.swipeRefresh.isVisible = !emptyOffline
        }

        viewModel.currencyCode.observe(viewLifecycleOwner) { code ->
            adapter.updateCurrency(code)
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.isServerAvailable.observe(viewLifecycleOwner) { available ->
            if (available != null) {
                binding.toolbar.subtitle = if (available) "Сервер онлайн" else "Офлайн-режим"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}