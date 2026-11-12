package com.example.my_application_008b.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.my_application_008b.R
import com.example.my_application_008b.data.UserPreferences
import com.example.my_application_008b.databinding.FragmentSettingsBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var userPreferences: UserPreferences

    private var interactiveClickCount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())

        loadSavedSettings()
        setupListeners()
    }

    private fun loadSavedSettings() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val initialName = userPreferences.playerNameFlow.first()
                val initialVip = userPreferences.vipStatusFlow.first()

                if (_binding != null) {
                    binding.etPlayerName.setText(initialName)
                    binding.switchVip.isChecked = initialVip
                }
            }
        }
    }

    private fun setupListeners() {
        // Navazující úkol: Nezávislý interaktivní prvek
        // Reaguje okamžitě na dotyk i během toho, co probíhá ukládání (delay 3000ms)
        binding.btnInteractive.setOnClickListener {
            interactiveClickCount++
            binding.btnInteractive.text = getString(R.string.btn_interactive_format, interactiveClickCount)
        }

        // Tlačítko Uložit
        binding.btnSave.setOnClickListener {
            val newName = binding.etPlayerName.text.toString().trim()
            val newVip = binding.switchVip.isChecked

            // Asynchronní blok pomocí lifecycleScope.launch
            viewLifecycleOwner.lifecycleScope.launch {
                // Načtení předchozích hodnot pro možnost tlačítka "Zpět" (Undo)
                val previousName = userPreferences.playerNameFlow.first()
                val previousVip = userPreferences.vipStatusFlow.first()

                // Neblokující příkaz delay(3000) (nahrazuje Thread.sleep(3000))
                // Hlavní vlákno zůstává volné -> ProgressBar se plynule točí a btnInteractive reaguje!
                delay(3000)

                // Synchronní/Asynchronní zápis do DataStore
                userPreferences.saveUserSettings(newName, newVip)

                // Úspěch oznamte pomocí spodní lišty Snackbar s tlačítkem "Zpět"
                Snackbar.make(binding.root, R.string.save_success, Snackbar.LENGTH_LONG)
                    .setAction(R.string.btn_undo) {
                        // Tlačítko "Zpět" vrací původní data
                        viewLifecycleOwner.lifecycleScope.launch {
                            userPreferences.saveUserSettings(previousName, previousVip)
                            binding.etPlayerName.setText(previousName)
                            binding.switchVip.isChecked = previousVip
                            Toast.makeText(requireContext(), R.string.save_undone, Toast.LENGTH_SHORT).show()
                        }
                    }
                    .show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
