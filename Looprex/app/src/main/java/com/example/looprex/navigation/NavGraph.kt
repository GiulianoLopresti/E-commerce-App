package com.example.looprex.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.looprex.data.local.database.AppDatabase
import com.example.looprex.data.repository.*
import com.example.looprex.ui.screens.*
import com.example.looprex.ui.screens.auth.LoginScreen
import com.example.looprex.ui.screens.auth.RegisterScreen
import com.example.looprex.ui.screens.buys.CartScreen
import com.example.looprex.ui.screens.buys.CheckoutScreen
import com.example.looprex.ui.screens.buys.DetailScreen
import com.example.looprex.ui.screens.buys.ProductScreen
import com.example.looprex.ui.screens.personal.*
import com.example.looprex.ui.viewmodel.address.AddressViewModel
import com.example.looprex.ui.viewmodel.address.AddressViewModelFactory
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
    authViewModel: AuthViewModel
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

    // ViewModels existentes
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

    // ViewModels de Perfil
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

    NavHost(
        navController = navController,
        startDestination = Routes.Splash.path,
        modifier = Modifier
    ) {
        // Splash
        composable(Routes.Splash.path) {
            Splash(navController = navController)
        }

        // Auth
        composable(Routes.Login.path) {
            LoginScreen(
                vm = authViewModel,
                onLoginSuccess = {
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

        // Home
        composable(Routes.Home.path) {
            HomeScreen(
                navController = navController,
                productViewModel = productViewModel
            )
        }

        // Product Detail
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

        // Cart
        composable(Routes.Cart.path) {
            CartScreen(
                navController = navController,
                cartViewModel = cartViewModel
            )
        }

        // Checkout
        composable(Routes.Checkout.path) {
            CheckoutScreen(
                navController = navController,
                cartViewModel = cartViewModel,
                checkoutViewModel = checkoutViewModel,
                userId = 1L // TODO: Usar el userId real del usuario logueado
            )
        }

        // Order Confirmation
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

        // ========== RUTAS DE PERFIL ==========

        // Profile (Pantalla principal de perfil)
        composable(Routes.Profile.path) {
            ProfileScreen(
                navController = navController,
                viewModel = profileViewModel,
                userId = 1L // TODO: Usar el userId real del usuario logueado
            )
        }

        // Personal Data
        composable(Routes.PersonalData.path) {
            PersonalDataScreen(
                navController = navController,
                viewModel = personalDataViewModel,
                userId = 1L // TODO: Usar el userId real del usuario logueado
            )
        }

        // Address
        composable(Routes.Address.path) {
            AddressScreen(
                navController = navController,
                viewModel = addressViewModel,
                userId = 1L // TODO: Usar el userId real del usuario logueado
            )
        }

        // Security
        composable(Routes.Security.path) {
            SecurityScreen(
                navController = navController,
                viewModel = securityViewModel,
                userId = 1L // TODO: Usar el userId real del usuario logueado
            )
        }

        // My Orders
        composable(Routes.Orders.path) {
            MyOrdersScreen(
                navController = navController,
                viewModel = myOrdersViewModel,
                userId = 1L // TODO: Usar el userId real del usuario logueado
            )
        }
    }
}