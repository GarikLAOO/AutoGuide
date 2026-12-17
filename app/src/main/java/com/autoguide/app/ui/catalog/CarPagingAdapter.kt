package com.autoguide.app.ui.catalog

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.autoguide.app.R
import com.autoguide.app.data.local.entity.CarWithBrand
import com.autoguide.app.databinding.ItemCarBinding
import com.autoguide.app.util.CurrencyFormatter
import com.autoguide.app.util.FuelCostCalculator
import java.text.NumberFormat
import java.util.Locale

class CarPagingAdapter(
    private val onCarClick: (Int) -> Unit
) : PagingDataAdapter<CarWithBrand, CarPagingAdapter.CarViewHolder>(DIFF_CALLBACK) {

    private var currencyCode: String = CurrencyFormatter.USD

    @SuppressLint("NotifyDataSetChanged")
    fun updateCurrency(newCode: String) {
        if (currencyCode != newCode) {
            currencyCode = newCode
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val binding = ItemCarBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.bind(item)
    }

    inner class CarViewHolder(
        private val binding: ItemCarBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CarWithBrand) {
            val car = item.car
            val brand = item.brand
            val unit = FuelCostCalculator.unitLabelForFuel(car.fuelType)

            binding.tvBrandModel.text = "${brand.name} ${car.model}"
            binding.tvPrice.text = CurrencyFormatter.formatPrice(car.priceUsd, currencyCode)
            binding.tvYearBody.text = "${car.year} • ${car.bodyType} • ${brand.country}"
            binding.tvFuelEngine.text = "${car.fuelType} • ${car.horsepower} к.с."
            binding.tvConsumption.text = "${car.consumption} $unit/100 км"

            binding.ivCarPhoto.load(car.imageUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_car_placeholder)
                error(R.drawable.ic_car_placeholder)
            }

            binding.root.setOnClickListener {
                onCarClick(car.id)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CarWithBrand>() {
            override fun areItemsTheSame(oldItem: CarWithBrand, newItem: CarWithBrand): Boolean =
                oldItem.car.id == newItem.car.id

            override fun areContentsTheSame(oldItem: CarWithBrand, newItem: CarWithBrand): Boolean =
                oldItem == newItem
        }
    }
}