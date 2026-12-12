package com.example.mekanikgo.util

import org.osmdroid.tileprovider.tilesource.XYTileSource

object OsmTileSource {
    val MAPS_HOT = XYTileSource(
        "OSM_HOT_MAP",
        0,
        19,
        256,
        ".png",
        arrayOf(
            "https://a.tile.openstreetmap.fr/hot/",
            "https://b.tile.openstreetmap.fr/hot/",
            "https://c.tile.openstreetmap.fr/hot/"
        )
    )
}
