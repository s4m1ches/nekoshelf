package app.nekoshelf.launcher.domain

/** Covers on one shelf of the bookcase. */
const val COVERS_PER_ROW = 5

/** Shelves of the bookcase, one page of covers. */
const val SHELF_ROWS = 2

/**
 * Lays [items] out as covers: [perRow] to a shelf, [rows] shelves to a page. Result: pages → rows
 * → items, in order. A series group is one cover, never split.
 */
fun coverPages(items: List<ShelfItem>, perRow: Int = COVERS_PER_ROW, rows: Int = SHELF_ROWS): List<List<List<ShelfItem>>> =
    items.chunked(perRow.coerceAtLeast(1)).chunked(rows.coerceAtLeast(1))
