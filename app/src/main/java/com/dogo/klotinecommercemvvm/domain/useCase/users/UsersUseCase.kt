package com.dogo.klotinecommercemvvm.domain.useCase.users

data class UsersUseCase(
    val getUser: GetUserUseCase,
    val updateUser: UpdateUsersUseCase,
    val updateUserWithImage: UpdateUsersWithImageUseCase
)
