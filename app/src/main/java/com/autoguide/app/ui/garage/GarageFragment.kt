package com.autoguide.app.ui.garage

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.autoguide.app.AutoGuideApp
import com.autoguide.app.R
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.data.worker.CatalogSyncScheduler
import com.autoguide.app.databinding.DialogEditNoteBinding
import com.autoguide.app.databinding.FragmentGarageBinding
import com.autoguide.app.viewmodel.AppViewModelFactory
import com.autoguide.app.viewmodel.GarageViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.autoguide.app.databinding.DialogEditProfileBinding
import com.autoguide.app.util.CurrencyFormatter
import com.autoguide.app.util.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GarageFragment : Fragment() {

    private var _binding: FragmentGarageBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GarageViewModel by viewModels {
        AppViewModelFactory(requireActivity().application as AutoGuideApp)
    }

    private lateinit var adapter: GarageAdapter
    private var selectedCurrencyIndex = 0
    private val currencies = arrayOf("USD ($)", "UAH (₴)", "EUR (€)")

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
        setupTabsAndSettings()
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
            onEditNoteClick = { item -> showEditNoteDialog(item) },
            onDeleteClick = { carId -> viewModel.removeFromGarage(carId) }
        )

        binding.rvGarage.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGarage.adapter = adapter
    }

    private fun setupTabsAndSettings() {
        binding.toggleCabinetTab.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val isGarageTab = checkedId == R.id.btnTabGarage
            binding.layoutGarageSection.isVisible = isGarageTab
            binding.scrollCabinetSection.isVisible = !isGarageTab
        }

        // Початковий стан перемикача теми
        val currentThemeButton = when (viewModel.getThemeMode()) {
            SessionManager.THEME_LIGHT -> R.id.btnThemeLight
            SessionManager.THEME_DARK -> R.id.btnThemeDark
            else -> R.id.btnThemeSystem
        }
        binding.toggleThemeMode.check(currentThemeButton)

        binding.toggleThemeMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val (mode, nightMode) = when (checkedId) {
                R.id.btnThemeLight -> SessionManager.THEME_LIGHT to AppCompatDelegate.MODE_NIGHT_NO
                R.id.btnThemeDark -> SessionManager.THEME_DARK to AppCompatDelegate.MODE_NIGHT_YES
                else -> SessionManager.THEME_SYSTEM to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            if (viewModel.getThemeMode() != mode) {
                viewModel.saveThemeMode(mode)
                AppCompatDelegate.setDefaultNightMode(nightMode)
            }
        }

        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        val notificationsActive = viewModel.isNotificationsEnabled() &&
                NotificationHelper.hasNotificationPermission(requireContext())
        binding.switchNotifications.isChecked = notificationsActive
        binding.switchAutoSync.isChecked = viewModel.isAutoSyncWifiEnabled()

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked == viewModel.isNotificationsEnabled()) return@setOnCheckedChangeListener

            if (isChecked) {
                if (NotificationHelper.hasNotificationPermission(requireContext())) {
                    viewModel.setNotificationsEnabled(true)
                    rescheduleBackgroundSync()
                    showInfoMessage("Сповіщення про нові авто увімкнено")
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                viewModel.setNotificationsEnabled(false)
                rescheduleBackgroundSync()
                showInfoMessage("Сповіщення про нові авто вимкнено")
            }
        }

        binding.switchAutoSync.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked == viewModel.isAutoSyncWifiEnabled()) return@setOnCheckedChangeListener
            viewModel.setAutoSyncWifiEnabled(isChecked)
            rescheduleBackgroundSync()
            val message = if (isChecked) {
                "Фонове оновлення заплановано лише по Wi-Fi"
            } else {
                "Обмеження лише по Wi-Fi вимкнено"
            }
            showInfoMessage(message)
        }

        binding.btnCurrencySetting.setOnClickListener {
            val codes = CurrencyFormatter.supportedCodes
            val labels = codes.map { CurrencyFormatter.getCurrencyLabel(it) }.toTypedArray()
            val currentIndex = codes.indexOf(viewModel.getCurrencyCode()).coerceAtLeast(0)

            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Оберіть валюту відображення")
                .setSingleChoiceItems(labels, currentIndex) { dialog, which ->
                    val chosenCode = codes[which]
                    viewModel.saveCurrencyCode(chosenCode)
                    showInfoMessage("Валюту змінено на ${labels[which]}")
                    dialog.dismiss()
                }
                .setNegativeButton("Скасувати", null)
                .show()
        }

        binding.btnClearCache.setOnClickListener {
            clearImageCache()
        }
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

    private fun rescheduleBackgroundSync() {
        CatalogSyncScheduler.syncSchedule(
            context = requireContext(),
            notificationsEnabled = viewModel.isNotificationsEnabled(),
            wifiOnlyAutoSync = viewModel.isAutoSyncWifiEnabled()
        )
    }
    private fun observeViewModel() {

        viewModel.userName.observe(viewLifecycleOwner) { name ->
            val displayName = name.ifBlank { "Гість" }
            binding.tvUserName.text = displayName
            binding.tvAvatarInitial.text = displayName.first().uppercaseChar().toString()
        }

        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                val dateFormatted = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    .format(Date(user.createdAt))
                binding.tvUserEmail.text = user.email
                binding.tvProfileName.text = "Ім'я: ${user.name}"
                binding.tvProfileEmail.text = "Email: ${user.email}"
                binding.tvProfileRegDate.text = "Дата реєстрації: $dateFormatted"
                binding.btnEditProfile.isEnabled = true
                binding.tvProfileStatus.text = "Статус акаунта: Активний"
            } else {
                binding.tvUserEmail.text = "Без акаунта"
                binding.tvProfileName.text = "Ім'я: Гість"
                binding.tvProfileEmail.text = "Email: не вказано"
                binding.tvProfileRegDate.text = "Дата реєстрації: —"
                binding.tvProfileStatus.text = "Статус акаунта: Гостьовий режим"
                binding.btnEditProfile.isEnabled = false
            }
        }

        viewModel.profileUpdateMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                showInfoMessage(message)
                viewModel.clearProfileUpdateMessage()
            }
        }

        viewModel.currencyCode.observe(viewLifecycleOwner) { code ->
            adapter.updateCurrency(code)
            binding.btnCurrencySetting.text =
                "Валюта відображення: ${CurrencyFormatter.getCurrencyLabel(code)}"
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

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.setNotificationsEnabled(true)
            binding.switchNotifications.isChecked = true
            rescheduleBackgroundSync()
            showInfoMessage("Фонову перевірку нових авто зі сповіщеннями увімкнено")
        } else {
            viewModel.setNotificationsEnabled(false)
            binding.switchNotifications.isChecked = false
            rescheduleBackgroundSync()
            showInfoMessage("Дозвіл на сповіщення відхилено системою")
        }
    }
    private fun showEditProfileDialog() {
        val currentUser = viewModel.currentUser.value ?: return
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)

        dialogBinding.etEditName.setText(currentUser.name)
        dialogBinding.etEditEmail.setText(currentUser.email)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Редагування профілю")
            .setView(dialogBinding.root)
            .setPositiveButton("Зберегти") { _, _ ->
                val newName = dialogBinding.etEditName.text?.toString().orEmpty()
                val newEmail = dialogBinding.etEditEmail.text?.toString().orEmpty()
                val newPassword = dialogBinding.etEditNewPassword.text?.toString().orEmpty()
                viewModel.updateProfile(newName, newEmail, newPassword)
            }
            .setNegativeButton("Скасувати", null)
            .show()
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

    private fun showInfoMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun clearImageCache() {
        val imageLoader = requireContext().imageLoader
        viewLifecycleOwner.lifecycleScope.launch {
            val freedBytes = withContext(Dispatchers.IO) {
                val diskSize = imageLoader.diskCache?.size ?: 0L
                imageLoader.diskCache?.clear()
                diskSize
            }
            imageLoader.memoryCache?.clear()

            val freedMb = freedBytes / (1024.0 * 1024.0)
            val message = if (freedBytes > 0L) {
                String.format(Locale.US, "Кеш зображень очищено (звільнено %.2f МБ)", freedMb)
            } else {
                "Кеш зображень очищено"
            }
            showInfoMessage(message)
        }
    }
}