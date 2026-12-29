/*
 * SPDX-FileCopyrightText: 2026 Youssef BAHRAR
 *
 * SPDX-License-Identifier: MIT
 *
 */
package fr.enedis.grafana.dsl.variables

/**
 * Describes an Elasticsearch **terms lookup** used as a Grafana *query variable*.
 *
 * The lookup returns the distinct values of a keyword [field] among the documents
 * matching [luceneQuery]. It replaces the legacy `{"find": "terms", ...}` string query,
 * which the Grafana 13 variable editor treats as deprecated.
 *
 * The serialized form is the *builder* model of the new editor: a `count` metric grouped by a
 * `terms` bucket aggregation on [field]. It is meant for **v1 (classic JSON) dashboards**, where the
 * datasource sits on the variable itself and `query` is a flat object (see [toSpecMap]).
 *
 * @property field Keyword field whose distinct values become the variable values
 * @property luceneQuery Lucene filter restricting the documents that are aggregated.
 * @property size Maximum number of distinct values returned (the terms aggregation size). Defaults to 100.
 * @property timeField Date field used to apply the dashboard time range, `@timestamp_second` by default.
 *   It must match the time field configured on the Elasticsearch datasource.
 */
class ElasticsearchTermsQuery(
    val field: String,
    val luceneQuery: String = "",
    val size: Int = 100,
    val timeField: String = "@timestamp_second"
) {
    /** Flat query object for a v1 (classic JSON) query variable. */
    fun toSpecMap(): Map<String, Any?> = mapOf(
        "alias" to "",
        "bucketAggs" to listOf(
            mapOf(
                "field" to field,
                "id" to "2",
                "settings" to mapOf(
                    "min_doc_count" to "1",
                    "order" to "desc",
                    "orderBy" to "_term",
                    "size" to size.toString()
                ),
                "type" to "terms"
            )
        ),
        "editorType" to "builder",
        "meta" to emptyMap<String, Any?>(),
        "metrics" to listOf(mapOf("id" to "1", "type" to "count")),
        "preserveQuery" to true,
        "query" to luceneQuery,
        "queryType" to "lucene",
        "refId" to "ElasticsearchVariableQueryEditor-VariableQuery",
        "timeField" to timeField
    )
}