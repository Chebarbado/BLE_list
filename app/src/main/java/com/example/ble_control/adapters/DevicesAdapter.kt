package com.example.ble_control.adapters

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ble_control.R
import com.example.ble_control.databinding.ItemDeviceBinding

import kotlinx.coroutines.NonDisposableHandle.parent


class DevicesAdapter : RecyclerView.Adapter<DevicesAdapter.DeviceViewHolder>() {

    private val items = mutableListOf<BluetoothDevice>()
    private var callback: Callback? = null


    @SuppressLint("NotifyDataSetChanged")
    fun update(items: List<BluetoothDevice>) {
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()
    }

    fun addCallback(callback: Callback) {
        this.callback = callback
    }

    override fun onCreateViewHolder(
        p0: ViewGroup,
        p1: Int
    ): DeviceViewHolder {
        val binding =
            ItemDeviceBinding.inflate(LayoutInflater.from(p0.context), p0, false)
        return DeviceViewHolder(binding)
    }

    override fun onBindViewHolder(
        p0: DeviceViewHolder,
        p1: Int
    ) {
        p0.bind(items[p1])
    }

    override fun getItemCount() = items.size

    inner class DeviceViewHolder(private val binding: ItemDeviceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("MissingPermission")
        fun bind(item: BluetoothDevice) {
            itemView.setOnClickListener {
                callback?.onItemClick(item)
            }
            binding.apply {
                nameTV.text = item.name ?: "Unnamed"
                addressTV.text = item.address
            }
        }
    }

    interface Callback {
        fun onItemClick(device: BluetoothDevice)
    }

}