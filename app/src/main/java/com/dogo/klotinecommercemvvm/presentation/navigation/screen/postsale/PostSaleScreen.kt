package com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale

// posventa, recogida, lanzamientos y privacidad: rutas que registran el NavHost del cliente y el del admin
object PostSaleScreen {
    const val ARG_ID = "id"
    const val ARG_ORDER = "order"
    const val ARG_CONVERSATION = "conversation"
    const val ARG_NAME = "name"

    // cliente: su propia conversación (conversation = 0); admin: la del cliente elegido
    const val SUPPORT = "support/chat?$ARG_CONVERSATION={$ARG_CONVERSATION}&$ARG_ORDER={$ARG_ORDER}&$ARG_NAME={$ARG_NAME}"
    fun support(conversation: Long = 0, order: Long = 0, name: String = "") =
        "support/chat?$ARG_CONVERSATION=$conversation&$ARG_ORDER=$order&$ARG_NAME=${android.net.Uri.encode(name)}"

    const val INBOX = "support/inbox"

    const val RETURNS = "returns/list"
    const val RETURN_DETAIL = "returns/detail/{$ARG_ID}"
    fun returnDetail(id: Long) = "returns/detail/$id"
    const val RETURN_NEW = "returns/new/{$ARG_ORDER}"
    fun returnNew(orderId: Long) = "returns/new/$orderId"

    const val PICKUP_CONFIRM = "pickup/confirm"
    const val PICKUP_POINTS = "pickup/points"
    // ubicación de un punto de recogida con el mismo formulario de la dirección de envío (mapa + DIVIPOLA)
    const val PICKUP_LOCATION = "pickup/location?address={address}"
    fun pickupLocation(addressJson: String?) =
        "pickup/location" + (addressJson?.let { "?address=${android.net.Uri.encode(it)}" } ?: "")

    const val LAUNCHES = "launches"
    const val PRIVACY = "privacy"
}
