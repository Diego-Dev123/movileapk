package com.dogo.klotinecommercemvvm.presentation.screens.profile.info.components

import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import android.app.Activity
import android.content.Intent


import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.R

import com.dogo.klotinecommercemvvm.presentation.screens.profile.info.ProfileViewModel
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil3.Image
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.MainActivity
import com.dogo.klotinecommercemvvm.presentation.components.DefaultButton
import com.dogo.klotinecommercemvvm.presentation.components.DialogCapturePicture
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import kotlin.apply


@Composable
fun ProfileContent(paddingValues: PaddingValues, navController: NavHostController, vm: ProfileViewModel = hiltViewModel()){


    val activity = LocalActivity.current as? Activity

    //abrir la edición del perfil: lo dispara el botón, la foto y los datos editables (nombre y teléfono)
    val openEdit: () -> Unit = {
        vm.user?.let { user ->
            navController.navigate(route = "${Graph.PROFILE}/${user.toJson()}") {
                //evita abrir dos veces la pantalla si se toca rápido varias veces
                launchSingleTop = true
            }
        }
    }




    Box(
        modifier = Modifier.padding(paddingValues = paddingValues).padding(bottom = 50.dp)
    ){
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(id = R.drawable.profile_background),
            contentDescription = "",
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply {
                setToScale(0.6f, 0.6f, 0.6f, 1f)
            })
        )
        Column(modifier = Modifier.fillMaxWidth()) {

            //solo se ofrece cambiar de rol si el usuario tiene más de uno
            val hasMultipleRoles = (vm.user?.roles?.size ?: 0) > 1

            Row(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 15.dp, end = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (hasMultipleRoles) {
                    ProfileActionButton(
                        icon = painterResource(id = R.drawable.ic_group),
                        description = "Cambiar de rol",
                        onClick = {
                            //vuelve a la pantalla de selección de rol sin cerrar la sesión
                            activity?.finish()
                            activity?.startActivity(
                                Intent(activity, MainActivity::class.java)
                                    .putExtra(MainActivity.EXTRA_ROLE_SWITCH, true)
                            )
                        }
                    )
                }
                ProfileActionButton(
                    icon = rememberVectorPainter(Icons.Default.ExitToApp),
                    description = "Cerrar sesión",
                    onClick = {
                        vm.logout()
                        activity?.finish()
                        activity?.startActivity(Intent(activity, MainActivity::class.java))
                    }
                )
            }


            //tocar la foto también abre la edición; el lápiz indica que se puede editar
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                val avatarModifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Editar perfil", role = Role.Button, onClick = openEdit)

                if (!vm.user?.image.isNullOrBlank()){
                    AppAsyncImage(
                        modifier = avatarModifier,
                        model = vm.user?.image,
                        contentDescription = "",
                        contentScale = ContentScale.Crop,
                    )
                } else{
                    Image(
                        modifier = avatarModifier,
                        painter = painterResource(id = R.drawable.user_image),
                        contentDescription = ""
                    )
                }

                EditBadge(
                    onClick = openEdit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 2.dp)
                )
            }


            Spacer(modifier = Modifier.weight(1f))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(
                    topEnd = 40.dp,
                    topStart = 40.dp,
                ),
                colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    //nombre
                    Row(
                        modifier = Modifier.editableRow(openEdit),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = ""
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 5.dp)
                        ) {
                            Text(text = "${vm.user?.name} ${vm.user?.lastname}")
                            Text(
                                text = "Nombre del usuario",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    //email
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = ""
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 5.dp)
                        ) {
                            Text(text = vm.user?.email ?: "")
                            Text(
                                text = "Correo electronico",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    //telefono
                    Row(
                        modifier = Modifier.editableRow(openEdit),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = ""
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 5.dp)
                        ) {
                            Text(text = vm.user?.phone ?: "")
                            Text(
                                text = "Telefono",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))


                    DefaultButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Actualizar informacion",
                        onClick = openEdit
                    )
                    Spacer(modifier = Modifier.height(30.dp))



                }

            }
        }
    }


}

@Composable
private fun ProfileActionButton(
    icon: Painter,
    description: String,
    onClick: () -> Unit
) {
    IconButton(
        modifier = Modifier
            .size(44.dp)
            .background(Color.Black.copy(alpha = 0.35f), CircleShape),
        onClick = onClick
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = icon,
            contentDescription = description,
            tint = Color.White
        )
    }
}

//fila de dato editable: toda la fila es tocable (ripple con esquinas redondeadas).
//El margen interno compensa el superior para que la separación entre filas siga siendo la misma.
private fun Modifier.editableRow(onClick: () -> Unit): Modifier = this
    .fillMaxWidth()
    .padding(top = 11.dp)
    .clip(RoundedCornerShape(12.dp))
    .clickable(onClickLabel = "Editar perfil", role = Role.Button, onClick = onClick)
    .padding(horizontal = 4.dp, vertical = 4.dp)

/** Lápiz sobre la esquina de la foto: indica que la foto (y el perfil) se pueden editar. */
@Composable
private fun EditBadge(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .shadow(4.dp, CircleShape)
            .background(Blue_800, CircleShape)
            .border(2.dp, Color.White, CircleShape)
            .clip(CircleShape)
            .clickable(onClickLabel = "Editar perfil", role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(18.dp),
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            tint = Color.White
        )
    }
}
