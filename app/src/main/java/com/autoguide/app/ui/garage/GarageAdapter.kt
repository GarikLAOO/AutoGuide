package com.autoguide.app.ui.garage

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.autoguide.app.R
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.databinding.ItemGarageCarBinding
import com.autoguide.app.util.CurrencyFormatter


class GarageAdapter(
    private val onCarClick: (Int) -> Unit,
    private val onEditNoteClick: (GarageCarWithDetails) -> Unit,
    private val onDeleteClick: (Int) -> Unit
) : ListAdapter<GarageCarWithDetails, GarageAdapter.GarageViewHolder>(DIFF_CALLBACK) {

    private var currencyCode: String = CurrencyFormatter.USD

    @SuppressLint("NotifyDataSetChanged")
    fun updateCurrency(newCode: String) {
        if (currencyCode != newCode) {
            currencyCode = newCode
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GarageViewHolder {
        val binding = ItemGarageCarBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GarageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GarageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GarageViewHolder(
        private val binding: ItemGarageCarBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GarageCarWithDetails) {
            val car = item.carWithBrand.car
            val brand = item.carWithBrand.brand
            val garage = item.garageItem
            val price = CurrencyFormatter.formatPrice(car.priceUsd, currencyCode)

            binding.tvGarageTitle.text = "${brand.name} ${car.model}"
            binding.tvGarageSubtitle.text = "${car.year} • ${car.fuelType} • $price"
            binding.tvGarageStatus.text = garage.status
            binding.tvGarageNote.text = if (garage.note.isBlank()) {
                "Нотатка не додана"
            } else {
                "Нотатка: ${garage.note}"
            }

            binding.ivGarageCar.load(car.imageUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_car_placeholder)
                error(R.drawable.ic_car_placeholder)
            }

            binding.root.setOnClickListener { onCarClick(car.id) }
            binding.btnEditNote.setOnClickListener { onEditNoteClick(item) }
            binding.btnDeleteGarage.setOnClickListener { onDeleteClick(car.id) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<GarageCarWithDetails>() {
            override fun areItemsTheSame(
                oldItem: GarageCarWithDetails,
                newItem: GarageCarWithDetails
            ): Boolean = oldItem.garageItem.id == newItem.garageItem.id

            override fun areContentsTheSame(
                oldItem: GarageCarWithDetails,
                newItem: GarageCarWithDetails
            ): Boolean = oldItem == newItem
        }
    }
}