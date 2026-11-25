package fr.uha.hassenforder.easy.waiter.database.feed

import android.util.JsonReader
import fr.uha.hassenforder.easy.waiter.model.CCAType
import java.io.IOException

data class JsonException (
    override val message : String
) : RuntimeException(message)

data class CategoryTreeReader (private val input : JsonReader)
{
    @Throws(IOException::class)
    private fun readCategoryTreeArray(input: JsonReader): List<FeedCategoryTree> {
        val categories: MutableList<FeedCategoryTree> = ArrayList()
        input.beginArray ()
        while (input.hasNext()) {
            val category = readCategoryTree(input)
            categories.add(category)
        }
        input.endArray ()
        return categories
    }

    @Throws(IOException::class)
    private fun readCategoryTree(input: JsonReader): FeedCategoryTree {
        var type : CCAType? = null
        var label : String? = null
        var labelId : Int? = null
        var labelIdName : String? = null
        var hidden : Boolean? = null
        var link : String? = null
        var price : Int? = null
        var noCheck : Boolean? = null
        var children : List<FeedCategoryTree>? = null
        input.beginObject()
        while (input.hasNext()) {
            val name = input.nextName()
            if (name == "type") type = CCAType.valueOf(input.nextString())
            if (name == "label") label = input.nextString()
            if (name == "labelId") labelId = input.nextInt()
            if (name == "labelIdName") labelIdName = input.nextString()
            if (name == "hidden") hidden = input.nextBoolean()
            if (name == "link") link = input.nextString()
            if (name == "price") price = input.nextInt()
            if (name == "noCheck") noCheck = input.nextBoolean()
            if (name == "children") children = readCategoryTreeArray(input)
        }
        input.endObject()
        if (type == null) throw JsonException("no type")
        if (hidden == null) hidden = false
        if (price == null) price = 0
        if (noCheck == null) noCheck = false
        if (children == null) children = emptyList()
        return FeedCategoryTree(
            type,
            label,
            labelId,
            labelIdName,
            hidden,
            link,
            price,
            children,
            noCheck,
        )
    }

    fun provideCategoryTree(): FeedCategoryTree? {
        try {
            val tree = readCategoryTree(input)
            input.close()
            return tree
        }
        catch (_ :IOException) {
            input.close()
            return null
        }
    }

}