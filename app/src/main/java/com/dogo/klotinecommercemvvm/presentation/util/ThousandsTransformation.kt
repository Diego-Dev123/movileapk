package com.dogo.klotinecommercemvvm.presentation.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Muestra montos con separador de miles mientras se escriben ("1250000" se ve "1.250.000").
 * Solo cambia lo que se ve: el valor del campo sigue siendo solo dígitos (y un "." decimal opcional,
 * que se muestra como ","), así que la lógica que lo convierte a número no cambia.
 */
object ThousandsTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val dot = raw.indexOf('.')
        val intPart = if (dot >= 0) raw.substring(0, dot) else raw
        val decimals = if (dot >= 0) raw.substring(dot + 1) else null

        // posiciones del texto original -> transformado (los separadores se intercalan en la parte entera)
        val out = StringBuilder()
        val toTransformed = IntArray(raw.length + 1)
        intPart.forEachIndexed { i, ch ->
            if (i > 0 && (intPart.length - i) % 3 == 0) out.append('.')
            toTransformed[i] = out.length
            out.append(ch)
        }
        toTransformed[intPart.length] = out.length
        if (decimals != null) {
            out.append(',')
            decimals.forEachIndexed { j, ch ->
                toTransformed[intPart.length + 1 + j] = out.length
                out.append(ch)
            }
            toTransformed[raw.length] = out.length
        }

        val toOriginal = IntArray(out.length + 1)
        var o = 0
        for (t in 0..out.length) {
            while (o < raw.length && toTransformed[o] + 1 <= t) o++
            toOriginal[t] = o
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = toTransformed[offset.coerceIn(0, raw.length)]
            override fun transformedToOriginal(offset: Int) = toOriginal[offset.coerceIn(0, out.length)]
        }
        return TransformedText(AnnotatedString(out.toString()), mapping)
    }
}
