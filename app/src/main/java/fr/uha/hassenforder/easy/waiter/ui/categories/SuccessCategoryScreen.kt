package fr.uha.hassenforder.easy.waiter.ui.categories

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import fr.uha.hassenforder.easy.android.ui.DecoratorProperties
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.field.group.Orientation
import fr.uha.hassenforder.easy.android.ui.field.group.OutlinedBooleanField
import fr.uha.hassenforder.easy.android.ui.field.group.OutlinedEnumRadioGroup
import fr.uha.hassenforder.easy.android.ui.field.group.RadioProperties
import fr.uha.hassenforder.easy.android.ui.field.text.FlexibleTextFieldProperties
import fr.uha.hassenforder.easy.android.ui.field.text.OutlinedFlexibleTextField
import fr.uha.hassenforder.easy.android.ui.field.text.OutlinedIntField
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.CCAType

@Composable
fun SuccessCategoryScreen(
    uiState: CategoryViewModel.UIState,
    send: (CategoryViewModel.UIEvent) -> Unit,
) {
    Scaffold(
        topBar = { AppTopBar(uiState.uiTitle, { send(CategoryViewModel.UIEvent.OnBack) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            OutlinedEnumRadioGroup(
                value = uiState.category.association.type,
                onValueChange = { send(CategoryViewModel.UIEvent.RelationChanged(CCAType.valueOf(it))) },
                properties = RadioProperties(
                    orientation = Orientation.HorizontalGrid(3),
                    itemValues = CCAType.allowed,
                    itemLabels = stringArrayResource(id = R.array.category_types),
                ),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.relation,
                    errorId = uiState.validation.relation,
                    hintId = R.string.category_hint_relation,
                ),
            )
            if (uiState.category.association.type == CCAType.PRICE) {
                OutlinedIntField(
                    value = uiState.category.category.price,
                    onValueChange = { send(CategoryViewModel.UIEvent.PriceChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    decorator = DecoratorProperties(
                        labelId = R.string.price,
                        errorId = uiState.validation.price,
                        hintId = R.string.category_hint_price,
                    ),
                )
            } else {
                OutlinedFlexibleTextField(
                    value = uiState.category.category.label,
                    onTextChange = { send(CategoryViewModel.UIEvent.LabelChanged(it)) },
                    onResourceChange = { send(CategoryViewModel.UIEvent.TranslatableSelected(it)) },
                    properties = FlexibleTextFieldProperties(
                        textIdCollection = uiState.translatableLabelIds,
                        idIndicator = Icons.Outlined.Translate
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    decorator = DecoratorProperties(
                        labelId = R.string.category_hint_label,
                        errorId = uiState.validation.label,
                        hintId = R.string.category_hint_translatableIds,
                    ),
                )
            }
            OutlinedBooleanField(
                value = uiState.category.category.hidden,
                onValueChange = { send(CategoryViewModel.UIEvent.HiddenChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.hidden,
                    errorId = uiState.validation.hidden,
                    hintId = R.string.category_hint_hidden,
                ),
            )
        }
    }
}
