/*
 * SPDX-FileCopyrightText: 2021-2022 NBCO YooMoney LLC
 *
 * SPDX-License-Identifier: MIT
 *
 */

package fr.enedis.grafana.dsl.variables

import fr.enedis.grafana.dsl.datasource.Datasource
import fr.enedis.grafana.dsl.time.Duration

/**
 * Mutable builder to create variables on dashboard.
 *
 * @author Dmitry Komarov
 * @since 14.03.2019
 */
class VariablesBuilder {

    /**
     * Variables on dashboard.
     *
     * This field made public to make [VariablesBuilder] extensible.
     */
    val variables = mutableListOf<Variable>()

    /**
     * Creates *interval* variable.
     *
     * @param durations durations that used as values for variable
     * @param build builder function to setting up variable properties
     */
    fun interval(vararg durations: Duration, build: IntervalVariable.Builder.() -> Unit = {}): VariableDelegate {
        val builder = IntervalVariable.Builder()
        builder.build()

        return VariableDelegate(variables) {
            IntervalVariable(
                name = it,
                displayName = builder.displayName,
                hidingMode = builder.hidingMode,
                values = durations,
                auto = builder.auto,
                stepCount = builder.stepCount,
                minInterval = builder.minInterval
            )
        }
    }


    /**
     * Creates a *query* variable that lists the distinct values of an Elasticsearch keyword field.
     *
     * The variable is generated in the Grafana 13 builder format (a `count` metric grouped by a `terms`
     * aggregation), as described in [ElasticsearchTermsQuery]. The name of the variable is the name of the
     * property it is delegated to.
     *
     * @param datasource Elasticsearch datasource queried for the values.
     * @param field Keyword field whose distinct values become the variable values, for example `hosts`.
     *   Must be set: the default empty string produces an invalid aggregation and the variable returns
     *   no values.
     * @param luceneQuery Lucene filter restricting the documents that are aggregated.
     *   An empty string (means no filter) matches all documents in the datasource and time range.
     * @param build Configures the other variable properties: display name, hiding mode, refresh mode, regex,
     *   sort order, multi-value, include-all, `size` and `timeField`.
     * @return a delegate that registers the variable under the name of the delegated property.
     *
     * Notes:
     * - Elasticsearch returns one bucket per distinct value together with its document count. Grafana can
     *   expose the count as an extra variable value (for example `15120` next to a hostname). Filter it out
     *   with the variable's regex, such as `/^(?!\d+$).+/`.
     * - Grafana variables such as `$datacenter` may be used inside [luceneQuery]. Grafana substitutes them
     *   at run time, and the variable is refreshed when they change.
     *
     * Example:
     * ```
     * val host by variables.query(
     *     datasource = Elasticsearch,
     *     field = "hosts",
     *     luceneQuery = "meta.nna:$nna AND meta.datacenter_name: \$datacenter"
     * ) {
     *     regex = """/^(?!\d+$).+/"""   // removes the doc_count that the new editor can add to the values
     * }
     * ```
     */
    fun query(
        datasource: Datasource,
        field: String,
        luceneQuery: String = "",
        build: QueryVariable.Builder.() -> Unit = {}
    ): VariableDelegate {
        val builder = QueryVariable.Builder()
        builder.build()

        return VariableDelegate(variables) {
            QueryVariable(
                name = it,
                displayName = builder.displayName,
                hidingMode = builder.hidingMode,
                query = ElasticsearchTermsQuery(field, luceneQuery, builder.size, builder.timeField),
                datasource = datasource,
                refreshMode = builder.refreshMode,
                regex = builder.regex,
                sortOrder = builder.sortOrder,
                multiValuesAllowed = builder.multiValuesAllowed,
                includeAllValue = builder.includeAllValue,
                allValue = builder.allValue,
                tags = builder.tags,
                current = builder.current
            )
        }
    }
    /**
     * Creates *custom* variable.
     *
     * @param values values of variable
     * @param build builder function to setting up variable properties
     */
    fun custom(vararg values: String, build: CustomVariable.Builder.() -> Unit = {}): VariableDelegate {
        val builder = CustomVariable.Builder()
        builder.build()

        return VariableDelegate(variables) {
            CustomVariable(
                name = it,
                displayName = builder.displayName,
                hidingMode = builder.hidingMode,
                values = values,
                multiValuesAllowed = builder.multiValuesAllowed,
                includeAllValue = builder.includeAllValue,
                allValue = builder.allValue,
                selectedIndex = builder.selectedIndex
            )
        }
    }

    /**
     * Creates *custom* variable with named option list.
     *
     * @param options options of variable
     * @param build builder function to setting up variable properties
     */
    fun custom(vararg options: VariableValue, build: CustomVariable.Builder.() -> Unit = {}): VariableDelegate {
        val builder = CustomVariable.Builder()
        builder.build()

        return VariableDelegate(variables) {
            CustomVariable(
                name = it,
                displayName = builder.displayName,
                hidingMode = builder.hidingMode,
                options = options.asList(),
                multiValuesAllowed = builder.multiValuesAllowed,
                includeAllValue = builder.includeAllValue,
                allValue = builder.allValue,
                selectedIndex = builder.selectedIndex
            )
        }
    }

    /**
     * Creates *constant*.
     *
     * @param value a value of constant
     * @param build builder function to setting up variable properties
     */
    fun constant(value: String, build: ConstantVariable.Builder.() -> Unit = {}): VariableDelegate {
        val builder = ConstantVariable.Builder()
        builder.build()

        return VariableDelegate(variables) {
            ConstantVariable(
                name = it,
                displayName = builder.displayName,
                hidingMode = builder.hidingMode,
                value = value
            )
        }
    }

    /**
     * Creates *textBox* variable.
     *
     * @param defaultValue a default value of text box
     * @param build builder function to setting up variable properties
     */
    fun textBox(defaultValue: String = "", build: TextBoxVariable.Builder.() -> Unit = {}): VariableDelegate {
        val builder = TextBoxVariable.Builder()
        builder.build()

        return VariableDelegate(variables) {
            TextBoxVariable(
                name = it,
                displayName = builder.displayName,
                hidingMode = builder.hidingMode,
                defaultValue = defaultValue
            )
        }
    }
}