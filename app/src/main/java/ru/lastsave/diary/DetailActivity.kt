package ru.lastsave.diary

import android.os.Bundle
import ru.lastsave.diary.databinding.ActivityDetailBinding
import ru.lastsave.diary.databinding.ItemSessionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : DiaryActivity<ActivityDetailBinding>(ActivityDetailBinding::inflate) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.back.setOnClickListener { finish() }
        binding.edit.setOnClickListener { open(EditActivity::class.java, gameId) }
        binding.add.setOnClickListener { open(SessionActivity::class.java, gameId) }
        binding.remove.setOnClickListener {
            confirm(getString(R.string.del_game, binding.world.text)) {
                db.deleteGame(gameId)
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val game = db.game(gameId) ?: return finish()
        val history = db.sessions(gameId)
        val format = SimpleDateFormat(getString(R.string.date_format), Locale.getDefault())
        with(binding) {
            gameName.text = game.title
            world.text = game.world
            partner.text = if (game.partner.isBlank()) getString(R.string.solo)
                else getString(R.string.player, game.partner)
            status.showStatus(game.status)
            hint.setText(if (history.isEmpty()) R.string.no_session else R.string.hint_session)
            sessions.removeAllViews()
            for (record in history) {
                val item = ItemSessionBinding.inflate(layoutInflater, sessions, false)
                item.date.text = format.format(Date(record.date))
                item.place.text = record.place
                item.result.text = record.result
                item.plan.text = record.plan.ifBlank { getString(R.string.no_plan) }
                item.root.setOnClickListener { open(SessionActivity::class.java, gameId, record.id) }
                sessions.addView(item.root)
            }
        }
    }
}
