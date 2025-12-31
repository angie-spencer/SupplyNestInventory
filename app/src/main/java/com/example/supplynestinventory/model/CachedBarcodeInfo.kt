package com.example.supplynestinventory.model

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

open class CachedBarcodeInfo : RealmObject {
    @PrimaryKey
    var barcode: String = ""
    
    var productName: String = ""
    var brand: String = ""
    var description: String? = null
    var lookupDate: Long = 0
    var source: String = ""
    var additionalInfo: String? = null  // JSON string of extra fields from API

    constructor()

    constructor(
        barcode: String,
        productName: String,
        brand: String,
        description: String?,
        lookupDate: Long,
        source: String,
        additionalInfo: String? = null
    ) {
        this.barcode = barcode
        this.productName = productName
        this.brand = brand
        this.description = description
        this.lookupDate = lookupDate
        this.source = source
        this.additionalInfo = additionalInfo
    }
}

