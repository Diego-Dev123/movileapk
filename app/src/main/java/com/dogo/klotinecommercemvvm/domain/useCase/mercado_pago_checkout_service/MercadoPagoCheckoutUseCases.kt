package com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service

import com.dogo.klotinecommercemvvm.domain.repository.MercadoPagoCheckoutRepository

data class MercadoPagoCheckoutUseCases(
    val createCheckoutPreference: CreateCheckoutPreferenceUseCase,
    val syncPayment: SyncPaymentUseCase
)

// pregunta al backend (y este a Mercado Pago) cómo quedó el pago del pedido
class SyncPaymentUseCase(private val repository: MercadoPagoCheckoutRepository) {
    suspend operator fun invoke(idOrder: Long) = repository.syncPayment(idOrder)
}
