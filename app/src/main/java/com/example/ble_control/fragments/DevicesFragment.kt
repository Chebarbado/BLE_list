package com.example.ble_control.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ble_control.R
import com.example.ble_control.adapters.DevicesAdapter
import com.example.ble_control.databinding.FragmentDevicesBinding
import android.bluetooth.BluetoothDevice
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.example.ble_control.viewmodel.DevicesViewModel


class DevicesFragment : Fragment(), DevicesAdapter.Callback {

    private var _binding: FragmentDevicesBinding? = null
    private val binding: FragmentDevicesBinding get() = _binding!!

    private val devicesAdapter = DevicesAdapter()

    private val deviceViewModel: DevicesViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDevicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onStart() {
        super.onStart()
        subsctibeOnDeviceViewModel()
    }

    @SuppressLint("MissingPermission")
    override fun onStop() {
        super.onStop()
        deviceViewModel.stopScan()
    }

    private fun subsctibeOnDeviceViewModel() {
        deviceViewModel.devices.observe(
            viewLifecycleOwner,
            { devices -> devicesAdapter.update(devices) })
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.devicesRV.apply {
            addItemDecoration(DividerItemDecoration(requireContext(), RecyclerView.VERTICAL))
            layoutManager = LinearLayoutManager(requireContext())
            adapter = devicesAdapter
        }

        devicesAdapter.addCallback(this)

        binding.startScanBtn.setOnClickListener {
            checkLocation.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    override fun onItemClick(device: BluetoothDevice) {
        Toast.makeText(
            requireContext(),
            "Connection to device ${device.address}",
            Toast.LENGTH_SHORT
        ).show()
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ControlFragment.newInstance(device.address)).commit()
    }

    @SuppressLint("MissingPermission")
    private val checkLocation =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                deviceViewModel.startScan()
            }
        }

    companion object {
        fun newInstance() = DevicesFragment()
    }
}