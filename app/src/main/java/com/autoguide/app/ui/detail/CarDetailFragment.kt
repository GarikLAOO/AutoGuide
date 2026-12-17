package com.autoguide.app.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.autoguide.app.AutoGuideApp
import com.autoguide.app.R
import com.autoguide.app.ui.theme.AutoGuideTheme
import com.autoguide.app.viewmodel.AppViewModelFactory
import com.autoguide.app.viewmodel.CarDetailViewModel

class CarDetailFragment : Fragment() {

    private val viewModel: CarDetailViewModel by viewModels {
        AppViewModelFactory(requireActivity().application as AutoGuideApp)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val carId = arguments?.getInt("carId", -1) ?: -1
        if (carId != -1) {
            viewModel.loadCar(carId)
        }

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AutoGuideTheme {
                    CarDetailScreen(
                        viewModel = viewModel,
                        onBackClick = { findNavController().navigateUp() },
                        onNavigateToAuth = {
                            viewModel.clearSessionForAuth()
                            findNavController().navigate(R.id.action_carDetailFragment_to_authFragment)
                        }
                    )
                }
            }
        }
    }
}