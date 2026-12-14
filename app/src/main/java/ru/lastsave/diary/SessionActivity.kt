package ru.lastsave.diary

import android.os.Bundle
import androidx.core.view.isVisible
import ru.lastsave.diary.databinding.ActivitySessionBinding

class SessionActivity : DiaryActivity<ActivitySessionBinding>(ActivitySessionBinding::inflate) {
    private var date = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val game = db.game(gameId) ?: return finish()
        binding.gameName.text = game.title
        binding.back.setOnClickListener { finish() }
        binding.remove.isVisible = sessionId != 0L
        if (sessionId != 0L) {
            val old = db.sessions(gameId).find { it.id == sessionId } ?: return finish()
            date = old.date
            binding.heading.setText(R.string.edit_session)
            if (savedInstanceState == null) {
                binding.place.setText(old.place)
                binding.result.setText(old.result)
                binding.plan.setText(old.plan)
            }
            binding.remove.setOnClickListener {
                confirm(getString(R.string.del_session)) {
                    db.deleteSession(sessionId)
                    finish()
                }
            }
        }
        binding.save.setOnClickListener {
            val place = binding.place.text.toString().trim()
            val result = binding.result.text.toString().trim()
            if (!Diary.validSession(place, result)) {
                required(if (place.isBlank()) binding.place else binding.result)
                return@setOnClickListener
            }
            db.saveSession(Session(sessionId, gameId, place, result,
                binding.plan.text.toString().trim(), date))
            finish()
        }
    }
}
