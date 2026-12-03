package fr.uha.hassenforder.easy.waiter.ui.order

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.uha.hassenforder.easy.android.ui.field.text.Text
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.ui.CategoryTree

@Composable
fun MealScreen(
    mealList: CategoryTree,
    listOfOrders : List<IFullLine>,
    onOrder: (mealId : Long, options : List<Long>) -> Unit,
) {
    LazyColumn {
        items(
            mealList.children.filter {
                it.element.association.type == CCAType.BELONGS && ! it.element.category.hidden
            },
            key = { it.element.category.cid }
        ) {
            MealItem(it, listOfOrders, onOrder)
            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
fun MealItem(
    meal: CategoryTree,
    listOfOrders : List<IFullLine>,
    onOrder: (mealId : Long, options : List<Long>) -> Unit
) {
    val checked = remember { mutableStateListOf<Long> () }
    Column {
        Row (
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(value = meal.element.category.label, fontSize = 28.sp)
            val orderedCount = listOfOrders.count { it.getMinimalLine().mealId ==  meal.element.category.cid }
            if (orderedCount != 0) {
                Text(stringResource(id = R.string.count, orderedCount))
            }
            Spacer(modifier = Modifier.weight(1.0F))
            Button(onClick = {
                onOrder(meal.element.category.cid, checked)
            }) {
                Text(stringResource(id = R.string.order))
            }
        }

        val subMenus = meal.children.filter {
            it.element.association.type == CCAType.SUB_MENU && ! it.element.category.hidden
        }.flatMap { it.children }
        val allTogether = meal.children + subMenus
        val optionYes = allTogether.filter {
            it.element.association.type == CCAType.OPTION_YES && ! it.element.category.hidden
        }
        MealOptions(optionYes, R.string.option_yes, checked) { id ->
            if (checked.contains(id)) checked.remove(id) else checked.add(id)
        }
        val optionNo = allTogether.filter {
            it.element.association.type == CCAType.OPTION_NO && ! it.element.category.hidden
        }
        MealOptions(optionNo, R.string.option_no, checked) { id ->
            if (checked.contains(id)) checked.remove(id) else checked.add(id)
        }
    }
}

@Composable
fun MealOptions(
    options: List<CategoryTree>,
    @StringRes header : Int,
    checked: List<Long>,
    toggle: (Long) -> Unit
) {
    val revealed = remember { mutableStateOf(false) }
    if (options.isNotEmpty()) {
        Text(stringResource(id = header), modifier = Modifier.clickable { revealed.value = !revealed.value }
        )
        AnimatedVisibility (revealed.value) {
            LazyRow (verticalAlignment = Alignment.CenterVertically) {
                items(
                    options,
                    key = { it.element.category.cid }
                ) {
                    OptionItem(it, checked.contains(it.element.category.cid), toggle)
                }
            }
        }
    }
}

@Composable
fun OptionItem(option: CategoryTree, checked : Boolean, toggle: (Long) -> Unit) {
    Checkbox(checked = checked, onCheckedChange = { toggle(option.element.category.cid) })
    Text(option.element.category.label, modifier = Modifier.clickable { toggle(option.element.category.cid) } )
}
