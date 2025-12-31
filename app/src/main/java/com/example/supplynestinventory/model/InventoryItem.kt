package com.example.supplynestinventory.model

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import io.realm.kotlin.types.annotations.Index

open class InventoryItem : RealmObject {
    @PrimaryKey
    var id: Long = 0
    
    @Index
    var name: String = ""
    
    @Index
    var dateAdded: Long = 0
    
    var colorName: String = ""  // Manufacturer's color name
    
    var colors: String = ""  // Basic color tags (comma-separated: red, blue, green, etc.)
    
    @Index
    var category: String = ""
    
    var size: String = ""
    
    @Index
    var barcode: String? = null
    
    // New fields
    var quantity: Int = 1
    
    @Index
    var brand: String = ""
    
    var weight: String = ""  // Yarn weight: Lace, Fingering, Sport, DK, Worsted, Bulky, Super Bulky
    
    var fiber: String = ""  // Material/fiber content
    
    var yardage: Int = 0  // Yards per skein (0 if not applicable)
    
    var dyeLot: String? = null  // Dye lot number for yarn
    
    @Index
    var location: String = ""  // Storage location
    
    var notes: String? = null  // Free-form notes
    
    var purchasePrice: Double = 0.0  // Price per unit
    
    var material: String = ""  // For hooks/needles: Aluminum, Bamboo, etc.
    
    var additionalInfo: String? = null  // JSON string of extra fields from API
    
    constructor()
    
    constructor(
        id: Long,
        name: String,
        dateAdded: Long,
        colorName: String,
        colors: String,
        category: String,
        size: String,
        barcode: String?,
        quantity: Int = 1,
        brand: String = "",
        weight: String = "",
        fiber: String = "",
        yardage: Int = 0,
        dyeLot: String? = null,
        location: String = "",
        notes: String? = null,
        purchasePrice: Double = 0.0,
        material: String = "",
        additionalInfo: String? = null
    ) {
        this.id = id
        this.name = name
        this.dateAdded = dateAdded
        this.colorName = colorName
        this.colors = colors
        this.category = category
        this.size = size
        this.barcode = barcode
        this.quantity = quantity
        this.brand = brand
        this.weight = weight
        this.fiber = fiber
        this.yardage = yardage
        this.dyeLot = dyeLot
        this.location = location
        this.notes = notes
        this.purchasePrice = purchasePrice
        this.material = material
        this.additionalInfo = additionalInfo
    }
}

