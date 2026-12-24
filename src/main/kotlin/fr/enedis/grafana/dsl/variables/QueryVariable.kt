/*
 * SPDX-FileCopyrightText: 2021-2022 NBCO YooMoney LLC
 *
 * SPDX-License-Identifier: MIT
 *
 */

package fr.enedis.grafana.dsl.variables

import fr.enedis.grafana.dsl.DashboardElement
import fr.enedis.grafana.dsl.datasource.Datasource
import fr.enedis.grafana.dsl.json.jsonObject

/**
 * Variable that uses query from given datasource to define variable values.
 *
 * @author Dmitry Komarov
 * @since 7/21/18
 */
class QueryVariable private constructor(
    private val delegate: Variable,
    private val datasource: Datasource,
    private val terms: ElasticsearchTermsQuery,
    private val refreshMode: RefreshMode,
    private val regex: String?,
    private val sortOrder: SortOrder,
    private val multiValuesAllowed: Boolean,
    private val includeAllValue: Boolean,
    private val allValue: String?,
    private val tags: VariableTags?,
    private val current: CurrentVariableValue?
) : Variable by delegate {

    /**
     * Public constructor for [QueryVariable].
     *
     * @param query Elasticsearch terms query used to retrieve variable values
     * (see [ElasticsearchTermsQuery]).
     * @see Builder for the other parameters.
     */
    constructor(
        name: String,
        displayName: String?,
        hidingMode: HidingMode,
        query: ElasticsearchTermsQuery,
        datasource: Datasource,
        refreshMode: RefreshMode,
        regex: String?,
        sortOrder: SortOrder,
        multiValuesAllowed: Boolean,
        includeAllValue: Boolean,
        allValue: String?,
        tags: VariableTags?,
        current: CurrentVariableValue?
    ) : this(
        delegate = BaseVariable(
            name = name,
            displayName = displayName,
            type = "query",
            hidingMode = hidingMode
        ),
        datasource = datasource,
        terms = query,
        refreshMode = refreshMode,
        regex = regex,
        sortOrder = sortOrder,
        multiValuesAllowed = multiValuesAllowed,
        includeAllValue = includeAllValue,
        allValue = allValue,
        tags = tags,
        current = current
    )

    override fun toJson() = jsonObject(delegate.toJson()) {
        "datasource" to datasource.asDatasourceRefOrName()
        if (terms != null) {
            "definition" to terms.luceneQuery
            "query" to terms.toSpecMap()
        }
        "refresh" to refreshMode.mode
        "regex" to regex
        "sort" to sortOrder.code
        "multi" to multiValuesAllowed
        "includeAll" to includeAllValue
        if (includeAllValue) {
            "allValue" to allValue
        }
        if (tags != null) {
            embed(tags)
        }
        if (current != null) {
            "current" to current
        }
    }

    /**
     * Mutable builder for setting up unnecessary properties for [QueryVariable].
     */
    @DashboardElement
    class Builder {

        var displayName: String? = null

        var hidingMode: HidingMode = HidingMode.VARIABLE

        var refreshMode: RefreshMode = RefreshMode.ON_DASHBOARD_LOAD

        var regex: String? = null

        var sortOrder: SortOrder = SortOrder.NUMERICAL_ASC

        var multiValuesAllowed: Boolean = false

        var includeAllValue: Boolean = false

        var allValue: String? = null

        var tags: VariableTags? = null

        var current: CurrentVariableValue? = null

        var size: Int = 100

        var timeField: String = "@timestamp_second"
    }
}