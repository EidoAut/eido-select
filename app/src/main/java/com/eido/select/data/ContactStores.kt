package com.eido.select.data

import com.eido.select.domain.ManagedContactRepository

/** Captures the real/demo storage choice before asynchronous editing starts. */
interface ContactStores {
    val demo: ManagedContactRepository
    fun get(demoMode: Boolean): ManagedContactRepository
}
