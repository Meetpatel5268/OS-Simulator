package com.nitptl.c_lookdiskalgorithm

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.isDigitsOnly
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SJF : AppCompatActivity() {

    private lateinit var ArrivalTime: EditText
    private lateinit var burstTime: EditText
    private lateinit var AddButton: Button
    private lateinit var inputdataTable : TableLayout
    private lateinit var CalculateButton: Button
    private lateinit var dataContainer: LinearLayout
    private lateinit var ResultContainer: LinearLayout
    private lateinit var scrollView: HorizontalScrollView
    private lateinit var outputTable: TableLayout
    private lateinit var ganttChartContainer : LinearLayout

    private val processes = mutableListOf<Process>()

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sjf)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        ArrivalTime = findViewById(R.id.ArrivalTime)
        burstTime = findViewById(R.id.burstTime)
        AddButton = findViewById(R.id.AddButton)
        inputdataTable = findViewById(R.id.inputdataTable)
        CalculateButton = findViewById(R.id.CalculateButton)
        dataContainer = findViewById(R.id.DataContainer)
        scrollView = findViewById(R.id.HorizontalScrollView)
        outputTable = findViewById(R.id.outputTable)
        ResultContainer = findViewById(R.id.ResultContainer)
        ganttChartContainer = findViewById(R.id.ganttChartContainer)

        AddButton.setOnClickListener() {
            if (!(ArrivalTime.text.toString().isEmpty()) && ArrivalTime.text.toString().isDigitsOnly()) {
                val arrivalTimeValue = ArrivalTime.text.toString().toInt()
                if (!burstTime.text.toString().isEmpty() && burstTime.text.toString().isDigitsOnly()) {
                    val burstTimeValue = burstTime.text.toString().toInt()
                    val process = Process("P${processes.size + 1}", arrivalTimeValue, burstTimeValue)
                    processes.add(process)

                    // Add row to the table
                    val newRow = TableRow(this@SJF)
                    val params = TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT,
                        TableLayout.LayoutParams.WRAP_CONTENT
                    )
                    newRow.layoutParams = params

                    val nameTextView = createTableCell(process.name)
                    val arrivalTimeTextView = createTableCell(arrivalTimeValue.toString())
                    val burstTimeTextView = createTableCell(burstTimeValue.toString())

                    newRow.addView(nameTextView)
                    newRow.addView(arrivalTimeTextView)
                    newRow.addView(burstTimeTextView)

                    inputdataTable.addView(newRow)

                } else {
                    Toast.makeText(this@SJF, "Please Enter Burst Time", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this@SJF, "Please Enter Arrival Time", Toast.LENGTH_SHORT).show()
            }

            ArrivalTime.text.clear()
            burstTime.text.clear()
        }


        CalculateButton.setOnClickListener() {
            ResultContainer.visibility = View.VISIBLE
            dataContainer.visibility = View.INVISIBLE
            outputTable.removeAllViews()

            val result = shortestJobFirst(processes)

            // Add header row
            val headerRow = TableRow(this)
            val headerParams = TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,
                TableRow.LayoutParams.WRAP_CONTENT
            )
            headerRow.layoutParams = headerParams

            arrayOf(
                "Process Name",
                "Arrival Time",
                "Burst Time",
                "Waiting Time",
                "Turnaround Time",
                "Completion Time"
            ).forEach { text ->
                headerRow.addView(createTableCell(text))
            }
            outputTable.addView(headerRow)

            // Add data rows
            for ((index, process) in processes.withIndex()) {
                val dataRow = TableRow(this)
                val dataParams = TableRow.LayoutParams(
                    TableRow.LayoutParams.MATCH_PARENT,
                    TableRow.LayoutParams.WRAP_CONTENT
                )
                dataRow.layoutParams = dataParams

                val waiting = result.waitingTime[index]
                val turnaround = result.turnaroundTime[index]
                val completion = result.completionTime[index] // Retrieve completion time from the result

                arrayOf(
                    process.name,
                    process.arrivalTime.toString(),
                    process.burstTime.toString(),
                    waiting.toString(),
                    turnaround.toString(),
                    completion.toString()
                ).forEach { text ->
                    dataRow.addView(createTableCell(text))
                }

                outputTable.addView(dataRow)
            }

            scrollView.visibility = View.VISIBLE

            // Display average waiting time and average turnaround time
            val avgWaitingTimeText = TextView(this)
            avgWaitingTimeText.text = "Average Waiting Time: ${String.format("%.2f", result.avgWaitingTime)}"
            ResultContainer.addView(avgWaitingTimeText)

            val avgTurnaroundTimeText = TextView(this)
            avgTurnaroundTimeText.text = "Average Turnaround Time: ${String.format("%.2f", result.avgTurnaroundTime)}"
            ResultContainer.addView(avgTurnaroundTimeText)
        }
    }

    // Function to create a table cell (TextView)
    private fun createTableCell(text: String): TextView {
        val cell = TextView(this)
        cell.text = text
        cell.setPadding(8, 8, 8, 8)
        return cell
    }

    data class Process(val name: String, val arrivalTime: Int, val burstTime: Int){
        val finishTime: Int get() = arrivalTime + burstTime
        val duration: Int get() = burstTime
    }


    data class SJFResult(val waitingTime: List<Int>, val turnaroundTime: List<Int>, val avgWaitingTime: Double, val avgTurnaroundTime: Double, val completionTime: List<Int>)



    fun shortestJobFirst(processes: List<Process>): SJFResult {
        val n = processes.size
        var st = 0
        var tot = 0
        var avgwt = 0f
        var avgta = 0f

        val pid = IntArray(n)
        val at = IntArray(n)
        val bt = IntArray(n)
        val ct = IntArray(n)
        val ta = IntArray(n)
        val wt = IntArray(n)
        val f = IntArray(n)

        for (i in processes.indices) {
            pid[i] = i + 1
            at[i] = processes[i].arrivalTime
            bt[i] = processes[i].burstTime
            f[i] = 0
        }

        while (true) {
            var c = n
            var min = Int.MAX_VALUE

            if (tot == n)
                break

            for (i in 0 until n) {
                if (at[i] <= st && f[i] == 0 && bt[i] < min) {
                    min = bt[i]
                    c = i
                }
            }

            if (c == n)
                st++
            else {
                ct[c] = st + bt[c]
                st += bt[c]
                ta[c] = ct[c] - at[c]
                wt[c] = ta[c] - bt[c]
                f[c] = 1
                tot++
            }
        }

        val waitingTimeList = wt.toList()
        val turnaroundTimeList = ta.toList()

        for (i in 0 until n) {
            avgwt += wt[i]
            avgta += ta[i]
        }

        val avgWaitingTime = avgwt / n
        val avgTurnaroundTime = avgta / n

        val completion = IntArray(n)
        for (i in 0 until n) {
            completion[i] = processes[i].arrivalTime + wt[i] + bt[i]
        }

        return SJFResult(waitingTimeList, turnaroundTimeList, avgWaitingTime.toDouble(), avgTurnaroundTime.toDouble(), completion.toList())
    }

}