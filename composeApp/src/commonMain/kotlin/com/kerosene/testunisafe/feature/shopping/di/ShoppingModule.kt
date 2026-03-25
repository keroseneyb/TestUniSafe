package com.kerosene.testunisafe.feature.shopping.di

import com.kerosene.testunisafe.data.repository.ShoppingRepositoryImpl
import com.kerosene.testunisafe.domain.repository.ShoppingRepository
import com.kerosene.testunisafe.domain.usecase.AddItemToListUseCase
import com.kerosene.testunisafe.domain.usecase.CreateShoppingListUseCase
import com.kerosene.testunisafe.domain.usecase.CrossItOffUseCase
import com.kerosene.testunisafe.domain.usecase.GetAllShoppingListsUseCase
import com.kerosene.testunisafe.domain.usecase.MoveItemUseCase
import com.kerosene.testunisafe.domain.usecase.RemoveItemFromListUseCase
import com.kerosene.testunisafe.domain.usecase.RemoveShoppingListUseCase
import com.kerosene.testunisafe.domain.usecase.UpdateItemInListUseCase
import com.kerosene.testunisafe.feature.shopping.presentation.ShoppingViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val shoppingModule = module {
    single<ShoppingRepository> { ShoppingRepositoryImpl(get(), get()) }
    
    factoryOf(::GetAllShoppingListsUseCase)
    factoryOf(::CreateShoppingListUseCase)
    factoryOf(::RemoveShoppingListUseCase)
    factoryOf(::AddItemToListUseCase)
    factoryOf(::RemoveItemFromListUseCase)
    factoryOf(::UpdateItemInListUseCase)
    factoryOf(::MoveItemUseCase)
    factoryOf(::CrossItOffUseCase)

    viewModelOf(::ShoppingViewModel)
}
