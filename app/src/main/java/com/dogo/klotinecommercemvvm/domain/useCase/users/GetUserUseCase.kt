package com.dogo.klotinecommercemvvm.domain.useCase.users

import com.dogo.klotinecommercemvvm.domain.repository.UsersRepository

class GetUserUseCase constructor(private val repository: UsersRepository) {

    suspend operator fun invoke(id: String) = repository.findById(id)
}
