package com.example.looprex.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.looprex.data.local.database.AppDatabase
import com.example.looprex.storage.SessionManager
import com.example.looprex.data.repository.*
import com.example.looprex.ui.screens.*
import com.example.looprex.ui.screens.admin.*
import com.example.looprex.ui.screens.auth.LoginScreen
import com.example.looprex.ui.screens.auth.RegisterScreen
import com.example.looprex.ui.screens.buys.CartScreen
import com.example.looprex.ui.screens.buys.CheckoutScreen
import com.example.looprex.ui.screens.buys.DetailScreen
import com.example.looprex.ui.screens.buys.ProductScreen
import com.example.looprex.ui.screens.personal.*
import com.example.looprex.ui.viewmodel.address.AddressViewModel
import com.example.looprex.ui.viewmodel.address.AddressViewModelFactory
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import com.example.looprex.ui.viewmodel.admin.AdminViewModelFactory
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import com.example.looprex.ui.viewmodel.cart.CartViewModel
import com.example.looprex.ui.viewmodel.cart.CartViewModelFactory
import com.example.looprex.ui.viewmodel.checkout.CheckoutViewModel
import com.example.looprex.ui.viewmodel.checkout.CheckoutViewModelFactory
import com.example.looprex.ui.viewmodel.myOrders.MyOrdersViewModel
import com.example.looprex.ui.viewmodel.myOrders.MyOrdersViewModelfactory
import com.example.looprex.ui.viewmodel.personalData.PersonalDataViewModel
import com.example.looprex.ui.viewmodel.personalData.PersonalDataViewModelFactory
import com.example.looprex.ui.viewmodel.product.ProductViewModel
import com.example.looprex.ui.viewmodel.product.ProductViewModelFactory
import com.example.looprex.ui.viewmodel.profile.*
import com.example.looprex.ui.viewmodel.security.SecurityViewModel
import com.example.looprex.ui.viewmodel.security.SecurityViewModelFactory

