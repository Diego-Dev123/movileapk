package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800

@Composable
fun DefaultButton(
    modifier: Modifier,
    text: String,
    onClick: () -> Unit,
    color: Color = Blue_800,
    icon: ImageVector = Icons.Default.ArrowForward,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    enabled: Boolean = true
){
    Button(
        modifier = modifier,
        onClick = { onClick() },
        enabled = enabled,
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = color.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = ""
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(text = text)


    }




}