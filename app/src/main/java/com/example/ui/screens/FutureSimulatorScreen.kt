package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.FutureProjectionSummary
import com.example.data.model.WhatIfComparison
import com.example.data.model.WhatIfScenarioType
import com.example.data.repository.FinanceCalculators
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.NavyPrimary

@Composable
fun FutureSimulatorScreen(
    projection: FutureProjectionSummary,
    selectedHorizonYears: Int,
    currentAge: Int,
    monthlySavings: Double,
    whatIfScenarios: List<WhatIfComparison>,
    selectedWhatIf: WhatIfScenarioType,
    onHorizonSelected: (Int) -> Unit,
    onAgeChanged: (Int) -> Unit,
    onMonthlySavingsChanged: (Double) -> Unit,
    onWhatIfSelected: (WhatIfScenarioType) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("future_simulator_hero"),
            shape = RoundedCornerShape(20.dp),
            color = NavyPrimary,
            shadowElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Indigo600),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Future Projection",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Financial Future Simulator",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "See how your financial habits compound over time",
                            style = MaterialTheme.typography.bodySmall.copy(color = Indigo100)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Big Projected Corpus at selected Horizon
                Text(
                    text = "Projected Wealth at Age ${currentAge + selectedHorizonYears} ($selectedHorizonYears Years)",
                    style = MaterialTheme.typography.labelMedium.copy(color = Indigo100)
                )
                Text(
                    text = if (projection.hasEnoughData) CurrencyFormatter.formatINR(projection.endSavings) else "--",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    ),
                    modifier = Modifier.testTag("projected_corpus_text")
                )

                if (!projection.hasEnoughData) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add your income/expenses or move the Monthly Savings slider below to simulate your future.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Indigo100)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Breakdown pills: Total Invested vs Compounding Growth
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Navy900.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Your Contributions",
                                style = MaterialTheme.typography.labelSmall.copy(color = Indigo100)
                            )
                            Text(
                                text = CurrencyFormatter.formatINR(projection.totalInvested),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldGreen.copy(alpha = 0.2f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Compound Returns",
                                style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen)
                            )
                            Text(
                                text = "+${CurrencyFormatter.formatINR(projection.totalInterestEarned)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen
                                )
                            )
                        }
                    }
                }
            }
        }

        // Horizon Selector (5, 10, 20 Years)
        Card(
            modifier = Modifier.fillMaxWidth().testTag("horizon_selector_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Projection Timeframe",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 20).forEach { years ->
                        val isSelected = selectedHorizonYears == years
                        FilterChip(
                            selected = isSelected,
                            onClick = { onHorizonSelected(years) },
                            label = {
                                Text(
                                    text = "$years Years (${currentAge + years} yrs)",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("horizon_chip_$years")
                        )
                    }
                }
            }
        }

        // Interactive Adjustment Controls
        Card(
            modifier = Modifier.fillMaxWidth().testTag("simulator_controls_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Personalize Your Simulation",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                // Current Age Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Current Age",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "$currentAge years",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Slider(
                        value = currentAge.toFloat(),
                        onValueChange = { onAgeChanged(it.toInt()) },
                        valueRange = 18f..65f,
                        steps = 46,
                        colors = SliderDefaults.colors(
                            thumbColor = NavyPrimary,
                            activeTrackColor = NavyPrimary
                        ),
                        modifier = Modifier.testTag("age_slider")
                    )
                }

                // Monthly Savings Amount Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Monthly Savings / SIP",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = CurrencyFormatter.formatINR(monthlySavings),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                        )
                    }
                    val clampedSavings = monthlySavings.toFloat().coerceIn(0f, 100000f)
                    Slider(
                        value = clampedSavings,
                        onValueChange = { onMonthlySavingsChanged(it.toDouble()) },
                        valueRange = 0f..100000f,
                        steps = 99,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldGreen,
                            activeTrackColor = EmeraldGreen
                        ),
                        modifier = Modifier.testTag("monthly_savings_slider")
                    )
                }
            }
        }

        // Multi-Year Milestones Summary Cards (5, 10, 20 Years Side-by-Side)
        Text(
            text = "Wealth Milestones at a Glance",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val y5 = FinanceCalculators.calculateFutureProjection(
                currentAge = currentAge,
                monthlySavings = monthlySavings,
                horizonYears = 5
            ).endSavings
            val y10 = FinanceCalculators.calculateFutureProjection(
                currentAge = currentAge,
                monthlySavings = monthlySavings,
                horizonYears = 10
            ).endSavings
            val y20 = FinanceCalculators.calculateFutureProjection(
                currentAge = currentAge,
                monthlySavings = monthlySavings,
                horizonYears = 20
            ).endSavings

            MilestoneCard(
                years = "5 Years",
                age = currentAge + 5,
                corpus = y5,
                multiplier = "10% p.a.",
                modifier = Modifier.weight(1f)
            )
            MilestoneCard(
                years = "10 Years",
                age = currentAge + 10,
                corpus = y10,
                multiplier = "10% p.a.",
                modifier = Modifier.weight(1f)
            )
            MilestoneCard(
                years = "20 Years",
                age = currentAge + 20,
                corpus = y20,
                multiplier = "10% p.a.",
                modifier = Modifier.weight(1f)
            )
        }

        // WHAT-IF DECISION LAB
        Text(
            text = "🧪 What-If Decision Lab",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Test real-life financial choices side-by-side to see their 10-year compounding impact.",
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )

        whatIfScenarios.forEach { item ->
            val isSelected = selectedWhatIf == item.scenario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onWhatIfSelected(item.scenario) }
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .testTag("what_if_card_${item.scenario.name}"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Indigo50.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.scenario.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (item.difference10Yr >= 0) EmeraldLight else AlertRed.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = if (item.difference10Yr >= 0) "+${CurrencyFormatter.formatINR(item.difference10Yr)}"
                                else "-${CurrencyFormatter.formatINR(-item.difference10Yr)}",
                                color = if (item.difference10Yr >= 0) EmeraldGreen else AlertRed,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.scenario.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Baseline vs Scenario comparison
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Current Path (10 Yrs)",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = CurrencyFormatter.formatINR(item.currentPath10YrSavings),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Alternative Path (10 Yrs)",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = CurrencyFormatter.formatINR(item.alternativePath10YrSavings),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.difference10Yr >= 0) EmeraldGreen else AlertRed
                                )
                            )
                        }
                    }

                    if (isSelected) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Insight",
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.explanation,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mandatory Financial Disclaimer
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("simulator_disclaimer"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Disclaimer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Illustrative projection only based on historical 10% equity compounding assumptions and consistent savings. Actual financial outcomes depend on market fluctuations, inflation, and unexpected emergencies. PaisaWise promotes financial awareness, not SEBI-registered investment advice.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun MilestoneCard(
    years: String,
    age: Int,
    corpus: Double,
    multiplier: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = years,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            )
            Text(
                text = "Age $age",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
            Text(
                text = CurrencyFormatter.formatINR(corpus),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = EmeraldLight
            ) {
                Text(
                    text = multiplier,
                    color = EmeraldGreen,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
