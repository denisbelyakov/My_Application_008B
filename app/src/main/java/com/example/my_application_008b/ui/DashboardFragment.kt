package com.example.my_application_008b.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.my_application_008b.R
import com.example.my_application_008b.data.UserPreferences
import com.example.my_application_008b.databinding.FragmentDashboardBinding
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var userPreferences: UserPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())

        setupObservers()

        binding.btnRefresh.setOnClickListener {
            // Vynucení obnovení UI z toku DataStore
            observeDataStoreOnce()
        }
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    userPreferences.playerNameFlow,
                    userPreferences.vipStatusFlow
                ) { name, isVip ->
                    Pair(name, isVip)
                }.collect { (name, isVip) ->
                    updateUi(name, isVip)
                }
            }
        }
    }

    private fun observeDataStoreOnce() {
        viewLifecycleOwner.lifecycleScope.launch {
            userPreferences.playerNameFlow.collect { name ->
                userPreferences.vipStatusFlow.collect { isVip ->
                    updateUi(name, isVip)
                }
            }
        }
    }

    private fun updateUi(name: String, isVip: Boolean) {
        if (name.isBlank()) {
            binding.tvPlayerName.text = getString(R.string.tv_player_name_default)
        } else {
            binding.tvPlayerName.text = getString(R.string.tv_player_name_format, name)
        }

        val vipStatusStr = if (isVip) getString(R.string.status_on) else getString(R.string.status_off)
        binding.tvVipStatus.text = getString(R.string.tv_vip_status_format, vipStatusStr)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
