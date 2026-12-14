package app.sleepdiary.offline.data.education

import android.content.res.AssetManager
import app.sleepdiary.offline.domain.link.CognitiveLinkVersions
import app.sleepdiary.offline.domain.link.TopicCatalog
import app.sleepdiary.offline.domain.link.TopicDefinition
import org.json.JSONObject

/** Loads the packaged, read-only topic catalog. Malformed input fails closed at the caller. */
object TopicCatalogLoader {
    const val ASSET_PATH = "education/education_topic_catalog_1_0.json"

    fun fromAssets(assets: AssetManager): TopicCatalog {
        val text = assets.open(ASSET_PATH).use { it.readBytes().toString(Charsets.UTF_8) }
        return parse(text)
    }

    fun parse(text: String): TopicCatalog {
        val root = JSONObject(text)
        val catalogVersion = root.getString("catalogVersion")
        require(catalogVersion == CognitiveLinkVersions.TOPIC_CATALOG) {
            "Unsupported topic catalog version: $catalogVersion"
        }

        val array = root.getJSONArray("topics")
        val topics = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val contentIds = item.getJSONArray("contentIds")
            TopicDefinition(
                topicId = item.getString("topicId"),
                beliefId = item.getString("beliefId"),
                experienceId = item.getString("experienceId"),
                contentVersionId = item.getString("contentVersionId"),
                contentIds = (0 until contentIds.length()).map { contentIds.getString(it) },
                boundaryNotice = item.getString("boundaryNotice"),
                active = item.optBoolean("active", true)
            )
        }

        require(topics.isNotEmpty()) { "Topic catalog must contain at least one topic" }
        require(topics.all { it.contentVersionId == CognitiveLinkVersions.CONTENT_VERSION }) {
            "Topic catalog content version does not match the packaged Education content version"
        }
        return TopicCatalog(topics = topics, catalogVersion = catalogVersion)
    }
}
