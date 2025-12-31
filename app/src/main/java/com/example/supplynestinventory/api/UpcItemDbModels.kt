package com.example.supplynestinventory.api

import com.google.gson.annotations.SerializedName

data class UpcItemDbResponse(
    @SerializedName("code")
    val code: String,
    
    @SerializedName("total")
    val total: Int,
    
    @SerializedName("items")
    val items: List<UpcItem>?
)

data class UpcItem(
    @SerializedName("ean")
    val ean: String?,
    
    @SerializedName("title")
    val title: String?,
    
    @SerializedName("upc")
    val upc: String?,
    
    @SerializedName("gtin")
    val gtin: String?,
    
    @SerializedName("elid")
    val elid: String?,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("brand")
    val brand: String?,
    
    @SerializedName("model")
    val model: String?,
    
    @SerializedName("color")
    val color: String?,
    
    @SerializedName("size")
    val size: String?,
    
    @SerializedName("dimension")
    val dimension: String?,
    
    @SerializedName("weight")
    val weight: String?,
    
    @SerializedName("category")
    val category: String?,
    
    @SerializedName("currency")
    val currency: String?,
    
    @SerializedName("lowest_recorded_price")
    val lowestRecordedPrice: Double?,
    
    @SerializedName("highest_recorded_price")
    val highestRecordedPrice: Double?,
    
    @SerializedName("images")
    val images: List<String>?,
    
    @SerializedName("offers")
    val offers: List<Map<String, Any>>?,
    
    @SerializedName("asin")
    val asin: String?,
    
    @SerializedName("parent_category")
    val parentCategory: String?,
    
    @SerializedName("sub_category")
    val subCategory: String?,
    
    @SerializedName("cpid")
    val cpid: String?,
    
    @SerializedName("manufacturer")
    val manufacturer: String?,
    
    @SerializedName("age_group")
    val ageGroup: String?,
    
    @SerializedName("ingredients")
    val ingredients: String?,
    
    @SerializedName("nutrition_facts")
    val nutritionFacts: String?,
    
    @SerializedName("energy_efficiency_class")
    val energyEfficiencyClass: String?,
    
    @SerializedName("color_category")
    val colorCategory: String?,
    
    @SerializedName("material")
    val material: String?,
    
    @SerializedName("pattern")
    val pattern: String?
)

