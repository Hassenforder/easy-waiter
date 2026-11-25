package fr.uha.hassenforder.easy.waiter.ui.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.Category

@Composable
fun CreateCategoryScreen (
    vm: CategoryViewModel = hiltViewModel(),
    pid : Long, // parentId of the category
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_category)

    LaunchedEffect(Unit) {
        vm.uiTitleBuilder.setScreenNameId(R.string.title_create)
        vm.uiTitleBuilder.setDefaultDocumentName(defaultDocumentName)
        vm.setPrefix("category_order_")
        vm.create(Category(cid=0, management = ManagementState.CREATED), pid)
    }

    StateScreen(uiState) {
        SuccessCategoryScreen(it, { vm.send(it) })
    }

}
