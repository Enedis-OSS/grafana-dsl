package fr.enedis.grafana.dsl.variables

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