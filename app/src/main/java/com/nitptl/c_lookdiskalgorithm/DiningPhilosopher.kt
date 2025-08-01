package com.nitptl.c_lookdiskalgorithm

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.Semaphore
import kotlin.random.Random

class DiningPhilosopher : AppCompatActivity() {

    private val N = 5

    private val handler = Handler(Looper.getMainLooper())
    private var isSimulationRunning = false
    private lateinit var philosophers: Array<Philosopher>
    private val forks = Array(N) { Semaphore(1) }
    private val mutex = Semaphore(1)

    private lateinit var logContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dining_philosopher)

        val btnStart = findViewById<Button>(R.id.btnStart)
        btnStart.setOnClickListener {
            isSimulationRunning = true
            simulateDiningPhilosophers()
        }

        val btnStop = findViewById<Button>(R.id.btnStop)
        btnStop.setOnClickListener {
            isSimulationRunning = false
        }

        logContainer = findViewById(R.id.logContainer)

        philosophers = Array(5) { Philosopher(it) }
    }

    private fun simulateDiningPhilosophers() {
        for (philosopher in philosophers) {
            Thread(philosopher).start()
        }
    }

    inner class Philosopher(private val id: Int) : Runnable {

        override fun run() {
            while (isSimulationRunning) {
                think()
                if (!isSimulationRunning) break
                takeForks()
                if (!isSimulationRunning) break
                eat()
                putForks()
            }
        }

        private fun think() {
            updateUI(id, State.THINKING)
            addLog("Philosopher ${id + 1}", "Thinking")
            val random = Random.nextLong(1000L , 5000L)
            Thread.sleep(random) // Simulating thinking time
        }

        private fun takeForks() {
            mutex.acquire()
            updateUI(id, State.HUNGRY)
            addLog("Philosopher ${id + 1}", "Hungry")
            test(id)
            mutex.release()
            forks[id].acquire()
            forks[(id + 1) % 5].acquire()
        }

        private fun eat() {
            updateUI(id, State.EATING)
            addLog("Philosopher ${id + 1}", "Eating")
            val random = Random.nextLong(1000L , 5000L)
            Thread.sleep(random) // Simulating eating time
        }

        private fun putForks() {
            forks[id].release()
            forks[(id + 1) % 5].release()
            updateUI(id, State.THINKING)
            addLog("Philosopher ${id + 1}", "Finished Eating")
            test((id + 4) % N)
            test((id + 1) % N)
            mutex.release()
        }

        private fun test(philosopherId: Int) {
            if (state[philosopherId] == State.HUNGRY &&
                state[(philosopherId + 4) % 5] != State.EATING &&
                state[(philosopherId + 1) % 5] != State.EATING) {
                state[philosopherId] = State.EATING
                updateUI(philosopherId, State.EATING) // Update UI to reflect the state change
                forks[philosopherId].release() // Release the fork to let the philosopher eat
            }
        }

        private fun updateUI(philosopherId: Int, state: State) {
            handler.post {
                val ivPhilosopher: ImageView = findViewById(resources.getIdentifier("ivPhilosopher${philosopherId + 1}", "id", packageName))
                val tvPhilosopher: TextView = findViewById(resources.getIdentifier("tvPhilosopher${philosopherId + 1}", "id", packageName))
                when (state) {
                    State.THINKING -> {
                        ivPhilosopher.setImageResource(R.drawable.ic_thinking)
                        tvPhilosopher.text = "Philosopher ${philosopherId + 1} is Thinking"
                    }
                    State.HUNGRY -> {
                        ivPhilosopher.setImageResource(R.drawable.ic_hungry)
                        tvPhilosopher.text = "Philosopher ${philosopherId + 1} is Hungry"
                    }
                    State.EATING -> {
                        ivPhilosopher.setImageResource(R.drawable.ic_eating)
                        tvPhilosopher.text = "Philosopher ${philosopherId + 1} is Eating"
                    }
                }
            }
        }

        private fun addLog(philosopher: String, action: String) {
            handler.post {
                val logRow = LinearLayout(this@DiningPhilosopher)
                logRow.orientation = LinearLayout.HORIZONTAL
                val layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                layoutParams.setMargins(0, 5, 0, 5)
                logRow.layoutParams = layoutParams

                val philosopherTextView = TextView(this@DiningPhilosopher)
                philosopherTextView.text = philosopher
                philosopherTextView.setTextColor(Color.BLACK)
                philosopherTextView.setBackgroundResource(R.drawable.cell_shape)
                philosopherTextView.setPadding(20, 10, 20, 10)
                val philosopherParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1.0f
                )
                philosopherTextView.layoutParams = philosopherParams

                val actionTextView = TextView(this@DiningPhilosopher)
                actionTextView.text = action
                actionTextView.setTextColor(Color.BLACK)
                actionTextView.setBackgroundResource(R.drawable.cell_shape)
                actionTextView.setPadding(20, 10, 20, 10)
                val actionParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1.0f
                )
                actionTextView.layoutParams = actionParams

                logRow.addView(philosopherTextView)
                logRow.addView(actionTextView)

                logContainer.addView(logRow)
            }
        }
    }

    enum class State {
        THINKING, HUNGRY, EATING
    }

    private val state = Array(5) { State.THINKING }
}
