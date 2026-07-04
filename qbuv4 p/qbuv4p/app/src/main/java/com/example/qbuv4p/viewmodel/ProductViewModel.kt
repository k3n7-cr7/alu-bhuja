package com.example.qbuv4p.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.qbuv4p.data.AppDatabase
import com.example.qbuv4p.data.Product
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val productDao = database.productDao()

    val allProducts: LiveData<List<Product>> = productDao.getAllProducts().asLiveData()

    fun insert(product: Product) = viewModelScope.launch {
        productDao.insertProduct(product)
    }

    fun delete(product: Product) = viewModelScope.launch {
        productDao.deleteProduct(product)
    }
}
