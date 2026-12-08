package com.dogo.klotinecommercemvvm.presentation.screens.client.detail.components

import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuStepper
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import com.dogo.klotinecommercemvvm.ui.theme.BlueTint
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.presentation.screens.client.detail.ClientProductDetailViewModel
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.optic.ecommerceappmvvm.presentation.components.DotsIndicator
import com.optic.ecommerceappmvvm.presentation.components.SliderView
import kotlinx.coroutines.delay

//alto de la zona de fotos (proporcional a la pantalla, con límites) y cuánto la tapa la tarjeta blanca de abajo
private val HeroMinHeight = 300.dp
private val HeroMaxHeight = 420.dp
private const val HeroScreenFraction = 0.46f
private val SheetOverlap = 32.dp

@Composable
fun ClientProductDetailContent(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
    vm: ClientProductDetailViewModel = hiltViewModel()
) {

    val images = vm.productImages
    val state = rememberPagerState(pageCount = { images.size })

    // "Producto agregado al carrito" (o pedir la cantidad si está en 0)
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.messages.collect { message ->
            val added = message.endsWith("agregado al carrito")
            messenger.show(message, if (added) MessageType.Success else MessageType.Info)
        }
    }
    val unitPrice = vm.product.salePrice // con IVA
    val productId = vm.product.id?.toLongOrNull()
    val favorites by com.dogo.klotinecommercemvvm.notification.UserLists.favorites.collectAsState()
    val alerts by com.dogo.klotinecommercemvvm.notification.UserLists.alerts.collectAsState()
    val isFavorite = productId != null && productId in favorites
    val hasAlert = productId != null && productId in alerts
    if (vm.showReviewDialog) {
        com.dogo.klotinecommercemvvm.presentation.components.ReviewDialog(vm.product.name, vm.sendingReview,
            onDismiss = { vm.showReviewDialog = false }, onSend = vm::sendReview)
    }

    BoxWithConstraints(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .background(AppTheme.colors.screen)
    ) {
        //en teléfonos pequeños el héroe se encoge para que la tarjeta de abajo conserve espacio útil
        val heroHeight = (maxHeight * HeroScreenFraction).coerceIn(HeroMinHeight, HeroMaxHeight)

        ProductHero(state = state, images = images, heroHeight = heroHeight, onBack = onBack,
            favorite = isFavorite, onFavorite = { vm.toggleFavorite(isFavorite) })

        NeuCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = heroHeight - SheetOverlap)
                .shadow(4.dp, RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)),
            shape = RoundedCornerShape(topEnd = 40.dp, topStart = 40.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = vm.product.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = AppTheme.colors.textPrimary
                    )
                    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatPrice(unitPrice),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = AppTheme.colors.primary
                        )
                        // oferta automática o preventa: precio normal tachado
                        if (vm.product.hasDiscount) {
                            Text(
                                text = formatPrice(vm.product.listPrice),
                                modifier = Modifier.padding(start = 8.dp),
                                fontSize = 15.sp,
                                color = AppTheme.colors.textTertiary,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                        }
                        vm.product.offerBadge?.let {
                            com.dogo.klotinecommercemvvm.presentation.components.OfferBadge(it, Modifier.padding(start = 8.dp))
                        }
                    }
                    if (vm.product.offerBadge != null) {
                        val ends = com.dogo.klotinecommercemvvm.presentation.util.parseServerDate(vm.product.activeOfferEndsAt)
                        Text(
                            if (ends != null) "Oferta válida hasta el ${com.dogo.klotinecommercemvvm.presentation.util.formatShortDateTime(ends)}"
                            else "Oferta por tiempo limitado",
                            fontSize = 13.sp,
                            color = AppTheme.colors.success
                        )
                    }
                    vm.reviews?.takeIf { it.count > 0 }?.let { r ->
                        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            com.dogo.klotinecommercemvvm.presentation.components.Stars(r.average)
                            Text("  ${r.average} · ${r.count} ${if (r.count == 1L) "reseña" else "reseñas"}",
                                fontSize = 13.sp, color = AppTheme.colors.textSecondary)
                        }
                    }
                    StockBadge(vm.product)
                    // agotado: suscribirse al aviso de disponibilidad
                    if (vm.product.isSoldOut && productId != null) {
                        NeuButton(
                            text = if (hasAlert) "Te avisaremos · cancelar aviso" else "Avísame cuando vuelva",
                            onClick = { vm.toggleAlert(hasAlert) },
                            modifier = Modifier.padding(top = 8.dp),
                            variant = ButtonVariant.Secondary,
                            size = ButtonSize.Medium,
                            icon = androidx.compose.material.icons.Icons.Default.Notifications
                        )
                    }

                    SectionDivider()
                    SectionTitle("Descripción")
                    Text(
                        text = vm.product.description,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = AppTheme.colors.textSecondary
                    )

                    SectionDivider()
                    SectionTitle("Tu pedido")
                    OrderRow("Cantidad" ,"${vm.quantity}")
                    Spacer(modifier = Modifier.height(4.dp))
                    OrderRow("Precio por unidad", formatPrice(unitPrice))
                    vm.product.taxAmount?.takeIf { it > 0 }?.let { tax ->
                        val rate = vm.product.appliedTaxRate?.let { r -> if (r % 1.0 == 0.0) "${r.toInt()} %" else "$r %" }.orEmpty()
                        OrderRow("IVA incluido $rate".trim(), formatPrice(tax * vm.quantity))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OrderRow("Total", formatPrice(vm.price), bold = true)

                    ReviewsSection(vm)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeuStepper(
                        value = vm.quantity,
                        onChange = { if (it > vm.quantity) vm.add() else if (it < vm.quantity) vm.remove() }
                    )
                    NeuButton(
                        text = if (vm.product.isSoldOut) "Agotado" else "Agregar al carrito",
                        onClick = { vm.saveItem() },
                        modifier = Modifier.weight(1f),
                        icon = androidx.compose.material.icons.Icons.Default.ShoppingCart,
                        enabled = !vm.product.isSoldOut
                    )
                }
            }
        }
    }

    //pasa sola a la siguiente foto; con una única foto no hay nada que mover
    LaunchedEffect(state.settledPage, images.size) {
        if (images.size <= 1) return@LaunchedEffect
        delay(AutoScrollMillis)
        state.animateScrollToPage((state.settledPage + 1) % images.size)
    }
}

