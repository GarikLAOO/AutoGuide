package com.autoguide.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.autoguide.app.AutoGuideApp
import com.autoguide.app.R
import com.autoguide.app.databinding.FragmentAuthBinding
import com.autoguide.app.viewmodel.AppViewModelFactory
import com.autoguide.app.viewmodel.AuthUiState
import com.autoguide.app.viewmodel.AuthViewModel

class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        AppViewModelFactory(requireActivity().application as AutoGuideApp)
    }

    private var isRegisterMode = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Якщо користувач уже авторизований або в гостьовій сесії — одразу в каталог
        if (viewModel.hasActiveSession()) {
            findNavController().navigate(R.id.action_authFragment_to_catalogFragment)
            return
        }

        setupListeners()
        observeUiState()
    }

    private fun setupListeners() {
        binding.toggleAuthMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            isRegisterMode = checkedId == R.id.btnModeRegister
            binding.tilName.isVisible = isRegisterMode
            binding.tilConfirmPassword.isVisible = isRegisterMode
            binding.btnSubmit.text = if (isRegisterMode) "Зареєструватися" else "Увійти"
            binding.tvError.isVisible = false
            viewModel.resetState()
        }

        binding.btnSubmit.setOnClickListener {
            val email = binding.etEmail.text?.toString().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()

            if (isRegisterMode) {
                val name = binding.etName.text?.toString().orEmpty()
                val confirm = binding.etConfirmPassword.text?.toString().orEmpty()
                viewModel.register(name, email, password, confirm)
            } else {
                viewModel.login(email, password)
            }
        }

        binding.btnGuest.setOnClickListener {
            viewModel.continueAsGuest()
        }
    }

    private fun observeUiState() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthUiState.Idle -> {
                    binding.progressBar.isVisible = false
                    binding.btnSubmit.isEnabled = true
                    binding.tvError.isVisible = false
                }
                is AuthUiState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.btnSubmit.isEnabled = false
                    binding.tvError.isVisible = false
                }
                is AuthUiState.Authenticated -> {
                    binding.progressBar.isVisible = false
                    findNavController().navigate(R.id.action_authFragment_to_catalogFragment)
                }
                is AuthUiState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.btnSubmit.isEnabled = true
                    binding.tvError.text = state.message
                    binding.tvError.isVisible = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}