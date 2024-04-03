package com.nitptl.c_lookdiskalgorithm

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fifo.FIFO
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var CLookButton: Button
    private lateinit var SJFButton: Button
    private lateinit var FIFOButton: Button
    private lateinit var DPbutton: Button
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var frameLayout: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        CLookButton = findViewById(R.id.CLookButton)
        SJFButton = findViewById(R.id.SJFButton)
        FIFOButton = findViewById(R.id.FIFOButton)
        DPbutton = findViewById(R.id.DPButton)
        bottomNavigationView = findViewById(R.id.nav_view)
        frameLayout = findViewById(R.id.frame_layout)

        CLookButton.setOnClickListener {
            startActivity(Intent(this@MainActivity, FrontPage::class.java))
        }

        SJFButton.setOnClickListener {
            startActivity(Intent(this@MainActivity, SJF::class.java))
        }

        DPbutton.setOnClickListener {
            startActivity(Intent(this@MainActivity, DiningPhilosopher::class.java))
        }
        FIFOButton.setOnClickListener {
            startActivity(Intent(this@MainActivity, FIFO::class.java))
        }

        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    // No need to do anything as we are already in MainActivity
                    true
                }
                R.id.nav_Team -> {
                    startActivity(Intent(this@MainActivity, Team_members::class.java))
                    true
                }
                else -> false
            }
        }
    }
}
