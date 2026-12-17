package com.autoguide.app.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.autoguide.app.data.local.entity.CarWithBrand
import com.autoguide.app.util.FuelCostCalculator
import com.autoguide.app.util.FuelCostResult
import com.autoguide.app.viewmodel.CarDetailViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import com.autoguide.app.R
import com.autoguide.app.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarDetailScreen(
    viewModel: CarDetailViewModel,
    onBackClick: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    val carWithBrand by viewModel.car.observeAsState()
    val isInGarage by viewModel.isInGarage.observeAsState(false)
    val currencyCode by viewModel.currencyCode.observeAsState(CurrencyFormatter.USD)
    val authRequired by viewModel.authRequiredEvent.observeAsState(false)

    if (authRequired) {
        AlertDialog(
            onDismissRequest = { viewModel.consumeAuthRequiredEvent() },
            title = { Text("Потрібна авторизація") },
            text = { Text("Щоб додавати автомобілі до власного гаража та залишати нотатки, увійдіть в акаунт або зареєструйтесь.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.consumeAuthRequiredEvent()
                        onNavigateToAuth()
                    }
                ) {
                    Text("Увійти")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.consumeAuthRequiredEvent() }) {
                    Text("Скасувати")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titleText = carWithBrand?.let { "${it.brand.name}${it.car.model}" }
                        ?: "Деталі автомобіля"
                    Text(text = titleText, maxLines = 1)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val item = carWithBrand
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            CarDetailContent(
                item = item,
                isInGarage = isInGarage,
                currencyCode = currencyCode,
                onToggleGarage = { viewModel.toggleGarage() },
                onCalculate = { consumption, distance, price ->
                    viewModel.calculateFuelCost(consumption, distance, price)
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun CarDetailContent(
    item: CarWithBrand,
    isInGarage: Boolean,
    currencyCode: String,
    onToggleGarage: () -> Unit,
    onCalculate: (Double, Int, Double) -> FuelCostResult,
    modifier: Modifier = Modifier
) {
    val car = item.car
    val brand = item.brand

    val formattedPrice = remember(car.priceUsd, currencyCode) {
        CurrencyFormatter.formatPrice(car.priceUsd, currencyCode)
    }
    val unitLabel = FuelCostCalculator.unitLabelForFuel(car.fuelType)

    // Стан анімованих розгортуваних секцій
    var specsExpanded by remember { mutableStateOf(true) }
    var safetyExpanded by remember { mutableStateOf(false) }

    // Стан інтерактивного калькулятора витрат
    var monthlyKm by remember { mutableFloatStateOf(1000f) }
    var priceInput by remember(car.fuelType) {
        mutableStateOf(FuelCostCalculator.defaultPriceForFuel(car.fuelType).toString())
    }
    val parsedPrice = priceInput.replace(',', '.').toDoubleOrNull() ?: 0.0
    val fuelResult = onCalculate(car.consumption, monthlyKm.roundToInt(), parsedPrice)

    // Анімація кольору кнопки «У гараж»
    val garageButtonColor by animateColorAsState(
        targetValue = if (isInGarage) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
        label = "garageButtonColor"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        AsyncImage(
            model = car.imageUrl,
            contentDescription = "${brand.name} ${car.model}",
            placeholder = painterResource(R.drawable.ic_car_placeholder),
            error = painterResource(R.drawable.ic_car_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${brand.name}${car.model}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${car.year} •${car.bodyType} • ${brand.country}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant )
                }
                    Text( text = "$formattedPrice",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                        )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Анімована кнопка збереження в гараж
            Button(
                onClick = onToggleGarage,
                colors = ButtonDefaults.buttonColors(
                    containerColor = garageButtonColor,
                    contentColor = if (isInGarage) Color.White else MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = if (isInGarage) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isInGarage) "У моєму гаражі (прибрати)" else "Додати в мій гараж",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Короткі плашки ключових параметрів
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip(
                    label = "Потужність",
                    value = "${car.horsepower} к.с.",
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "0–100 км/год",
                    value = "${car.acceleration} с",
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Витрата",
                    value = "${car.consumption}$unitLabel",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Секція 1 (анімована): Технічні характеристики
            ExpandableSectionCard(
                title = "Технічні характеристики",
                expanded = specsExpanded,
                onToggle = { specsExpanded = !specsExpanded }
            ) {
                SpecRow("Двигун", car.engine)
                SpecRow("Тип пального", car.fuelType)
                SpecRow("Коробка передач", car.transmission)
                SpecRow("Привід", car.drivetrain)
                SpecRow("Тип кузова", car.bodyType)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Секція 2 (анімована): Опис та безпека
            ExpandableSectionCard(
                title = "Опис та безпека",
                expanded = safetyExpanded,
                onToggle = { safetyExpanded = !safetyExpanded }
            ) {
                Text(
                    text = car.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                SpecRow("Рейтинг безпеки", car.safetyRating)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Секція 3: Інтерактивний калькулятор витрат
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Калькулятор витрат на утримання",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Пробіг за місяць:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${monthlyKm.roundToInt()} км",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = monthlyKm,
                        onValueChange = { monthlyKm = it },
                        valueRange = 200f..3000f,
                        steps = 27
                    )

                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Ціна за 1 $unitLabel (грн)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))

                    SpecRow("Витрата на місяць", "${fuelResult.monthlyUnits}$unitLabel")
                    SpecRow("Вартість за місяць", "${fuelResult.monthlyCost.roundToInt()} грн")
                    SpecRow("Вартість за рік", "${fuelResult.yearlyCost.roundToInt()} грн")
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ExpandableSectionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 10.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}