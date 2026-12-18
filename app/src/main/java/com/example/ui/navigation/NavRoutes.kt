package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object RouteBeranda

@Serializable
object RouteJelajah

@Serializable
object RouteTersimpan

@Serializable
data class RouteDetail(val articleId: String)

@Serializable
data class RouteWebReader(val url: String, val sourceTitle: String)
