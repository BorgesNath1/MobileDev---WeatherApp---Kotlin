package com.example.weatherapp.db.fb

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull

class FBDatabase {

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    val user: Flow<FBUser>
        get() {
            if (auth.currentUser == null) return emptyFlow()
            return db.collection("users")
                .document(auth.currentUser!!.uid)
                .snapshots().mapNotNull { it.toObject(FBUser::class.java) } // CORREÇÃO DE NULLPOINTER ALTERANDO - it.toObject()!! para recurso específico
        }

    val cities: Flow<List<FBCity>>
        get() {
            if (auth.currentUser == null) return emptyFlow()
            return db.collection("users")
                .document(auth.currentUser!!.uid)
                .collection("cities")
                .snapshots().map { snapshot ->
                    snapshot.toObjects(FBCity::class.java).filter { !it.name.isNullOrBlank() } // CORREÇÃO DE NULLPOINTER ALTERANDO - adicionado .filter para notnull
                }
        }

    fun register (user: FBUser) {
        if (auth.currentUser == null) throw RuntimeException("User não Loggado")
        val uid = auth.currentUser!!.uid
        db.collection("users").document(uid+"").set(user);
    }

    fun add(city: FBCity){
        if (auth.currentUser == null || city.name == null) throw RuntimeException("Operação não permitida")
        val uid = auth.currentUser!!.uid
        db.collection("users").document(uid).collection("cities").document(city.name+"").set(city)
    }

    fun remove(city: FBCity){
        if (auth.currentUser == null || city.name == null) throw RuntimeException("Operação não permitida")
        val uid = auth.currentUser!!.uid
        db.collection("users").document(uid).collection("cities").document(city.name+"").delete()
    }

    fun update(city: FBCity) {
        if (auth.currentUser == null || city.name == null) throw RuntimeException("Not logged in!") // modificado para igualar add() e remove()
        val uid = auth.currentUser!!.uid
        val changes = mapOf("lat" to city.lat, "lng" to city.lng,
            "monitored" to city.monitored )
        db.collection("users").document(uid)
            .collection("cities").document(city.name!!).update(changes)
    }

}

