package com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.ReturnReason
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuIconButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuOptionRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuStepper
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

@Composable
fun ReturnCreateScreen(navController: NavHostController, vm: ReturnCreateViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            when (e) {
                is ReturnEvent.Message -> messenger.show(e.text, if (e.error) MessageType.Error else MessageType.Success)
                is ReturnEvent.Created -> navController.navigate(PostSaleScreen.returnDetail(e.id)) {
                    popUpTo(PostSaleScreen.RETURN_NEW) { inclusive = true }
                }
            }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_EVIDENCES)) { vm.addPhotos(it) }
    val c = AppTheme.colors
    val data = (vm.returnable as? Resource.Success)?.data

    Scaffold(
        containerColor = c.screen,
        topBar = { DefaultTopBar("Devolver productos", upAvailable = true, navController = navController) },
        bottomBar = {
            if (data?.eligible == true) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.screenH, vertical = Spacing.md)) {
                    NeuButton(
                        if (vm.selectedCount > 0) "Solicitar devolución (${vm.selectedCount})" else "Solicitar devolución",
                        onClick = vm::submit,
                        modifier = Modifier.fillMaxWidth(),
                        size = ButtonSize.Large,
                        loading = vm.sending,
                        icon = AppIcons.ReturnArrow
                    )
                }
            }
        }
    ) { padding ->
        when (val r = vm.returnable) {
            null, Resource.Loading -> SkeletonDetail(paddingValues = padding)
            is Resource.Failure -> ErrorStateView(r.message, onRetry = { vm.load() }, paddingValues = padding)
            is Resource.Success -> if (!r.data.eligible) {
                EmptyStateView(
                    title = "No se puede devolver",
                    message = r.data.message ?: "Este pedido ya no admite devoluciones.",
                    icon = AppIcons.ReturnArrow,
                    paddingValues = padding,
                    actionText = "Escribir a soporte",
                    onAction = { navController.navigate(PostSaleScreen.support(order = vm.orderId)) }
                )
            } else Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenH, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                r.data.deadline?.let {
                    Text("Pedido #${vm.orderId} · puedes solicitarla hasta el ${formatOrderDate(it).substringBefore(' ')}",
                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                NeuSection("¿Qué quieres devolver?", icon = AppIcons.Package) {
                    r.data.items.orEmpty().forEach { item ->
                        ReturnItemRow(item) {
                            NeuStepper(
                                value = vm.quantities[item.productId] ?: 0,
                                onChange = { vm.quantities[item.productId] = it },
                                min = 0,
                                max = item.quantity
                            )
                        }
                    }
                    val estimate = r.data.items.orEmpty().sumOf { (it.unitPaid ?: 0.0) * (vm.quantities[it.productId] ?: 0) }
                    if (estimate > 0) {
                        Text("Reembolso estimado: ${formatPrice(estimate)}", style = MaterialTheme.typography.titleSmall, color = c.primary,
                            modifier = Modifier.padding(top = Spacing.xs))
                    }
                }
                NeuSection("Motivo", icon = AppIcons.Tune) {
                    ReturnReason.entries.forEach { reason ->
                        NeuOptionRow(reason.label, selected = vm.reason == reason, onClick = { vm.reason = reason })
                    }
                }
                NeuTextField(
                    value = vm.description,
                    onValueChange = { vm.description = it },
                    label = if (vm.reason?.needsDetail == true) "Cuéntanos qué pasó" else "Comentario (opcional)",
                    singleLine = false,
                    minLines = 3,
                    maxLength = 1000,
                    capitalization = KeyboardCapitalization.Sentences,
                    errorText = if (vm.showErrors) vm.descriptionError else null
                )
                NeuSection("Fotos (opcional)", icon = AppIcons.Photo) {
                    Text("Ayudan a revisar más rápido, sobre todo si llegó dañado. Máximo $MAX_EVIDENCES.",
                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        vm.photos.forEach { uri ->
                            Box(Modifier.size(72.dp)) {
                                AppAsyncImage(uri, null, Modifier.fillMaxSize().neumorphic(c, Radius.sm, NeuDepth.Low).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                                NeuIconButton(Icons.Default.Close, "Quitar foto", { vm.photos.remove(uri) }, Modifier.align(Alignment.TopEnd), size = 26.dp)
                            }
                        }
                        if (vm.photos.size < MAX_EVIDENCES) {
                            NeuButton("Agregar", {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }, variant = ButtonVariant.Secondary, size = ButtonSize.Small, icon = AppIcons.Photo)
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.sm))
            }
        }
    }
}
