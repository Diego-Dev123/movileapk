package com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service

import com.dogo.klotinecommercemvvm.domain.model.CheckoutRequest
import com.dogo.klotinecommercemvvm.domain.repository.MercadoPagoCheckoutRepository

class CreateCheckoutPreferenceUseCase(private val repository: MercadoPagoCheckoutRepository) {
    suspend operator fun invoke (checkoutRequest: CheckoutRequest) = repository.createCheckoutPreference(checkoutRequest)
}