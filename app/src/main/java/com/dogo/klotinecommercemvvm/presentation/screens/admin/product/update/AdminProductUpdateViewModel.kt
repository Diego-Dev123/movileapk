package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.update

import com.dogo.klotinecommercemvvm.domain.model.LaunchConfig
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.presentation.util.parseServerDate
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.presentation.screens.admin.offer.OfferEditor
import com.dogo.klotinecommercemvvm.presentation.util.toServerDate
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Category
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.useCase.products.ProductsUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.AdminCategoryCreateState
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.mapper.toCategory
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.create.AdminProductCreateState
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.create.mapper.toProduct
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.update.mapper.toProduct
import com.dogo.klotinecommercemvvm.presentation.util.ResultingActivityHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class AdminProductUpdateViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val savedStateHandle: SavedStateHandle,
    private val productsUseCase: ProductsUseCase,
    private val postSale: PostSaleUseCases
): ViewModel() {


    var state by mutableStateOf(AdminProductUpdateState())
        private set

    var productResponse by mutableStateOf<Resource<Product>?> (null)
        private set

    var data = savedStateHandle.get<String>("product")
    var product = Product.fromJson(data?:"")

    //imagenes
    var file1: File? = null
    var file2: File? = null
    var files: MutableList<File> = mutableListOf()
    val resultingActivityHandler = ResultingActivityHandler()

    init {
        state = state.copy(
            name = product.name,
            description = product.description,
            image1 = product.image1?:"",
            image2 = product.image2?:"",
            price = product.price,
            cost = product.costPrice?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "",
            taxRate = product.taxRate,
            idCategory = product.idCategory)
    }

    // ---------- lanzamiento programado y preventa ----------
    var launchAt by mutableStateOf(parseServerDate(product.launchAt))
    var presaleStart by mutableStateOf(parseServerDate(product.presaleStartAt))
    var presaleEnd by mutableStateOf(parseServerDate(product.presaleEndAt))
    var presaleShips by mutableStateOf(parseServerDate(product.presaleShipsAt))
    var presalePrice by mutableStateOf(product.presalePrice?.toLong()?.toString().orEmpty())
    var presaleLimit by mutableStateOf(product.presaleLimit?.toString().orEmpty())
    var launchSaving by mutableStateOf(false)
        private set
    var showLaunch by mutableStateOf(false)
    var launchMessage by mutableStateOf<Pair<String, Boolean>?>(null)

    val launchError: String?
        get() {
            val presale = presaleStart != null || presaleEnd != null || presalePrice.isNotBlank() || presaleLimit.isNotBlank()
            return when {
                presale && (presaleStart == null || presaleEnd == null) -> "La preventa necesita fecha de inicio y de fin"
                presale && presaleEnd!! <= presaleStart!! -> "La preventa debe terminar después de empezar"
                presale && (presalePrice.toDoubleOrNull() ?: 0.0) <= 0.0 -> "Indica el precio de preventa"
                presale && (presaleLimit.toIntOrNull() ?: 0) <= 0 -> "Indica cuántas unidades vendes en preventa"
                presale && launchAt != null && presaleEnd!! > launchAt!! -> "La preventa debe terminar antes del lanzamiento"
                else -> null
            }
        }

    fun saveLaunch() = viewModelScope.launch {
        if (launchSaving || launchError != null) return@launch
        launchSaving = true
        val config = LaunchConfig(
            launchAt = launchAt?.let(::toServerDate),
            presaleStartAt = presaleStart?.let(::toServerDate),
            presaleEndAt = presaleEnd?.let(::toServerDate),
            presalePrice = presalePrice.toDoubleOrNull(),
            presaleLimit = presaleLimit.toIntOrNull(),
            presaleShipsAt = presaleShips?.let(::toServerDate)
        )
        launchMessage = when (val r = postSale.configureLaunch(product.id.orEmpty(), config)) {
            is Resource.Success -> {
                showLaunch = false
                "Lanzamiento guardado" to false
            }
            is Resource.Failure -> r.message to true
            Resource.Loading -> null
        }
        launchSaving = false
    }

    // ---------- oferta automática (se aplica sola, sin código; los cupones van aparte) ----------
    val offer = OfferEditor(product.offerPercent, product.offerStartAt, product.offerEndAt)

    // precio final con IVA que verá el cliente con la oferta
    val offerPreview: String?
        get() = offer.percentValue?.let {
            "El cliente pagará ${formatPrice(product.listPrice * (100 - it) / 100)} en lugar de ${formatPrice(product.listPrice)} (IVA incluido)"
        }

    fun saveOffer(remove: Boolean = false) = viewModelScope.launch {
        offer.save(remove) { postSale.productOffer(product.id.orEmpty(), it) }?.let { launchMessage = it }
    }

    //upd

    fun updateProduct() = viewModelScope.launch {

        if (file1 == null && file2 == null) {
            productResponse = Resource.Loading

            val result = productsUseCase.updateProduct(
                product.id!!,
                state.toProduct()
            )

            productResponse = result

        } else {

            val selectedFiles = mutableListOf<File>()
            val imagePositions = mutableListOf<Int>()

            if (file1 != null) {
                selectedFiles.add(file1!!)
                imagePositions.add(1)
            }

            if (file2 != null) {
                selectedFiles.add(file2!!)
                imagePositions.add(2)
            }

            val productToUpdate = state.toProduct().copy(
                imageToUpdate = imagePositions
            )

            productResponse = Resource.Loading

            val result = productsUseCase.updateWithImageProduct(
                product.id!!,
                productToUpdate,
                selectedFiles
            )

            productResponse = result
        }
        files.clear()
        file1 = null
        file2 = null
        state.imageToUpdate.clear()
    }




    //selecionar desde galeria
    fun pickImage(imageNumber: Int) = viewModelScope.launch{
        // se copia y reduce fuera del hilo principal; si falla, el handler avisa al usuario
        val picked = resultingActivityHandler.pickImage(context) ?: return@launch
        if(imageNumber == 1){
            file1 = picked.file
            state = state.copy(image1 = picked.uri.toString())
        } else if(imageNumber == 2){
            file2 = picked.file
            state = state.copy(image2 = picked.uri.toString())
        }
    }
    //tomar foto
    fun takePhoto(imageNumber: Int) = viewModelScope.launch {
        val photo = resultingActivityHandler.takePhoto(context)
        if(photo!=null){
            if(imageNumber == 1){
                state = state.copy(image1 = photo.path)
                file1 = photo
//                files.add(file1!!)
            } else if(imageNumber == 2){
                state = state.copy(image2 = photo.path)
                file2 = photo
//                files.add(file2!!)
            }

        }

    }

    fun onNameInput(input: String){
        state = state.copy(name = input)
    }
    fun onDescriptionInput(input: String){
        state = state.copy(description = input)
    }
    fun onPriceInput(input: String){
        state = state.copy(price = input.toDoubleOrNull() ?: 0.0)
    }
    fun onCostInput(input: String) { state = state.copy(cost = input) }
    fun onTaxRate(rate: Double?) { state = state.copy(taxRate = rate) }

}