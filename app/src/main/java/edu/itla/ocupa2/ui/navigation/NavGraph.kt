package edu.itla.ocupa2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import edu.itla.ocupa2.data.local.SessionManager
import edu.itla.ocupa2.data.remote.ApplicationService
import edu.itla.ocupa2.data.remote.AuthService
import edu.itla.ocupa2.data.remote.CatalogService
import edu.itla.ocupa2.data.remote.ExperienceService
import edu.itla.ocupa2.data.remote.NewsService
import edu.itla.ocupa2.data.remote.OfferService
import edu.itla.ocupa2.data.remote.PaymentService
import edu.itla.ocupa2.data.remote.ProfileService
import edu.itla.ocupa2.data.remote.RetrofitClient
import edu.itla.ocupa2.data.remote.UploadService
import edu.itla.ocupa2.data.remote.VideoService
import edu.itla.ocupa2.data.remote.dto.User
import edu.itla.ocupa2.data.repository.ApplicationRepository
import edu.itla.ocupa2.data.repository.AuthRepository
import edu.itla.ocupa2.data.repository.CatalogRepository
import edu.itla.ocupa2.data.repository.ExperienceRepository
import edu.itla.ocupa2.data.repository.NewsRepository
import edu.itla.ocupa2.data.repository.OfferRepository
import edu.itla.ocupa2.data.repository.PaymentRepository
import edu.itla.ocupa2.data.repository.ProfileRepository
import edu.itla.ocupa2.data.repository.UploadRepository
import edu.itla.ocupa2.data.repository.VideoRepository
import edu.itla.ocupa2.ui.about.AboutScreen
import edu.itla.ocupa2.ui.auth.AuthViewModel
import edu.itla.ocupa2.ui.auth.AuthViewModelFactory
import edu.itla.ocupa2.ui.auth.ForgotPasswordScreen
import edu.itla.ocupa2.ui.auth.LoginScreen
import edu.itla.ocupa2.ui.auth.RegisterScreen
import edu.itla.ocupa2.ui.home.HomeScreen
import edu.itla.ocupa2.ui.jobs.ExploreOffersScreen
import edu.itla.ocupa2.ui.jobs.ExploreOffersViewModel
import edu.itla.ocupa2.ui.jobs.ExploreOffersViewModelFactory
import edu.itla.ocupa2.ui.jobs.ManageApplicantsScreen
import edu.itla.ocupa2.ui.jobs.ManageApplicantsViewModel
import edu.itla.ocupa2.ui.jobs.ManageApplicantsViewModelFactory
import edu.itla.ocupa2.ui.jobs.MyApplicationsScreen
import edu.itla.ocupa2.ui.jobs.MyApplicationsViewModel
import edu.itla.ocupa2.ui.jobs.MyApplicationsViewModelFactory
import edu.itla.ocupa2.ui.jobs.MyOffersScreen
import edu.itla.ocupa2.ui.jobs.MyOffersViewModel
import edu.itla.ocupa2.ui.jobs.MyOffersViewModelFactory
import edu.itla.ocupa2.ui.jobs.OfferDetailScreen
import edu.itla.ocupa2.ui.jobs.OfferDetailViewModel
import edu.itla.ocupa2.ui.jobs.OfferDetailViewModelFactory
import edu.itla.ocupa2.ui.jobs.OffersMapScreen
import edu.itla.ocupa2.ui.jobs.PublishOfferScreen
import edu.itla.ocupa2.ui.jobs.PublishOfferViewModel
import edu.itla.ocupa2.ui.jobs.PublishOfferViewModelFactory
import edu.itla.ocupa2.ui.news.NewsScreen
import edu.itla.ocupa2.ui.news.NewsViewModel
import edu.itla.ocupa2.ui.news.NewsViewModelFactory
import edu.itla.ocupa2.ui.payments.MyPaymentsScreen
import edu.itla.ocupa2.ui.payments.MyPaymentsViewModel
import edu.itla.ocupa2.ui.payments.MyPaymentsViewModelFactory
import edu.itla.ocupa2.ui.profile.ChangePasswordScreen
import edu.itla.ocupa2.ui.profile.ChangePasswordViewModel
import edu.itla.ocupa2.ui.profile.ChangePasswordViewModelFactory
import edu.itla.ocupa2.ui.profile.CompleteProfileScreen
import edu.itla.ocupa2.ui.profile.MyProfileScreen
import edu.itla.ocupa2.ui.profile.MyProfileViewModel
import edu.itla.ocupa2.ui.profile.MyProfileViewModelFactory
import edu.itla.ocupa2.ui.profile.ProfileViewModel
import edu.itla.ocupa2.ui.profile.ProfileViewModelFactory
import edu.itla.ocupa2.ui.videos.VideoViewModel
import edu.itla.ocupa2.ui.videos.VideoViewModelFactory
import edu.itla.ocupa2.ui.videos.VideosScreen
import kotlinx.coroutines.launch

