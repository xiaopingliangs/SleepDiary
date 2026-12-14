package app.sleepdiary.offline.domain.link

data class TopicDefinition(
    val topicId: String,
    val beliefId: String,
    val experienceId: String,
    val contentVersionId: String,
    val contentIds: List<String>,
    val boundaryNotice: String,
    val active: Boolean = true
) {
    init {
        require(topicId.isNotBlank()) { "topicId must not be blank" }
        require(beliefId.isNotBlank()) { "beliefId must not be blank" }
        require(experienceId.isNotBlank()) { "experienceId must not be blank" }
        require(contentVersionId.isNotBlank()) { "contentVersionId must not be blank" }
        require(contentIds.isNotEmpty() && contentIds.all(String::isNotBlank)) {
            "contentIds must be non-empty and contain no blank IDs"
        }
        require(boundaryNotice.isNotBlank()) { "boundaryNotice must not be blank" }
    }
}

/**
 * Read-only topic metadata. Titles, course body and source locators remain in the
 * existing Education registry and are intentionally not duplicated here.
 */
data class TopicCatalog(
    val topics: List<TopicDefinition>,
    val catalogVersion: String = CognitiveLinkVersions.TOPIC_CATALOG
) {
    init {
        require(catalogVersion.isNotBlank()) { "catalogVersion must not be blank" }
        require(topics.map { it.topicId }.distinct().size == topics.size) {
            "topicId must be unique"
        }
    }

    fun activeById(topicId: String): TopicDefinition? =
        topics.firstOrNull { it.topicId == topicId && it.active }
}