@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    sessionManager: SessionManager,
    isLoggedIn: Boolean,
    loggedUserId: Long?
) {
    val context = LocalContext.current.applicationContext
    val db = AppDatabase.getInstance(context)

    // Repositorios
    val productRepository = ProductRepository(db.productDao())
    val categoryRepository = CategoryRepository(db.categoryDao())
    val userRepository = UserRepository(db.userDao())
    val addressRepository = AddressRepository(db.addressDao())
    val comunaRepository = ComunaRepository(db.comunaDao())
    val regionRepository = RegionRepository(db.regionDao())
    val buyRepository = BuyRepository(db.buyDao())
    val detailRepository = DetailRepository(db.detailDao())
    val statusRepository = StatusRepository(db.statusDao())
    val roleRepository = RoleRepository(db.roleDao())

    // ViewModels
    val productViewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(productRepository, categoryRepository)
    )

    val cartViewModel: CartViewModel = viewModel(
        factory = CartViewModelFactory()
    )

    val checkoutViewModel: CheckoutViewModel = viewModel(
        factory = CheckoutViewModelFactory(
            userRepository,
            addressRepository,
            comunaRepository,
            regionRepository,
            buyRepository,
            detailRepository,
            productRepository
        )
    )

    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(userRepository)
    )

    val personalDataViewModel: PersonalDataViewModel = viewModel(
        factory = PersonalDataViewModelFactory(userRepository)
    )

    val addressViewModel: AddressViewModel = viewModel(
        factory = AddressViewModelFactory(
            addressRepository,
            regionRepository,
            comunaRepository
        )
    )

    val securityViewModel: SecurityViewModel = viewModel(
        factory = SecurityViewModelFactory(userRepository)
    )

    val myOrdersViewModel: MyOrdersViewModel = viewModel(
        factory = MyOrdersViewModelfactory(
            buyRepository,
            detailRepository,
            statusRepository,
            productRepository
        )
    )

    val adminViewModel: AdminViewModel = viewModel(
        factory = AdminViewModelFactory(
            productRepository,
            categoryRepository,
            userRepository,
            buyRepository,
            statusRepository,
            regionRepository,
            comunaRepository,
            addressRepository,
            detailRepository
        )
    )

    // Determinar ruta inicial
    val startDestination = if (isLoggedIn) {
        Routes.Home.path
    } else {
        Routes.Splash.path
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier
    ) {
        composable(Routes.Splash.path) {
            Splash(navController = navController)
        }

        composable(Routes.Login.path) {
            LoginScreen(
                vm = authViewModel,
                sessionManager = sessionManager,
                onLoginSuccess = { userId ->
                    navController.navigate(Routes.Home.path) {
                        popUpTo(Routes.Login.path) { inclusive = true }
                    }
                },
                onGoRegister = {
                    navController.navigate(Routes.Register.path)
                }
            )
        }

        composable(Routes.Register.path) {
            RegisterScreen(
                vm = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.Login.path) {
                        popUpTo(Routes.Register.path) { inclusive = true }
                    }
                },
                onGoLogin = {
                    navController.navigate(Routes.Login.path)
                }
            )
        }

        composable(Routes.Home.path) {
            LaunchedEffect(Unit) {
            }
            HomeScreen(
                navController = navController,
                productViewModel = productViewModel,
                cartViewModel = cartViewModel
            )
        }

        composable(
            route = "${Routes.ProductDetail.path}/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductScreen(
                productId = productId,
                navController = navController,
                cartViewModel = cartViewModel,
                onGetProduct = { id ->
                    productViewModel.uiState.value.products.find { it.productId == id }
                }
            )
        }

        composable(Routes.Cart.path) {
            LaunchedEffect(Unit) {
            }
            CartScreen(
                navController = navController,
                cartViewModel = cartViewModel
            )
        }

        composable(Routes.Checkout.path) {
            CheckoutScreen(
                navController = navController,
                cartViewModel = cartViewModel,
                checkoutViewModel = checkoutViewModel,
                userId = loggedUserId ?: 1L
            )
        }

        composable(
            route = "${Routes.Detail.path}/{orderNumber}",
            arguments = listOf(navArgument("orderNumber") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderNumber = backStackEntry.arguments?.getString("orderNumber")
            DetailScreen(
                navController = navController,
                cartViewModel = cartViewModel,
                checkoutViewModel = checkoutViewModel,
                orderNumber = orderNumber
            )
        }

        composable(Routes.Profile.path) {
            ProfileScreen(
                navController = navController,
                viewModel = profileViewModel,
                sessionManager = sessionManager,
                userId = loggedUserId ?: 1L,
                onNavigateToAdmin = {
                    navController.navigate(Routes.Admin.path)
                }
            )
        }

        composable(Routes.PersonalData.path) {
            PersonalDataScreen(
                navController = navController,
                viewModel = personalDataViewModel,
                userId = loggedUserId ?: 1L
            )
        }

        composable(Routes.Address.path) {
            AddressScreen(
                navController = navController,
                viewModel = addressViewModel,
                userId = loggedUserId ?: 1L
            )
        }

        composable(Routes.Security.path) {
            SecurityScreen(
                navController = navController,
                viewModel = securityViewModel,
                userId = loggedUserId ?: 1L
            )
        }

        composable(Routes.Orders.path) {
            MyOrdersScreen(
                navController = navController,
                viewModel = myOrdersViewModel,
                userId = loggedUserId ?: 1L
            )
        }

        composable(Routes.Admin.path) {
            AdminScreen(
                navController = navController,
                viewModel = adminViewModel
            )
        }

        composable(
            route = "admin/user/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.LongType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getLong("userId") ?: 0L
            UserDetailScreen(
                navController = navController,
                viewModel = adminViewModel,
                userId = userId
            )
        }

        composable(
            route = "admin/product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: "new"
            ProductEditScreen(
                navController = navController,
                viewModel = adminViewModel,
                productId = productId
            )
        }

        composable(
            route = "admin/category/{categoryId}",
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: "new"
            CategoryEditScreen(
                navController = navController,
                viewModel = adminViewModel,
                categoryId = categoryId
            )
        }

        composable(
            route = "admin/region/{regionId}",
            arguments = listOf(navArgument("regionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val regionId = backStackEntry.arguments?.getString("regionId") ?: "new"
            RegionEditScreen(
                navController = navController,
                viewModel = adminViewModel,
                regionId = regionId
            )
        }

        composable(
            route = "admin/comuna/{comunaId}",
            arguments = listOf(navArgument("comunaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val comunaId = backStackEntry.arguments?.getString("comunaId") ?: "new"
            ComunaEditScreen(
                navController = navController,
                viewModel = adminViewModel,
                comunaId = comunaId
            )
        }
    }
}