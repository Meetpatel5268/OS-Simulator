package com.example.fifo

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nitptl.c_lookdiskalgorithm.R

class FIFO : AppCompatActivity() {
    private lateinit var btnCalculate: Button
    private lateinit var etFrames: EditText
    private lateinit var etPageStream: EditText
    private lateinit var tvOutput: TextView
    private lateinit var DataContainer: LinearLayout
    private lateinit var OutputContainer: LinearLayout
    private lateinit var tableLayout: TableLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_fifo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnCalculate = findViewById<Button>(R.id.btnCalculate)
        etFrames = findViewById<EditText>(R.id.etFrames)
        etPageStream = findViewById<EditText>(R.id.etPageStream)
        tvOutput = findViewById<TextView>(R.id.tvOutput)
        DataContainer = findViewById<LinearLayout>(R.id.DataContainer)
        OutputContainer = findViewById<LinearLayout>(R.id.OutputContainer)
        tableLayout = findViewById<TableLayout>(R.id.tableLayout)

        btnCalculate.setOnClickListener {
            try {
                OutputContainer.visibility = View.VISIBLE
                DataContainer.visibility = View.INVISIBLE

                val frames = etFrames.text.toString().toInt()
                val pageStreamInput = etPageStream.text.toString()
                val incomingStream = pageStreamInput.split(" ").mapNotNull { it.toIntOrNull() }

                if (frames <= 0 || incomingStream.isEmpty()) {
                    tvOutput.text = "Invalid input. Please provide valid input."
                    return@setOnClickListener
                }

                val temp = IntArray(frames) { -1 }
                var pageFaultCount = 0
                val outputBuilder = StringBuilder()

                tableLayout.removeAllViews()

                val tableRowHeader = TableRow(this@FIFO)
                val layoutParams = TableRow.LayoutParams(
                    TableRow.LayoutParams.MATCH_PARENT,
                    TableRow.LayoutParams.WRAP_CONTENT
                )
                tableRowHeader.layoutParams = layoutParams

                val headerNextPage = TextView(this@FIFO)
                headerNextPage.text = "Next Page"
                headerNextPage.setPadding(10, 10, 10, 10)
                tableRowHeader.addView(headerNextPage)

                val headerFrames = TextView(this@FIFO)
                headerFrames.text = "Frames"
                headerFrames.setPadding(10, 10, 10, 10)
                tableRowHeader.addView(headerFrames)

                val headerHit = TextView(this@FIFO)
                headerHit.text = "Hit"
                headerHit.setPadding(10, 10, 10, 10)
                tableRowHeader.addView(headerHit)

                tableLayout.addView(tableRowHeader)

                for (m in incomingStream.indices) {
                    val tableRow = TableRow(this@FIFO)
                    tableRow.layoutParams = layoutParams
                    tableRow.background = resources.getDrawable(R.drawable.table_row_border)

                    val nextPage = TextView(this@FIFO)
                    nextPage.text = incomingStream[m].toString()
                    nextPage.setPadding(10, 10, 10, 10)
                    tableRow.addView(nextPage)

                    val frameInfo = StringBuilder()
                    var hit = false
                    for (n in temp.indices) {
                        frameInfo.append(if (temp[n] != -1) "${temp[n]}\t" else "-\t")
                        if (temp[n] == incomingStream[m]) {
                            hit = true
                        }
                    }

                    val framesTextView = TextView(this@FIFO)
                    framesTextView.text = frameInfo.toString()
                    framesTextView.setPadding(10, 10, 10, 10)
                    tableRow.addView(framesTextView)

                    val hitSymbol = TextView(this@FIFO)
                    hitSymbol.text = if (hit) "✔" else "❌"
                    hitSymbol.setPadding(10, 10, 10, 10)
                    tableRow.addView(hitSymbol)

                    tableLayout.addView(tableRow)

                    var s = 0
                    for (n in temp.indices) {
                        if (incomingStream[m] == temp[n]) {
                            s++
                            pageFaultCount--
                        }
                    }
                    pageFaultCount++
                    if ((pageFaultCount <= frames) && (s == 0)) {
                        temp[m] = incomingStream[m]
                    } else if (s == 0) {
                        temp[(pageFaultCount - 1) % frames] = incomingStream[m]
                    }
                }
                outputBuilder.append("\nTotal Page Faults:\t$pageFaultCount")
                tvOutput.text = outputBuilder.toString()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@FIFO, "An error occurred", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
