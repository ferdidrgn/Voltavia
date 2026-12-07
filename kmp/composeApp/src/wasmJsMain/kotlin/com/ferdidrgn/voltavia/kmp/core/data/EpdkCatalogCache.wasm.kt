package com.ferdidrgn.voltavia.kmp.core.data

/** Online EPDK retrieval is unsupported on Wasm, so this target keeps using its bundled snapshot. */
actual fun createEpdkCatalogCache(platformContext: Any?): EpdkCatalogCache = NoopEpdkCatalogCache