private const val AutoScrollMillis = 6000L

/** Zona de fotos: fondo en degradado azul suave, carrusel, botón de volver, contador y puntos. */
@Composable
private fun ProductHero(state: PagerState, images: List<String>, heroHeight: Dp, onBack: () -> Unit,
                        favorite: Boolean, onFavorite: () -> Unit) {
    val c = AppTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .background(Brush.verticalGradient(listOf(c.primarySoft, c.screen)))
            .drawBehind {
                //mismos círculos translúcidos que la pantalla de roles, para mantener el lenguaje visual
                drawCircle(c.info.copy(alpha = 0.10f), radius = size.width * 0.5f, center = Offset(size.width * 0.95f, size.height * 0.08f))
                drawCircle(c.accent.copy(alpha = 0.10f), radius = size.width * 0.38f, center = Offset(size.width * 0.02f, size.height * 0.62f))
            }
    ) {
        SliderView(
            state = state,
            images = images,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            //arriba: fila de botones; abajo: solape de la tarjeta + puntos
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 52.dp, bottom = SheetOverlap + 28.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroButton(onClick = onBack)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (images.size > 1) PhotoCounter(state)
                FavoriteButton(favorite, onFavorite)
            }
        }

        if (images.size > 1) {
            PagerDots(
                state = state,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = SheetOverlap + 12.dp)
            )
        }
    }
}

//estos dos leen state.currentPage aquí dentro: al deslizar solo se recomponen ellos, no toda la pantalla
@Composable
private fun PagerDots(state: PagerState, modifier: Modifier = Modifier) {
    DotsIndicator(totalDots = state.pageCount, selectedIndex = state.currentPage, modifier = modifier)
}

