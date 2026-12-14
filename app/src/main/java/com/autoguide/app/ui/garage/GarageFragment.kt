package com.autoguide.app.ui.garage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.autoguide.app.AutoGuideApp
import com.autoguide.app.R
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.databinding.DialogEditNoteBinding
import com.autoguide.app.databinding.FragmentGarageBinding
import com.autoguide.app.viewmodel.AppViewModelFactory
import com.autoguide.app.viewmodel.GarageViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class GarageFragment : Fragment() {

    private var _binding: FragmentGarageBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GarageViewModel by viewModels {
        AppViewModelFactory(requireActivity().application as AutoGuideApp)
    }

    private lateinit var adapter: GarageAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGarageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.refreshSession()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = GarageAdapter(
            onCarClick = { carId ->
                val args = Bundle().apply { putInt("carId", carId) }
                findNavController().navigate(
                    R.id.action_garageFragment_to_carDetailFragment,
                    args
                )
            },
            onEditNoteClick = { item ->
                showEditNoteDialog(item)
            },
            onDeleteClick = { carId ->
                viewModel.removeFromGarage(carId)
            }
        )

        binding.rvGarage.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGarage.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnAuthAction.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_garageFragment_to_authFragment)
        }

        binding.btnGuestLogin.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_garageFragment_to_authFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.tvUserName.text = name.ifBlank { "Гість" }
        }

        viewModel.isLoggedIn.observe(viewLifecycleOwner) { loggedIn ->
            binding.btnAuthAction.text = if (loggedIn) "Вийти" else "Увійти"
            binding.layoutGuestPrompt.isVisible = !loggedIn
            if (!loggedIn) {
                binding.rvGarage.isVisible = false
                binding.layoutEmptyGarage.isVisible = false
                binding.tvSavedCount.text = "Гостьовий режим"
            }
        }

        viewModel.garageCount.observe(viewLifecycleOwner) { count ->
            if (viewModel.isLoggedIn.value == true) {
                binding.tvSavedCount.text = "Збережено автомобілів: $count"
            }
        }

        viewModel.garageItems.observe(viewLifecycleOwner) { items ->
            if (viewModel.isLoggedIn.value != true) return@observe
            adapter.submitList(items)
            binding.rvGarage.isVisible = items.isNotEmpty()
            binding.layoutEmptyGarage.isVisible = items.isEmpty()
        }
    }

    private fun showEditNoteDialog(item: GarageCarWithDetails) {
        val dialogBinding = DialogEditNoteBinding.inflate(layoutInflater)
        dialogBinding.etGarageNote.setText(item.garageItem.note)

        val checkedChipId = when (item.garageItem.status) {
            "На тест-драйв" -> R.id.chipStatusTestDrive
            "Мій поточний" -> R.id.chipStatusCurrent
            else -> R.id.chipStatusConsidering
        }
        dialogBinding.chipGroupStatus.check(checkedChipId)

        val carTitle = "${item.carWithBrand.brand.name} ${item.carWithBrand.car.model}"

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(carTitle)
            .setView(dialogBinding.root)
            .setPositiveButton("Зберегти") { _, _ ->
                val newStatus = when (dialogBinding.chipGroupStatus.checkedChipId) {
                    R.id.chipStatusTestDrive -> "На тест-драйв"
                    R.id.chipStatusCurrent -> "Мій поточний"
                    else -> "Розглядаю"
                }
                val newNote = dialogBinding.etGarageNote.text?.toString().orEmpty()
                viewModel.updateNote(item.garageItem.id, newNote, newStatus)
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}