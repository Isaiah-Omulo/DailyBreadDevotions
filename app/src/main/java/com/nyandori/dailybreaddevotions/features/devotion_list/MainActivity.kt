package com.nyandori.dailybreaddevotions


import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity

import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.nyandori.dailybreaddevotions.databinding.ActivityMainBinding


class MainActivity : ComponentActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var devotionAdapter: DevotionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getDevotions()

    }
    fun getDevotions(){
        binding.progressBar.visibility = View.VISIBLE
        FirebaseFirestore.getInstance().collection("devotions")
             .get().addOnSuccessListener {

           val devotionList = it.toObjects(DevotionModel::class.java)
           setupDevotionRecyclerView(devotionList)
            }.addOnFailureListener{
                Toast.makeText(this, "It has failed", Toast.LENGTH_LONG).show()

            }
    }

    fun setupDevotionRecyclerView(devotionList: List<DevotionModel>){
        binding.progressBar.visibility = View.GONE
        devotionAdapter = DevotionAdapter(devotionList.reversed())
        binding.recyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false )

        binding.recyclerView.adapter = devotionAdapter

    }
}
