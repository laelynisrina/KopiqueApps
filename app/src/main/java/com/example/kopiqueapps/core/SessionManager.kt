package com.example.kopiqueapps.core

object SessionManager {

    private var isLoggedIn = false

    private var username: String = ""

    private var role: String = ""

    // =========================
    // LOGIN
    // =========================
    fun login(
        user: String,
        userRole: String
    ) {

        isLoggedIn = true
        username = user
        role = userRole
    }

    // =========================
    // LOGOUT
    // =========================
    fun logout() {

        isLoggedIn = false
        username = ""
        role = ""
    }

    // =========================
    // CEK LOGIN
    // =========================
    fun isUserLoggedIn(): Boolean {
        return isLoggedIn
    }

    // =========================
    // GET USERNAME
    // =========================
    fun getUsername(): String {
        return username
    }

    // =========================
    // GET ROLE
    // =========================
    fun getRole(): String {
        return role
    }

    // =========================
    // CEK ADMIN
    // =========================
    fun isAdmin(): Boolean {
        return role == "admin"
    }

    // =========================
    // CEK CUSTOMER
    // =========================
    fun isCustomer(): Boolean {
        return role == "customer"
    }
}