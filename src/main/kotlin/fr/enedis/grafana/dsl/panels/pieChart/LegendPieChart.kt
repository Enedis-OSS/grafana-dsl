/*
 * SPDX-FileCopyrightText: 2023-2025 Enedis
 *
 * SPDX-License-Identifier: MIT
 *
 */

package fr.enedis.grafana.dsl.panels.pieChart

import fr.enedis.grafana.dsl.json.Json
import fr.enedis.grafana.dsl.json.jsonObject
import org.json.JSONObject

class LegendPieChart(
    private val displayMode: DisplayModePieChart = DisplayModePieChart.LIST,
    private val placement: ComponentPlacementPieChart = ComponentPlacementPieChart.BOTTOM,
    private val values: List<ValuesPieChart> = emptyList()
) : Json<JSONObject> {

    override fun toJson(): JSONObject = jsonObject {
        "displayMode" to displayMode.value
        "placement" to placement.value
        if (DisplayModePieChart.HIDDEN == displayMode) {
            "showLegend" to false
        }
        if (values.isNotEmpty()) {
            "values" to values.map { it.value }
        }
    }
}

class LegendPieChartBuilder {
    var displayMode: DisplayModePieChart = DisplayModePieChart.LIST
    var placement: ComponentPlacementPieChart = ComponentPlacementPieChart.BOTTOM
    var values: List<ValuesPieChart> = emptyList()
    fun createLegend(): LegendPieChart {
        return LegendPieChart(displayMode = displayMode, placement = placement, values = values)
    }
}