package ru.lastsave.diary

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding

// Общие действия шести экранов. У каждого экрана свой тип ViewBinding.
abstract class DiaryActivity<B : ViewBinding>(private val inflate: (LayoutInflater) -> B) : Activity() {
    private var _binding: B? = null
    protected val binding: B get() = checkNotNull(_binding)
    protected lateinit var db: DiaryDb
    protected val gameId get() = intent.getLongExtra(GAME_ID, 0)
    protected val sessionId get() = intent.getLongExtra(SESSION_ID, 0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = inflate(layoutInflater)
        db = DiaryDb(applicationContext)
        setContentView(binding.root)
        // Оставляем место под системные панели и клавиатуру.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    protected fun open(screen: Class<out Activity>, game: Long = 0, session: Long = 0) {
        startActivity(Intent(this, screen).putExtra(GAME_ID, game).putExtra(SESSION_ID, session))
    }

    protected fun TextView.showStatus(index: Int) {
        text = resources.getStringArray(R.array.statuses)[index]
        setTextColor(getColor(when (index) {
            Diary.ACTIVE -> R.color.violet
            Diary.PAUSED -> R.color.amber
            else -> R.color.green
        }))
    }

    protected fun required(field: EditText) {
        field.error = getString(R.string.needed)
        field.requestFocus()
    }

    protected fun confirm(message: String, onDelete: () -> Unit) {
        AlertDialog.Builder(this).setMessage(message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.remove) { _, _ -> onDelete() }
            .show()
    }

    override fun onDestroy() {
        db.close()
        _binding = null
        super.onDestroy()
    }

    companion object {
        const val GAME_ID = "gameId"
        const val SESSION_ID = "sessionId"
    }
}
