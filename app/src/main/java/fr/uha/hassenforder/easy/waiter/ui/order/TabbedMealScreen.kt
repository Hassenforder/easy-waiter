package fr.uha.hassenforder.easy.waiter.ui.order

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.uha.hassenforder.easy.android.ui.field.text.Text
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.ui.CategoryTree
import fr.uha.hassenforder.easy.waiter.ui.line.ListLinesProperties
import fr.uha.hassenforder.easy.waiter.ui.line.ListLinesScreen
import kotlinx.coroutines.launch
import java.time.Instant

@Composable
fun NotFoundMealScreen(
    category: Category,
    send: (TakeOrderViewModel.UIEvent) -> Unit,
) {
    Text(category.label)
}

private fun buildMenuList (category: CategoryTree) : List<CategoryTree> {
    val result = mutableListOf<CategoryTree>()
    if (category.element.category.hidden) return result
    when (category.element.association.type) {
        CCAType.ROOT -> {
            result.add(category)
            category.children.forEach { result.addAll(buildMenuList(it)) }
        }
        CCAType.SUB_MENU -> {
            result.add(category)
            category.children.forEach { result.addAll(buildMenuList(it)) }
        }
        else -> { }
    }
    return result
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabbedMealScreen(
    uiState : TakeOrderViewModel.UIState,
    send: (TakeOrderViewModel.UIEvent) -> Unit,
) {
    val order = uiState.categories ?: return
    val menuList by remember { mutableStateOf(buildMenuList(order)) }
    val globalPagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f,
        pageCount = { menuList.size }
    )
    val mainSelections =  order.children
    val mainPagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f,
        pageCount = { menuList.size }
    )

    val auxiliarySelections = remember { mutableStateListOf<CategoryTree>() }
    val auxiliaryPagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f,
        pageCount = { menuList.size }
    )

    val coroutineScope = rememberCoroutineScope()

    SecondaryTabRow(
        selectedTabIndex = mainPagerState.currentPage,
    ) {
        Tab(
            selected = 0 == mainPagerState.currentPage,
            onClick = {
                coroutineScope.launch {
                    mainPagerState.animateScrollToPage(0)
                    auxiliarySelections.clear()
                    globalPagerState.animateScrollToPage(0)
                }
            },
            text = { Text(value = order.element.category.label) },
        )
        mainSelections.forEachIndexed { index, item ->
            Tab(
                selected = index+1 == mainPagerState.currentPage,
                onClick = {
                    coroutineScope.launch {
                        mainPagerState.animateScrollToPage(index+1)
                        auxiliarySelections.clear()
                        val usableChildren = item.children.filter { it.element.association.type == CCAType.SUB_MENU }
                        if (usableChildren.isNotEmpty()) {
                            auxiliarySelections.add(item)
                            auxiliarySelections.addAll(usableChildren)
                            auxiliaryPagerState.animateScrollToPage(0)
                        }
                        globalPagerState.animateScrollToPage(menuList.indexOf(item))
                    }
                },
                text = { Text(value = item.element.category.label) },
            )
        }
    }
    if (auxiliarySelections.isNotEmpty()) {
        SecondaryTabRow(
            selectedTabIndex = auxiliaryPagerState.currentPage,
        ) {
            auxiliarySelections.forEachIndexed { index, item ->
                Tab(
                    selected = index == auxiliaryPagerState.currentPage,
                    onClick = {
                        coroutineScope.launch {
                            auxiliaryPagerState.animateScrollToPage(index)
                            globalPagerState.animateScrollToPage(menuList.indexOf(item))
                        }
                    },
                    text = { Text(value = item.element.category.label) },
                )
            }
        }
    }
// hack to allow animateScrollToPage or scrollToPage to work for the indicators
// lack of Pager lock the PagerState indefinitely until a global position event from a pager
    Row (modifier = Modifier.height(1.dp)) {
        HorizontalPager(state = mainPagerState, modifier = Modifier.width(1.dp), pageSpacing = 1.dp) {}
        HorizontalPager(state = auxiliaryPagerState, modifier = Modifier.width(1.dp), pageSpacing = 1.dp) {}
    }
    HorizontalPager(
        state = globalPagerState,
        pageSpacing = 1.dp
    ) {
        if (it == 0) {
            ListLinesScreen(
                uiState.lines,
                Instant.now(),
//                ListLinesProperties(ListLinesProperties.Initial.STAY_OPENED),
                ListLinesProperties(ListLinesProperties.Initial.INITIAL_OPENED),
                onCancelLine = { send(TakeOrderViewModel.UIEvent.OnCancelMealLine(it)) },
                onProcessOrder = { oid, _ -> send(TakeOrderViewModel.UIEvent.OnValidateOrder(oid)) }
            )
        } else {
            MealScreen(
                mealList = menuList[it],
                listOfOrders = uiState.lines,
                onOrder = { mealId, options -> send(TakeOrderViewModel.UIEvent.OnAddMealLine(uiState.orderId, mealId, options)) }
            )
        }
    }
}
