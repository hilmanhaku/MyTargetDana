package com.example.mytargetdana.utils

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class AccountManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("registered_accounts", Context.MODE_PRIVATE)

    data class Account(
        val uid: String,
        val username: String,
        val email: String,
        val password: String,
        val displayName: String
    )

    fun getDeterministicUid(username: String): String {
        val clean = username.lowercase().replace(Regex("[^a-z0-9]"), "_")
        return "user_$clean"
    }

    fun saveAccount(username: String, email: String, password: String, displayName: String): String {
        val uid = getDeterministicUid(username)
        val accounts = getAllAccounts().toMutableList()
        accounts.removeAll { it.username.equals(username, true) || it.email.equals(email, true) }
        accounts.add(Account(uid, username, email, password, displayName))

        val jsonArray = JSONArray()
        for (acc in accounts) {
            val obj = JSONObject().apply {
                put("uid", acc.uid)
                put("username", acc.username)
                put("email", acc.email)
                put("password", acc.password)
                put("displayName", acc.displayName)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("accounts_list", jsonArray.toString()).apply()
        return uid
    }

    fun getAllAccounts(): List<Account> {
        val jsonStr = prefs.getString("accounts_list", "[]") ?: "[]"
        val list = mutableListOf<Account>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Account(
                        uid = obj.getString("uid"),
                        username = obj.getString("username"),
                        email = obj.getString("email"),
                        password = obj.getString("password"),
                        displayName = obj.getString("displayName")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun validateLogin(identifier: String, password: String): Account? {
        val accounts = getAllAccounts()
        return accounts.find {
            (it.username.equals(identifier, true) || it.email.equals(identifier, true)) && it.password == password
        }
    }
}
