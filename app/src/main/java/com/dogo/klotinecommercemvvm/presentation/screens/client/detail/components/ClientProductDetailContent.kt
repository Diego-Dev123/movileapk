package com.dogo.klotinecommercemvvm.presentation.screens.client.detail.components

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
import com.dogo.klotinecommercemvvm.ui.theme.Blue_500
import com.dogo.klotinecommercemvvm.ui.theme.BlueTint
import com.dogo.klotinecommercemvvm.ui.theme.Teal_500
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
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import com.dogo.klotinecommercemvvm.ui.theme.grisOscuro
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
    val unitPrice = vm.product.price

    BoxWithConstraints(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .background(Color(0xFFF7FBFE))
    ) {
        //en teléfonos pequeños el héroe se encoge para que la tarjeta de abajo conserve espacio útil
        val heroHeight = (maxHeight * HeroScreenFraction).coerceIn(HeroMinHeight, HeroMaxHeight)

        ProductHero(state = state, images = images, heroHeight = heroHeight, onBack = onBack)

        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = heroHeight - SheetOverlap)
                .shadow(12.dp, RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)),
            shape = RoundedCornerShape(topEnd = 40.dp, topStart = 40.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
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
                        color = grisOscuro
                    )
                    Text(
                        modifier = Modifier.padding(top = 4.dp),
                        text = formatPrice(unitPrice),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Blue_800
                    )

                    SectionDivider()
                    SectionTitle("Descripción")
                    Text(
                        text = vm.product.description,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color.DarkGray
                    )

                    SectionDivider()
                    SectionTitle("Tu pedido")
                    OrderRow("Cantidad" ,"${vm.quantity}")
                    Spacer(modifier = Modifier.height(4.dp))
                    OrderRow("Precio por unidad", formatPrice(unitPrice))
                    Spacer(modifier = Modifier.height(4.dp))
                    OrderRow("Total", formatPrice(vm.price), bold = true)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .width(120.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = grisOscuro,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { vm.remove() }
                                    .padding(horizontal = 12.dp),
                                text = "-",
                                fontSize = 24.sp,
                                color = Color.White
                            )
                            Text(
                                text = vm.quantity.toString(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { vm.add() }
                                    .padding(horizontal = 12.dp),
                                text = "+",
                                fontSize = 24.sp,
                                color = Color.White
                            )
                        }
                    }

                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue_800),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                        onClick = { vm.saveItem() }
                    ) {
                        Text(text = "AGREGAR", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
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
private fun ProductHero(state: PagerState, images: List<String>, heroHeight: Dp, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .background(Brush.verticalGradient(listOf(BlueTint, Color(0xFFF7FBFE))))
            .drawBehind {
                //mismos círculos translúcidos que la pantalla de roles, para mantener el lenguaje visual
                drawCircle(Blue_500.copy(alpha = 0.10f), radius = size.width * 0.5f, center = Offset(size.width * 0.95f, size.height * 0.08f))
                drawCircle(Teal_500.copy(alpha = 0.10f), radius = size.width * 0.38f, center = Offset(size.width * 0.02f, size.height * 0.62f))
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
            if (images.size > 1) PhotoCounter(state)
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
            .shadow(4.dp, CircleShape)
            .background(Color.White.copy(alpha = 0.92f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "${state.currentPage + 1}/${state.pageCount}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = grisOscuro
        )
    }
}

@Composable
private fun HeroButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(4.dp, CircleShape)
            .background(Color.White.copy(alpha = 0.92f), CircleShape)
            .clip(CircleShape)
            .clickable(onClickLabel = "Volver", role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Volver",
            tint = grisOscuro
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
        color = grisOscuro
    )
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 12.dp),
        thickness = 1.dp,
        color = Color(0xFFE3E3E8)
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
            color = if (bold) Color.Black else Color.DarkGray
        )
        Text(
            text = value,
            fontSize = if (bold) 15.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}


