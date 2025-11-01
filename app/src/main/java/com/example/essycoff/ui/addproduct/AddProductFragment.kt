package com.example.essycoff.ui.addproduct

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.essycoff.R
import com.example.essycoff.data.model.Product
import com.example.essycoff.databinding.FragmentAddProductBinding
import com.example.essycoff.util.Constants
import com.example.essycoff.util.Prefs
import com.example.essycoff.util.loadImage
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class AddProductFragment : Fragment() {

    private var _binding: FragmentAddProductBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddProductViewModel by viewModels()
    private var imageUri: Uri? = null

    private val getContent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                imageUri = uri
                binding.ivProductImage.loadImage(uri.toString())
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.fabAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            getContent.launch(intent)
        }

        binding.btnSave.setOnClickListener {
            if (validateInputs()) {
                val product = createProductFromInputs()
                viewModel.addProduct(product, imageUri)
            }
        }
    }

    private fun validateInputs(): Boolean {
        with(binding) {
            val name = etProductName.text.toString().trim()
            val price = etProductPrice.text.toString().trim()
            val stock = etProductStock.text.toString().trim()

            if (name.isEmpty()) {
                tilProductName.error = "Nama produk tidak boleh kosong"
                return false
            }
            tilProductName.error = null

            if (price.isEmpty()) {
                tilProductPrice.error = "Harga tidak boleh kosong"
                return false
            }
            tilProductPrice.error = null

            if (stock.isEmpty()) {
                tilProductStock.error = "Stok tidak boleh kosong"
                return false
            }
            tilProductStock.error = null

            if (imageUri == null) {
                Toast.makeText(requireContext(), "Silakan pilih gambar produk", Toast.LENGTH_SHORT).show()
                return false
            }

            return true
        }
    }

    private fun createProductFromInputs(): Product {
        val product = Product()
        product.name = binding.etProductName.text.toString().trim()
        product.description = binding.etProductDescription.text.toString().trim()
        product.price = binding.etProductPrice.text.toString().toDouble()
        product.stock = binding.etProductStock.text.toString().toInt()
        
        // The image_url will be set after the image is uploaded in the ViewModel
        product.image_url = ""
        product.imageUrl = ""
        product.created_at = System.currentTimeMillis().toString()
        
        return product
    }

    private fun observeViewModel() {
        viewModel.addProductStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is AddProductStatus.Loading -> {
                    binding.btnSave.isEnabled = false
                    binding.btnSave.text = "Menyimpan..."
                }
                is AddProductStatus.Success -> {
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = "Simpan Produk"
                    Toast.makeText(requireContext(), "Produk berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
                is AddProductStatus.Error -> {
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = "Simpan Produk"
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
