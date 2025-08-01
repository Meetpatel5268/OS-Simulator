package com.nitptl.c_lookdiskalgorithm

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.isDigitsOnly
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Scanner

class FrontPage : AppCompatActivity() {

    private lateinit var AppName : TextView
    private lateinit var ReqInputText : EditText
    private lateinit var Enterbutton : Button
    private lateinit var Requests : EditText
    private lateinit var SubmitButton : Button
    private lateinit var RequestsContainer : LinearLayout
    private lateinit var HeadPosition : EditText
    private lateinit var ResultContainer : LinearLayout
    private lateinit var ResultText : TextView
    private lateinit var NumberReqContainer : LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_front_page)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        AppName = findViewById(R.id.AppName)
        ReqInputText = findViewById(R.id.ReqInputText)
        NumberReqContainer = findViewById(R.id.NumberReqContainer)
        Enterbutton = findViewById(R.id.Enterbutton)
        RequestsContainer = findViewById(R.id.RequestsContainer)

        Enterbutton.setOnClickListener {


            if(!ReqInputText.text.toString().isEmpty() && ReqInputText.text.toString().isDigitsOnly()){
                RequestsContainer.visibility = View.VISIBLE
            }
            else{
                Toast.makeText(this@FrontPage , "Please enter Number" , Toast.LENGTH_SHORT).show()
            }
        }

        Requests = findViewById(R.id.Requests)
        SubmitButton = findViewById(R.id.SubmitButton)
        HeadPosition = findViewById(R.id.HeadPosition)
        ResultText = findViewById(R.id.ResultText)
        ResultContainer = findViewById(R.id.ResultContainer)

        SubmitButton.setOnClickListener {
            
            if(!Requests.text.toString().isEmpty() && !HeadPosition.text.toString().isEmpty() && HeadPosition.text.toString().isDigitsOnly()){
                ResultContainer.visibility = View.VISIBLE
                RequestsContainer.visibility = View.INVISIBLE
                NumberReqContainer.visibility = View.INVISIBLE

                val requestsInput = Requests.text.toString()
                val size = ReqInputText.text.toString().toInt()
                val initialHead = HeadPosition.text.toString().toInt()
                val requests = IntArray(size)
                val scanner = Scanner(requestsInput)
                for (i in 0 until size) {
                    requests[i] = scanner.nextInt()
                }

                val result = CLOOK(requests, initialHead)
                ResultText.text = result
            }
            else{
                Toast.makeText(this@FrontPage , "Please enter Number" , Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun CLOOK(arr: IntArray, initialHead: Int):String {
        var seekCount = 0
        var distance: Int
        var head = initialHead

        val left = mutableListOf<Int>()
        val right = mutableListOf<Int>()
        val seekSequence = mutableListOf<Int>()

        for (element in arr) {
            if (element < head) {
                left.add(element)
            } else if (element > head) {
                right.add(element)
            }
        }

        left.sort()
        right.sort()

        for (i in right.indices) {
            val curTrack = right[i]
            seekSequence.add(curTrack)
            distance = Math.abs(curTrack - head)
            seekCount += distance
            head = curTrack
        }

        seekCount += Math.abs(head - left[0])
        head = left[0]

        for (i in left.indices) {
            val curTrack = left[i]
            seekSequence.add(curTrack)
            distance = Math.abs(curTrack - head)
            seekCount += distance
            head = curTrack
        }

        val stringBuilder = StringBuilder()
        stringBuilder.append("Total number of seek operations = $seekCount\n")
        stringBuilder.append("Seek Sequence is:\n")
        for (element in seekSequence) {
            stringBuilder.append("$element\n")
        }

        return stringBuilder.toString()

    }
}