@Composable
private fun PhotoCounter(state: PagerState) {
    Box(
        modifier = Modifier
            .shadow(2.dp, CircleShape)
            .background(AppTheme.colors.card.copy(alpha = 0.92f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "${state.currentPage + 1}/${state.pageCount}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = AppTheme.colors.textPrimary
        )
    }
}

@Composable
private fun HeroButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(2.dp, CircleShape)
            .background(AppTheme.colors.card.copy(alpha = 0.92f), CircleShape)
            .clip(CircleShape)
            .clickable(onClickLabel = "Volver", role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Volver",
            tint = AppTheme.colors.textSecondary
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        modifier = Modifier.padding(bottom = 6.dp),
        text = text,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = AppTheme.colors.textPrimary
    )
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 12.dp),
        thickness = 1.dp,
        color = AppTheme.colors.divider
    )
}

@Composable
private fun OrderRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (bold) 15.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) AppTheme.colors.textPrimary else AppTheme.colors.textSecondary
        )
        Text(
            text = value,
            fontSize = if (bold) 15.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}



// disponibilidad: agotado, últimas unidades o en stock (null = sin control, no se muestra)
@Composable
private fun StockBadge(product: com.dogo.klotinecommercemvvm.domain.model.Product) {
    val colors = AppTheme.colors
    val (text, color) = when {
        product.isSoldOut -> "Agotado" to colors.danger
        product.isLowStock -> "¡Últimas ${product.available} unidades!" to colors.warning
        product.available != null -> "${product.available} disponibles" to colors.success
        else -> return
    }
    Text(
        modifier = Modifier.padding(top = 6.dp),
        text = text,
        color = color,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp
    )
}

@Composable
private fun FavoriteButton(favorite: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(2.dp, CircleShape)
            .background(AppTheme.colors.card.copy(alpha = 0.92f), CircleShape)
            .clip(CircleShape)
            .clickable(onClickLabel = if (favorite) "Quitar de deseos" else "Guardar en deseos", role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (favorite) "En tu lista de deseos" else "Agregar a tu lista de deseos",
            tint = if (favorite) AppTheme.colors.danger else AppTheme.colors.textSecondary
        )
    }
}

// reseñas verificadas: resumen por estrellas, botón para calificar si ya lo recibió y lista
@Composable
private fun ReviewsSection(vm: ClientProductDetailViewModel) {
    val r = vm.reviews ?: return
    SectionDivider()
    SectionTitle("Reseñas")
    if (r.count == 0L) Text("Aún no hay reseñas", fontSize = 13.sp, color = AppTheme.colors.textSecondary)
    if (r.count > 0) {
        r.distribution.withIndex().reversed().forEach { (i, n) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 1.dp)) {
                Text("${i + 1}★", fontSize = 12.sp, color = AppTheme.colors.textSecondary, modifier = Modifier.width(28.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { if (r.count == 0L) 0f else n.toFloat() / r.count },
                    modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                    color = com.dogo.klotinecommercemvvm.ui.theme.AppTheme.colors.warning,
                    trackColor = AppTheme.colors.textSecondary.copy(alpha = 0.15f)
                )
                Text("$n", fontSize = 12.sp, color = AppTheme.colors.textSecondary, modifier = Modifier.width(32.dp).padding(start = 8.dp))
            }
        }
    }
    if (r.canReview) {
        NeuButton("Calificar este producto", { vm.showReviewDialog = true }, Modifier.padding(top = 8.dp),
            variant = ButtonVariant.Secondary, size = ButtonSize.Medium)
    }
    r.reviews.take(20).forEach { rev ->
        Column(Modifier.padding(top = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.dogo.klotinecommercemvvm.presentation.components.Stars(rev.rating.toDouble(), 14)
                Text("  ${rev.userName}${if (rev.mine) " (tú)" else ""} · Compra verificada", fontSize = 12.sp,
                    color = AppTheme.colors.textSecondary)
            }
            rev.comment?.let { Text(it, fontSize = 14.sp, color = AppTheme.colors.textPrimary) }
            if (rev.commentHidden && rev.mine) Text("Tu comentario fue ocultado por moderación", fontSize = 11.sp, color = AppTheme.colors.warning)
            rev.adminReply?.let { Text("Respuesta de la tienda: $it", fontSize = 13.sp, color = AppTheme.colors.textSecondary,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)) }
        }
    }
}
