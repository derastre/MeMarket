package com.example.android.memarket.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Product(
    public var Id:  String? = null,
    public var Name: String? = null,
    public var Type: String? = null,
    public var Brand: String? = null,
    public var Quantity: Float? = null,
    public var Units: String? = null,
    public var currentPrice: Float? = null,
    public var currentOffer: Float? = null,
    public var isOffer: Boolean? = null
)
