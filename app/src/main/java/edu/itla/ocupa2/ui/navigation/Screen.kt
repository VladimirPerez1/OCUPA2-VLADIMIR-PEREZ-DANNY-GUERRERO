package edu.itla.ocupa2.ui.navigation

sealed class Screen(val route: String, val label: String) {
    object Register : Screen("register", "Registro")
    object Login : Screen("login", "Login")
    object ForgotPassword : Screen("forgot_password", "Olvidé mi clave")
    object CompleteProfile : Screen("complete_profile", "Completar perfil")

    object Home : Screen("home", "Inicio")
    object News : Screen("news", "Noticias")
    object Videos : Screen("videos", "Videos")
    object ExploreOffers : Screen("explore_offers", "Explorar ofertas")
    object OffersMap : Screen("offers_map", "Mapa de ofertas")
    object PublishOffer : Screen("publish_offer", "Publicar oferta")
    object MyOffers : Screen("my_offers", "Mis ofertas publicadas")
    object MyApplications : Screen("my_applications", "Mis aplicaciones")
    object MyProfile : Screen("my_profile", "Mi perfil")
    object MyPayments : Screen("my_payments", "Mis pagos")
    object ChangePassword : Screen("change_password", "Cambiar contraseña")
    object About : Screen("about", "Acerca de")

    object OfferDetail : Screen("offer_detail/{offerId}", "Detalle de oferta") {
        fun createRoute(offerId: String) = "offer_detail/$offerId"
    }

    object ManageApplicants : Screen("manage_applicants/{offerId}", "Aplicantes") {
        fun createRoute(offerId: String) = "manage_applicants/$offerId"
    }
}

// Módulos que aparecen en el menú lateral (todo lo que requiere sesión iniciada)
val drawerItems = listOf(
    Screen.Home,
    Screen.News,
    Screen.Videos,
    Screen.ExploreOffers,
    Screen.OffersMap,
    Screen.PublishOffer,
    Screen.MyOffers,
    Screen.MyApplications,
    Screen.MyProfile,
    Screen.MyPayments,
    Screen.ChangePassword,
    Screen.About
)