package com.dogo.klotinecommercemvvm

import com.dogo.klotinecommercemvvm.core.ImageUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageUrlTest {

    private val base = "http://127.0.0.1:3000/"

    @Test
    fun `colapsa la doble barra que genera el backend`() {
        // URL real encontrada en Room: el servidor responde 401 con "//uploads" y 200 con "/uploads"
        assertEquals(
            "http://127.0.0.1:3000/uploads/categories/4/pcgamer.jpg",
            ImageUrl.normalize("http://127.0.0.1:3000//uploads/categories/4/pcgamer.jpg", base)
        )
    }

    @Test
    fun `no toca el esquema ni el query string`() {
        assertEquals(
            "https://cdn.example.com/a/b.png?x=//y",
            ImageUrl.normalize("https://cdn.example.com//a///b.png?x=//y", base)
        )
    }

    @Test
    fun `es idempotente`() {
        val once = ImageUrl.normalize("http://127.0.0.1:3000//uploads//x.png", base)
        assertEquals(once, ImageUrl.normalize(once, base))
    }

    @Test
    fun `reapunta una direccion local vieja al origen actual cuando el puerto coincide`() {
        assertEquals(
            "http://127.0.0.1:3000/uploads/x.png",
            ImageUrl.normalize("http://192.168.132.1:3000//uploads/x.png", base)
        )
        assertEquals(
            "http://127.0.0.1:3000/uploads/x.png",
            ImageUrl.normalize("http://localhost:3000/uploads/x.png", base)
        )
    }

    @Test
    fun `no reapunta si el puerto es otro o el host es publico`() {
        assertEquals(
            "http://192.168.1.50:9000/uploads/x.png",
            ImageUrl.normalize("http://192.168.1.50:9000/uploads/x.png", base)
        )
        assertEquals(
            "https://images.example.com/uploads/x.png",
            ImageUrl.normalize("https://images.example.com/uploads/x.png", base)
        )
    }

    @Test
    fun `deja intactas las rutas locales y los valores vacios`() {
        assertEquals("content://media/external/images/1", ImageUrl.normalize("content://media/external/images/1", base))
        assertEquals("/data/user/0/app/files/foto.png", ImageUrl.normalize("/data/user/0/app/files/foto.png", base))
        assertEquals("", ImageUrl.normalize("", base))
        assertNull(ImageUrl.normalize(null, base))
    }

    @Test
    fun `reconoce rangos de red local`() {
        listOf("localhost", "127.0.0.1", "10.0.2.2", "192.168.18.9", "172.16.0.1", "172.31.255.1").forEach {
            assertTrue(it, ImageUrl.isLocalHost(it))
        }
        listOf("172.32.0.1", "8.8.8.8", "example.com").forEach {
            assertTrue(it, !ImageUrl.isLocalHost(it))
        }
    }
}
