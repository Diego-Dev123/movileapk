package com.dogo.klotinecommercemvvm.presentation.screens.auth.login.components

import androidx.compose.foundation.border
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import android.content.ContentValues
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.presentation.components.DefaultButton
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AuthBackground
import com.dogo.klotinecommercemvvm.presentation.components.AuthButton
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTextField
import com.dogo.klotinecommercemvvm.presentation.components.JumpingCart
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.auth.AuthScreen
import com.dogo.klotinecommercemvvm.presentation.screens.auth.login.LoginViewModel
import dagger.hilt.android.lifecycle.HiltViewModel

@Composable
fun LoginContent(navController: NavHostController, padingValues: PaddingValues, vm: LoginViewModel = hiltViewModel()) {

    val state = vm.state
    val context = LocalContext.current

    LaunchedEffect(vm.MessageError) {
        if (vm.MessageError != "") {
            Toast.makeText(context, vm.MessageError, Toast.LENGTH_LONG).show()
            vm.MessageError = ""
        }
    }

        AuthBackground {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 50.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                JumpingCart(size = 100.dp)
                Text(
                    modifier = Modifier.padding(top = 7.dp),
                    text = "DievApp",
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.textPrimary,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                val cardShape = RoundedCornerShape(topEnd = 30.dp, topStart = 30.dp)
                NeuCard(
            // borde fino de luz: separa la tarjeta del fondo de marca también en tema oscuro
            modifier = Modifier.fillMaxWidth()
                .border(1.dp, AppTheme.colors.neuLight.copy(alpha = 0.7f), cardShape),
            shape = cardShape,
            contentPadding = PaddingValues(0.dp)
        ) {
                    Column(
                        modifier = Modifier.padding(top = 30.dp, end = 30.dp, start = 30.dp, bottom = 24.dp)
                            .verticalScroll(
                                rememberScrollState()
                            )
                    ) {
                        Text(
                            modifier = Modifier.padding(bottom = 20.dp),
                            text = "INGRESAR",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = AppTheme.colors.textPrimary
                        )

                        DefaultTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.email,
                            onValueChange = { text ->
                                vm.onEmailInput(text)
                            },
                            label = "Correo electronico",
                            icon = Icons.Default.Email,
                            keyboardType = KeyboardType.Email
                        )

                        DefaultTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.password,
                            onValueChange = { text ->
                                vm.onPasswordInput(text)
                            },
                            label = "Contraseña",
                            icon = Icons.Default.Lock,
                            keyboardType = KeyboardType.Password,
                            hideText = true,
                            showPasswordToggle = true
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        //boton
                        AuthButton(
                            text = "Iniciar sesión",
                            loading = vm.loginResponse is Resource.Loading,
                            onClick = { vm.login() }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        //texto de abajo
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "No tienes cuenta?", color = AppTheme.colors.textPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                modifier = Modifier.clickable { navController.navigate(route = AuthScreen.Register.route) },
                                color = AppTheme.colors.primary,
                                fontWeight = FontWeight.Bold,
                                text = "Registrarse"
                            )
                        }
                    }
                }
            }
        }
}

