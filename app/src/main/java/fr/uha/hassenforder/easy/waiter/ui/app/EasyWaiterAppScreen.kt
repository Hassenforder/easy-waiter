package fr.uha.hassenforder.easy.waiter.ui.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Dining
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Dining
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import fr.uha.hassenforder.easy.android.model.FlexibleIcon
import fr.uha.hassenforder.easy.android.model.IconRender
import fr.uha.hassenforder.easy.android.ui.app.AppNavigatorScreen
import fr.uha.hassenforder.easy.android.ui.app.PrimaryNavigation
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.navigation.CashierDestination
import fr.uha.hassenforder.easy.waiter.navigation.GreetingDestination
import fr.uha.hassenforder.easy.waiter.navigation.OrdersDestination
import fr.uha.hassenforder.easy.waiter.navigation.ReservationsDestination
import fr.uha.hassenforder.easy.waiter.navigation.SettingsDestination
import fr.uha.hassenforder.easy.waiter.navigation.WorkplacesDestination

@Composable
fun EasyWaiterAppScreen(
    vm: AppViewModel = hiltViewModel(),
) {
    AppNavigatorScreen(vm.navigator, primaryNavigations)
}

private val primaryNavigations = listOf(
    PrimaryNavigation(
        destination = GreetingDestination.GreetingScreen,
        icon = IconRender(focused = FlexibleIcon(vector= Icons.Filled.Home), unfocused = FlexibleIcon(vector= Icons.Outlined.Home)),
        labelId = R.string.action_home
    ),
    PrimaryNavigation(
        destination = ReservationsDestination.ListReservationsScreen,
        icon = IconRender(unfocused = FlexibleIcon(vector= Icons.Outlined.TableRestaurant), focused = FlexibleIcon(vector= Icons.Filled.TableRestaurant)),
        labelId = R.string.action_reservations
    ),
    PrimaryNavigation(
        destination = OrdersDestination.ListOrdersScreen,
        icon = IconRender(
            unfocused = FlexibleIcon(vector = Icons.Outlined.Dining),
            focused = FlexibleIcon(vector = Icons.Filled.Dining)
        ),
        labelId = R.string.action_orders
    ),
    PrimaryNavigation(
        destination = WorkplacesDestination.ListWorkplacesScreen,
        icon = IconRender(unfocused = FlexibleIcon(vector= Icons.Outlined.MeetingRoom), focused = FlexibleIcon(vector= Icons.Filled.MeetingRoom)),
        labelId = R.string.action_workplaces
    ),
    PrimaryNavigation(
        destination = CashierDestination.ListBillsScreen,
        icon = IconRender(unfocused = FlexibleIcon(vector= Icons.Outlined.AttachMoney), focused = FlexibleIcon(vector= Icons.Filled.AttachMoney)),
        labelId = R.string.action_bills
    ),
    PrimaryNavigation(
        destination = SettingsDestination.SettingsScreen,
        IconRender(unfocused = FlexibleIcon(vector= Icons.Outlined.Settings), focused = FlexibleIcon(vector= Icons.Filled.Settings)),
        R.string.action_settings
    ),
)
