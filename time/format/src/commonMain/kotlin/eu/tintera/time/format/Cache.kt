package eu.tintera.time.format

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)

internal class Cache<K, V> {
    // Inicializujeme atomickou referenci na prázdnou immutable mapu
    private val cacheRef = AtomicReference<Map<K, V>>(emptyMap())

    fun getOrPut(key: K, createValue: () -> V): V {
        // 1. Rychlý optimistický pokus o přečtení bez jakéhokoli zamykání
        cacheRef.load()[key]?.let { return it }

        // 2. Pokud hodnota chybí, musíme ji bezpečně dosadit pomocí CAS smyčky
        while (true) {
            val currentMap = cacheRef.load()
            // Pokud mezitím jiné vlákno hodnotu vyrobilo, použijeme ji
            currentMap[key]?.let { return it }

            // Vyrobíme novou hodnotu (např. platformní pattern nebo formatter)
            val newValue = createValue()
            val newMap = currentMap + (key to newValue)

            // Atomicky se pokusíme vyměnit starou mapu za novou.
            // Pokud compareAndSet vrátí true, výměna proběhla úspěšně a končíme.
            // Pokud vrátí false, znamená to, že nás jiné vlákno předběhlo, a smyčka 'while' zkusí proces znova.
            if (cacheRef.compareAndSet(currentMap, newMap)) {
                return newValue
            }
        }
    }
}