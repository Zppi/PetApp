package com.example.api.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class PetKind(val path: String, val label: String){
    DOG("dogs", "Perro"),
    CAT("cats", "Gato")
}