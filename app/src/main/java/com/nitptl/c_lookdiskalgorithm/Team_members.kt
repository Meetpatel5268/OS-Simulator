package com.nitptl.c_lookdiskalgorithm

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Team_members : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        enableEdgeToEdge()
        setContentView(R.layout.team_members)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.Team)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.team_members)

        // Finding views for each teammate
        val imageTeammate1 = findViewById<ImageView>(R.id.image_teammate1)
        val textTeammateName1 = findViewById<TextView>(R.id.text_teammate_name1)
        val layoutTeammate1 = findViewById<LinearLayout>(R.id.layout_teammate1)

        val imageTeammate2 = findViewById<ImageView>(R.id.image_teammate2)
        val textTeammateName2 = findViewById<TextView>(R.id.text_teammate_name2)
        val layoutTeammate2 = findViewById<LinearLayout>(R.id.layout_teammate2)

        val imageTeammate3 = findViewById<ImageView>(R.id.image_teammate3)
        val textTeammateName3 = findViewById<TextView>(R.id.text_teammate_name3)
        val layoutTeammate3 = findViewById<LinearLayout>(R.id.layout_teammate3)

        val imageTeammate4 = findViewById<ImageView>(R.id.image_teammate4)
        val textTeammateName4 = findViewById<TextView>(R.id.text_teammate_name4)
        val layoutTeammate4 = findViewById<LinearLayout>(R.id.layout_teammate4)

        val imageTeammate5 = findViewById<ImageView>(R.id.image_teammate5)
        val textTeammateName5 = findViewById<TextView>(R.id.text_teammate_name5)
        val layoutTeammate5 = findViewById<LinearLayout>(R.id.layout_teammate5)

        val imageTeammate6 = findViewById<ImageView>(R.id.image_teammate6)
        val textTeammateName6 = findViewById<TextView>(R.id.text_teammate_name6)
        val layoutTeammate6 = findViewById<LinearLayout>(R.id.layout_teammate6)
    }

    override fun onBackPressed() {

        startActivity(Intent(this@Team_members, MainActivity::class.java))
        super.onBackPressed()
    }
}