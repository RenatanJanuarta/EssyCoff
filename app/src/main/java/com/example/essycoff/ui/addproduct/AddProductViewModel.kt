package com.example.essycoff.ui.addproduct

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.essycoff.data.model.Product
import com.example.essycoff.data.repository.ProductRepository
import com.example.essycoff.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class AddProductViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _addProductStatus = MutableLiveData<AddProductStatus>()
    val addProductStatus: LiveData<AddProductStatus> = _addProductStatus

    fun addProduct(product: Product, imageUri: Uri?) {
        _addProductStatus.value = AddProductStatus.Loading
        
        viewModelScope.launch {
            try {
                // Upload image first if exists
                val imageUrl = if (imageUri != null) {
                    val file = File(imageUri.path ?: "")
                    productRepository.uploadProductImage(file)
                } else ""
                
                // Update product with image URL
                val productWithImage = product.copy(imageUrl = imageUrl)
                
                // Add product to database
                productRepository.addProduct(productWithImage)
                
                _addProductStatus.value = AddProductStatus.Success
            } catch (e: Exception) {
                _addProductStatus.value = AddProductStatus.Error(e.message ?: "Gagal menambahkan produk")
            }
        }
    }
}

sealed class AddProductStatus {
    object Loading : AddProductStatus()
    object Success : AddProductStatus()
    data class Error(val message: String) : AddProductStatus()
}
