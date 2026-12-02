package fr.uha.hassenforder.easy.waiter.database.feed

import android.content.Context
import android.util.JsonReader
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import fr.uha.hassenforder.easy.android.model.FlexibleText
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.WaiterDatabase
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.model.ReservationMode
import fr.uha.hassenforder.easy.waiter.model.Table
import java.io.IOException
import java.io.InputStreamReader
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.random.Random

class FeedDatabase (
    val context : Context,
    val db : WaiterDatabase
) {

    @Suppress("EmptyMethod")
    private fun populateMany() {
    }

    @Suppress("EmptyMethod")
    private fun populateSingle() {
    }

    private val shortCategoriesToFeed =
        FeedCategoryTree (
            type = CCAType.ROOT,
            labelId = R.string.category_order,
            children = listOf(
                FeedCategoryTree (
                    type = CCAType.SUB_MENU,
                    label = "Starter",
                    children = listOf(
                        FeedCategoryTree (
                            type = CCAType.WORKPLACE,
                            label = "Cook",
                            noCheck = true,
                        )
                    )
                ),
                FeedCategoryTree (
                    type = CCAType.SUB_MENU,
                    label = "Dessert",
                    children = listOf(
                        FeedCategoryTree (
                            type = CCAType.PRICE,
                            price = 300,
                        ),
                        FeedCategoryTree (
                            type = CCAType.WORKPLACE,
                            label = "Pastry cook",
                            noCheck = true,
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "lactée",
                        ),
                    ),
                ),
            ),
        )
/*
    private val fullCategoriesToFeed =
        FeedCategoryTree (
            type = CCAType.ROOT,
            labelId = R.string.category_order,
            children = listOf(
                FeedCategoryTree (
                    type = CCAType.SUB_MENU,
                    labelId = R.string.category_order_l1_starter,
                    children = listOf(
                        FeedCategoryTree (
                            type = CCAType.WORKPLACE,
                            labelId = R.string.category_workplace_cook,
                            noCheck = true,
                        )
                    )
                ),
                FeedCategoryTree (
                    type = CCAType.SUB_MENU,
                    labelId = R.string.category_order_l1_main,
                    children = listOf(
                        FeedCategoryTree (
                            type = CCAType.WORKPLACE,
                            labelId = R.string.category_workplace_cook,
                            noCheck = true,
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_pasta,
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "burger farmer",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1000,
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "cornichon",
                                            children = listOf(
                                                FeedCategoryTree (
                                                    type = CCAType.PRICE,
                                                    price = 30,
                                                ),
                                            ),
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "oignon",
                                            children = listOf(
                                                FeedCategoryTree (
                                                    type = CCAType.PRICE,
                                                    price = 25,
                                                ),
                                            ),
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.SUB_MENU,
                                            children = listOf(
                                                FeedCategoryTree (
                                                    type = CCAType.OPTION_NO,
                                                    label = "mayonnaise",
                                                ),
                                                FeedCategoryTree (
                                                    type = CCAType.OPTION_NO,
                                                    label = "ketchup",
                                                ),
                                            ),
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "burger cheese",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1200,
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.SUB_MENU,
                                            children = listOf(
                                                FeedCategoryTree (
                                                    type = CCAType.OPTION_YES,
                                                    label = "fromage",
                                                ),
                                                FeedCategoryTree (
                                                    type = CCAType.OPTION_YES,
                                                    label = "viande",
                                                ),
                                            ),
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_NO,
                                            label = "mayonnaise",
                                            children = listOf(
                                                FeedCategoryTree (
                                                    type = CCAType.PRICE,
                                                    price = -40,
                                                ),
                                            ),
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_NO,
                                            label = "ketchup",
                                            children = listOf(
                                                FeedCategoryTree (
                                                    type = CCAType.PRICE,
                                                    price = -15,
                                                ),
                                            ),
                                        ),
                                    ),
                                ),
                            ),
                            labelId = R.string.category_order_l2_burger,
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_kebab,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.PRICE,
                                    price = 800
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "izmir kebab",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_NO,
                                            label = "piment",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_NO,
                                            label = "oignon",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_NO,
                                            label = "chou",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_NO,
                                            label = "sauce blanche",
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "konia kebab",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "poivron",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "civette",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "tomate",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_pizza,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "pizza generic",
                                    hidden = true,
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 100,
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "piment",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "jambon",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "lard",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "merguez",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "moules",
                                        ),
                                        FeedCategoryTree (
                                            type = CCAType.OPTION_YES,
                                            label = "crevettes",
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "roma",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1000,
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "margarita",
                                    link = "pizza generic",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1400,
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "babaloued",
                                    link = "pizza generic",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1600,
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "marine",
                                    link = "pizza generic",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1800,
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "vegan",
                                    link = "pizza generic",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 1000,
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
                FeedCategoryTree (
                    type = CCAType.SUB_MENU,
                    labelId = R.string.category_order_l1_dessert,
                    children = listOf(
                        FeedCategoryTree (
                            type = CCAType.PRICE,
                            price = 300,
                        ),
                        FeedCategoryTree (
                            type = CCAType.WORKPLACE,
                            labelId = R.string.category_workplace_pastry,
                            noCheck = true,
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "lactée",
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "glace",
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "fruit",
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "fleur",
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "légume",
                        ),
                        FeedCategoryTree (
                            type = CCAType.BELONGS,
                            label = "graine",
                        ),
                    ),
                ),
                FeedCategoryTree (
                    type = CCAType.SUB_MENU,
                    labelId = R.string.category_order_l1_drink,
                    children = listOf(
                        FeedCategoryTree (
                            type = CCAType.WORKPLACE,
                            labelId = R.string.category_workplace_bar,
                            noCheck = true,
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_alcohol,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.PRICE,
                                    price = 1100,
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "whisky",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "vodka",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "rhum",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "gin",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "pastis",
                                ),
                            ),
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_beer,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.PRICE,
                                    price = 350,
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Biere d'Alsace",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Biere d'Allemagne",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Biere Belge",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Biere d'Irlande",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Biere d'Espagne",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Biere d'Italie",
                                ),
                            ),
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_wine,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.PRICE,
                                    price = 500,
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Vin du Bordelais",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Vin de Bourgogne",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Vinaigre d'Alsace",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Rosé de Provence",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Vin de paille du Jura",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 2500,
                                        ),
                                    ),
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Champagne",
                                    children = listOf(
                                        FeedCategoryTree (
                                            type = CCAType.PRICE,
                                            price = 2500,
                                        ),
                                    ),
                                ),
                            ),
                        ),
                        FeedCategoryTree (
                            type = CCAType.SUB_MENU,
                            labelId = R.string.category_order_l2_water,
                            children = listOf(
                                FeedCategoryTree (
                                    type = CCAType.PRICE,
                                    price = 200,
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Grande eau sans bulle",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Petite eau sans bulle",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Grande eau 1/2 bulle",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Petite eau 1/2 bulle",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Grande eau avec bulles",
                                ),
                                FeedCategoryTree (
                                    type = CCAType.BELONGS,
                                    label = "Petite eau avec bulles",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )
*/
    @Suppress("unused")
    private fun existCategory (dao : CategoryDao, labelId: Int?, label: String?) : Long? {
        if (labelId != null) return dao.existCategoryByResourceId(labelId)
//        if (label != null) return dao.existCategoryByName(label)
        return null
    }

    private fun getStringIdByName (name : String) : Int {
        return context.resources.getIdentifier(name, "string", context.packageName)
    }

    private suspend fun createCategoryFromTree (dao : CategoryDao, parentId : Long, category: FeedCategoryTree) : Long {
        val labelId = if (category.labelIdName != null) getStringIdByName(category.labelIdName) else category.labelId
        var id = if (category.noCheck) null else existCategory(dao, labelId, category.label)
        if (id == null) {
            id = dao.create(Category(0, ManagementState.VALID, category.hidden, FlexibleText(labelId, category.label), category.price))
            dao.createAssociation(CategoryCategoryAssociation(parentId, id, category.type))
            category.children.forEach { createCategoryFromTree (dao, id, it ) }
            if (category.link != null) {
                val linkId = existCategory(dao, null, category.link)
                if (linkId != null) {
                    val related = dao.getSynchronousChildCategories(linkId)
                    if (related != null) {
                        dao.createAssociations(related.related.map { CategoryCategoryAssociation(id, it.association.rid, it.association.type) } )
                    }
                }
            }
        }
        return id
    }

    private suspend fun createCategoryFromFile (dao : CategoryDao, filename : String) : Long {
        var id = 0L
        try {
            val inputStream = context.assets.open(filename)
            val reader = JsonReader(InputStreamReader(inputStream))
            val provider = CategoryTreeReader(reader)
            val tree = provider.provideCategoryTree()
            if (tree != null) {
                id = createCategoryFromTree(dao, 0, tree)
            }
            reader.close()
            inputStream.close()
        } catch (_ : IOException) {
        }
        return id
    }

    suspend fun populateCategories(mode : Int) {
        val dao = db.getCategoryDao()
        if (mode == 1)
            createCategoryFromTree(dao, 0, shortCategoriesToFeed)
        if (mode == 2)
            createCategoryFromFile(dao, "full.json")
    }

    suspend fun populateTablesOnly() : List<Long> {
        val result = mutableListOf<Long>()
        val dao = db.getTableDao()
        for (index in 1..12)
            result.add(dao.create(Table(tid=0, management = ManagementState.VALID, tableName = index.toString(), seatCount=4)))
        for (index in 101..106)
            result.add(dao.create(Table(tid=0, management = ManagementState.VALID, tableName = index.toString(), seatCount=2)))
        for (index in 101..103)
            result.add(dao.create(Table(tid=0, management = ManagementState.VALID, tableName = index.toString(), seatCount=6)))
        for (index in 201..201)
            result.add(dao.create(Table(tid=0, management = ManagementState.VALID, tableName = index.toString(), seatCount=12)))
        return result
    }

    private fun dayList () : List<Instant> {
        val result = mutableListOf<Instant>()
        val today = Instant.now().truncatedTo(ChronoUnit.DAYS)
        result.add(today)
        result.add(today)
        result.add(today)
        val tomorrow = today.plus(1, ChronoUnit.DAYS)
        result.add(tomorrow)
        result.add(tomorrow)
        val next2days = today.plus(2, ChronoUnit.DAYS)
        result.add(next2days)
        return result
    }

    private fun modeList () : List<ReservationMode> {
        val result = mutableListOf<ReservationMode>()
        result.add(ReservationMode.BY_FORM)
        result.add(ReservationMode.BY_FORM)
        result.add(ReservationMode.BY_MAIL)
        result.add(ReservationMode.BY_PHONE)
        result.add(ReservationMode.BY_PHONE)
        result.add(ReservationMode.BY_TEXT)
        result.add(ReservationMode.INPLACE)
        result.add(ReservationMode.INPLACE)
        return result
    }

    private fun <T> randomIn (list : List<T>) : T {
        return list[Random.nextInt(list.size)]
    }

    private suspend fun populateReservations(tables: List<Long>) {
        val number =  tables.size/2
        val modeList = modeList()
        val dayList = dayList()
        val dao = db.getReservationDao()
        for (index in 0 until  number) {
            dao.create(Reservation(rid=0, tableId = tables[index*2], mode = randomIn(modeList), customerName= "momo_$index", day = randomIn(dayList), seats = 2))
        }
    }

    suspend fun populateTables() {
        val tables = populateTablesOnly()
        populateReservations (tables)
    }

    suspend fun populate(mode : Int) {
        when (mode) {
            1 -> populateSingle()
            2 -> populateMany()
        }
    }

    fun clear() {
        WaiterDatabase.Companion.get().clearAllTables()
    }

}