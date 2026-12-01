package dev.kevin.palabre.data

import dev.kevin.palabre.data.online.firebaseRooms
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PlatformHttpClientTest {
    @Test
    fun `sans adresse le jeu en ligne est ferme`() {
        assertNull(firebaseRooms(""))
        assertNull(firebaseRooms("   "))
    }

    @Test
    fun `avec une adresse les salons sont ouverts`() {
        assertNotNull(firebaseRooms("https://exemple.invalid"))
    }
}
