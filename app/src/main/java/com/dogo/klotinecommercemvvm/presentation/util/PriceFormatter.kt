package com.dogo.klotinecommercemvvm.presentation.util

import java.text.NumberFormat

//formato de todos los precios que se muestran en la app: "$ 135,000" en vez de "$ 135000.0".
//El separador de miles sigue el idioma del teléfono y solo hay decimales si el precio los tiene
fun formatPrice(value: Double): String =
    "$ " + NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 }.format(value)