@Composable
fun NavGraph(sessionManager: SessionManager) {
    val navController: NavHostController = rememberNavController()
    val scope = rememberCoroutineScope()

    val authService = RetrofitClient.instance.create(AuthService::class.java)
    val authRepository = AuthRepository(authService, sessionManager)
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository))

    val profileService = RetrofitClient.instance.create(ProfileService::class.java)
    val profileRepository = ProfileRepository(profileService)
    val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(profileRepository))

    val newsService = RetrofitClient.instance.create(NewsService::class.java)
    val newsRepository = NewsRepository(newsService)
    val newsViewModel: NewsViewModel = viewModel(factory = NewsViewModelFactory(newsRepository))

    val videoService = RetrofitClient.instance.create(VideoService::class.java)
    val videoRepository = VideoRepository(videoService)
    val videoViewModel: VideoViewModel = viewModel(factory = VideoViewModelFactory(videoRepository))

    val catalogService = RetrofitClient.instance.create(CatalogService::class.java)
    val catalogRepository = CatalogRepository(catalogService)

    val offerService = RetrofitClient.instance.create(OfferService::class.java)
    val offerRepository = OfferRepository(offerService)

    val exploreOffersViewModel: ExploreOffersViewModel = viewModel(
        factory = ExploreOffersViewModelFactory(offerRepository, catalogRepository)
    )

    val uploadService = RetrofitClient.instance.create(UploadService::class.java)
    val uploadRepository = UploadRepository(uploadService)

    val paymentService = RetrofitClient.instance.create(PaymentService::class.java)
    val paymentRepository = PaymentRepository(paymentService)

    val publishOfferViewModel: PublishOfferViewModel = viewModel(
        factory = PublishOfferViewModelFactory(
            offerRepository, uploadRepository, paymentRepository, catalogRepository
        )
    )

    val applicationService = RetrofitClient.instance.create(ApplicationService::class.java)
    val applicationRepository = ApplicationRepository(applicationService)

    val myOffersViewModel: MyOffersViewModel = viewModel(
        factory = MyOffersViewModelFactory(offerRepository)
    )

    val myApplicationsViewModel: MyApplicationsViewModel = viewModel(
        factory = MyApplicationsViewModelFactory(applicationRepository)
    )

    val experienceService = RetrofitClient.instance.create(ExperienceService::class.java)
    val experienceRepository = ExperienceRepository(experienceService)

    val myProfileViewModel: MyProfileViewModel = viewModel(
        factory = MyProfileViewModelFactory(profileRepository, experienceRepository, uploadRepository)
    )

    val myPaymentsViewModel: MyPaymentsViewModel = viewModel(
        factory = MyPaymentsViewModelFactory(paymentRepository)
    )

    val changePasswordViewModel: ChangePasswordViewModel = viewModel(
        factory = ChangePasswordViewModelFactory(profileRepository)
    )

    var pendingUser by remember { mutableStateOf<User?>(null) }

    val afterAuth: (User) -> Unit = { user ->
        pendingUser = user

        // Recargamos todo lo que pudiera tener datos del usuario anterior en memoria
        exploreOffersViewModel.loadOffers()
        myOffersViewModel.loadMyOffers()
        myApplicationsViewModel.loadMyApplications()
        myProfileViewModel.loadAll()
        myPaymentsViewModel.loadPayments()

        val destination = if (user.profileCompleted) Screen.Home.route else Screen.CompleteProfile.route
        navController.navigate(destination) {
            popUpTo(Screen.Login.route) { inclusive = true }
        }
    }

    val onLogout: () -> Unit = {
        scope.launch {
            sessionManager.clearToken()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        // ---------- Rutas públicas (sin Drawer) ----------

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = afterAuth,
                onGoToRegister = { navController.navigate(Screen.Register.route) },
                onGoToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = afterAuth,
                onGoToLogin = { navController.navigate(Screen.Login.route) }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onBackToLogin = { navController.navigate(Screen.Login.route) }
            )
        }

        composable(Screen.CompleteProfile.route) {
            CompleteProfileScreen(
                viewModel = profileViewModel,
                initialFirstName = pendingUser?.firstName ?: "",
                initialLastName = pendingUser?.lastName ?: "",
                onProfileCompleted = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.CompleteProfile.route) { inclusive = true }
                    }
                }
            )
        }

        // ---------- Rutas privadas (con Drawer) ----------

        composable(Screen.Home.route) {
            MainScaffold(navController, Screen.Home, onLogout) { modifier ->
                HomeScreen()
            }
        }

        composable(Screen.News.route) {
            MainScaffold(navController, Screen.News, onLogout) { modifier ->
                NewsScreen(viewModel = newsViewModel, modifier = modifier)
            }
        }

        composable(Screen.Videos.route) {
            MainScaffold(navController, Screen.Videos, onLogout) { modifier ->
                VideosScreen(viewModel = videoViewModel, modifier = modifier)
            }
        }

        composable(Screen.ExploreOffers.route) {
            MainScaffold(navController, Screen.ExploreOffers, onLogout) { modifier ->
                ExploreOffersScreen(
                    viewModel = exploreOffersViewModel,
                    onOfferClick = { offerId ->
                        navController.navigate(Screen.OfferDetail.createRoute(offerId))
                    },
                    modifier = modifier
                )
            }
        }

        composable(
            route = Screen.OfferDetail.route,
            arguments = listOf(navArgument("offerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val offerId = backStackEntry.arguments?.getString("offerId") ?: return@composable
            val offerDetailViewModel: OfferDetailViewModel = viewModel(
                key = offerId,
                factory = OfferDetailViewModelFactory(offerRepository, offerId)
            )
            MainScaffold(navController, Screen.OfferDetail, onLogout) { modifier ->
                OfferDetailScreen(viewModel = offerDetailViewModel, modifier = modifier)
            }
        }

        composable(Screen.OffersMap.route) {
            MainScaffold(navController, Screen.OffersMap, onLogout) { modifier ->
                OffersMapScreen(
                    viewModel = exploreOffersViewModel,
                    onOfferClick = { offerId ->
                        navController.navigate(Screen.OfferDetail.createRoute(offerId))
                    },
                    modifier = modifier
                )
            }
        }

        composable(Screen.PublishOffer.route) {
            MainScaffold(navController, Screen.PublishOffer, onLogout) { modifier ->
                PublishOfferScreen(
                    viewModel = publishOfferViewModel,
                    onPublished = {
                        publishOfferViewModel.resetToForm()
                        navController.navigate(Screen.MyOffers.route) {
                            popUpTo(Screen.PublishOffer.route) { inclusive = true }
                        }
                    },
                    modifier = modifier
                )
            }
        }

        composable(Screen.MyOffers.route) {
            MainScaffold(navController, Screen.MyOffers, onLogout) { modifier ->
                MyOffersScreen(
                    viewModel = myOffersViewModel,
                    onOfferClick = { offerId ->
                        navController.navigate(Screen.ManageApplicants.createRoute(offerId))
                    },
                    modifier = modifier
                )
            }
        }

        composable(
            route = Screen.ManageApplicants.route,
            arguments = listOf(navArgument("offerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val offerId = backStackEntry.arguments?.getString("offerId") ?: return@composable
            val manageApplicantsViewModel: ManageApplicantsViewModel = viewModel(
                key = offerId,
                factory = ManageApplicantsViewModelFactory(applicationRepository, offerId)
            )
            MainScaffold(navController, Screen.ManageApplicants, onLogout) { modifier ->
                ManageApplicantsScreen(viewModel = manageApplicantsViewModel, modifier = modifier)
            }
        }

        composable(Screen.MyApplications.route) {
            MainScaffold(navController, Screen.MyApplications, onLogout) { modifier ->
                MyApplicationsScreen(viewModel = myApplicationsViewModel, modifier = modifier)
            }
        }

        composable(Screen.MyProfile.route) {
            MainScaffold(navController, Screen.MyProfile, onLogout) { modifier ->
                MyProfileScreen(viewModel = myProfileViewModel, modifier = modifier)
            }
        }

        composable(Screen.MyPayments.route) {
            MainScaffold(navController, Screen.MyPayments, onLogout) { modifier ->
                MyPaymentsScreen(viewModel = myPaymentsViewModel, modifier = modifier)
            }
        }

        composable(Screen.ChangePassword.route) {
            MainScaffold(navController, Screen.ChangePassword, onLogout) { modifier ->
                ChangePasswordScreen(viewModel = changePasswordViewModel, modifier = modifier)
            }
        }

        composable(Screen.About.route) {
            MainScaffold(navController, Screen.About, onLogout) { modifier ->
                AboutScreen(modifier = modifier)
            }
        }
    }
}