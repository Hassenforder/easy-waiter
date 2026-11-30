package fr.uha.hassenforder.easy.waiter.di

import android.content.Context
import androidx.work.WorkManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.navigation.NavigatorType
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao
import fr.uha.hassenforder.easy.waiter.database.dao.ReservationDao
import fr.uha.hassenforder.easy.waiter.database.dao.TableDao
import fr.uha.hassenforder.easy.waiter.database.WaiterDatabase
import fr.uha.hassenforder.easy.waiter.navigation.GreetingDestination
import fr.uha.hassenforder.easy.waiter.navigation.rootNavGraph
import fr.uha.hassenforder.easy.waiter.notification.WaiterNotifier
import fr.uha.hassenforder.easy.waiter.provider.WorkerProvider
import fr.uha.hassenforder.easy.waiter.repository.CategoryRepository
import fr.uha.hassenforder.easy.waiter.repository.OrderRepository
import fr.uha.hassenforder.easy.waiter.repository.ReservationRepository
import fr.uha.hassenforder.easy.waiter.repository.SettingsRepository
import fr.uha.hassenforder.easy.waiter.repository.TableRepository
import fr.uha.hassenforder.easy.waiter.repository.WorkerRepository
import fr.uha.hassenforder.easy.waiter.repository.WorkplaceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob())

    @Singleton
    @Provides
    fun provideIODispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Singleton
    @Provides
    fun provideWaiterNotifier(@ApplicationContext context: Context): WaiterNotifier =
        WaiterNotifier(context)

    @Singleton
    @Provides
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    @Singleton
    @Provides
    fun provideWorkerProvider(
        ioDispatcher: CoroutineDispatcher,
        workManager : WorkManager
    ) = WorkerProvider(ioDispatcher, workManager)

    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext appContext: Context) = WaiterDatabase.create(appContext)

    @Singleton
    @Provides
    fun provideCategoryDao(db: WaiterDatabase) = db.getCategoryDao()

    @Singleton
    @Provides
    fun provideTableDao(db: WaiterDatabase) = db.getTableDao()

    @Singleton
    @Provides
    fun provideReservationDao(db: WaiterDatabase) = db.getReservationDao()

    @Singleton
    @Provides
    fun provideOrderDao(db: WaiterDatabase) = db.getOrderDao()

    @Singleton
    @Provides
    fun provideLineDao(db: WaiterDatabase) = db.getLineDao()

    @Singleton
    @Provides
    fun provideNavigator() : Navigator = Navigator(
        startDestination = GreetingDestination.GreetingScreen,
        type = NavigatorType.SINGLETOP,
        navigationGraph = { rootNavGraph() }
    )

    @Singleton
    @Provides
    fun provideSettingsRepository(
        dispatcher: CoroutineDispatcher,
        @ApplicationContext context: Context,
        db : WaiterDatabase,
        workerProvider: WorkerProvider,
    ) = SettingsRepository(dispatcher, context, db, workerProvider)

    @Singleton
    @Provides
    fun provideCategoryRepository(
        dispatcher: CoroutineDispatcher,
        categoryDao: CategoryDao,
    ) = CategoryRepository(dispatcher, categoryDao)

    @Singleton
    @Provides
    fun provideTableRepository(
        dispatcher: CoroutineDispatcher,
        tableDao: TableDao,
    ) = TableRepository(dispatcher, tableDao)

    @Singleton
    @Provides
    fun provideReservationRepository(
        dispatcher: CoroutineDispatcher,
        reservationDao: ReservationDao,
    ) = ReservationRepository(dispatcher, reservationDao)

    @Singleton
    @Provides
    fun provideOrderRepository(
        dispatcher: CoroutineDispatcher,
        db: WaiterDatabase,
        orderDao: OrderDao,
        lineDao: LineDao,
        categoryDao: CategoryDao,
        workerProvider: WorkerProvider,
    ) = OrderRepository(dispatcher, db, orderDao, lineDao, categoryDao, workerProvider)

    @Singleton
    @Provides
    fun provideWorkerRepository(
        orderDao: OrderDao,
        lineDao: LineDao,
        categoryDao: CategoryDao,
        workerProvider: WorkerProvider,
        notifier: WaiterNotifier,
    ) = WorkerRepository(orderDao, lineDao, categoryDao, workerProvider, notifier)

    @Singleton
    @Provides
    fun provideWorkplaceRepository(
        dispatcher: CoroutineDispatcher,
        lineDao: LineDao,
        categoryDao: CategoryDao,
        workerProvider: WorkerProvider,
    ) = WorkplaceRepository(dispatcher, lineDao, categoryDao, workerProvider)

}