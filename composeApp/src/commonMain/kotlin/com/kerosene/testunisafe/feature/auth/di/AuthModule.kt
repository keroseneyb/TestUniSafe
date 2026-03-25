package com.kerosene.testunisafe.feature.auth.di

import com.kerosene.testunisafe.data.repository.AuthRepositoryImpl
import com.kerosene.testunisafe.domain.repository.AuthRepository
import com.kerosene.testunisafe.domain.usecase.GenerateRegistrationCodeUseCase
import com.kerosene.testunisafe.domain.usecase.GetAuthKeyUseCase
import com.kerosene.testunisafe.feature.auth.presentation.AuthViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    factory { AuthRepositoryImpl(get()) } bind AuthRepository::class
    factoryOf(::GetAuthKeyUseCase)
    factoryOf(::GenerateRegistrationCodeUseCase)
    viewModel { AuthViewModel(get(), get(), get()) }
}