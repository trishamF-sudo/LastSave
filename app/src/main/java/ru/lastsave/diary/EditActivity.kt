package ru.lastsave.diary

import android.os.Bundle
import ru.lastsave.diary.databinding.ActivityEditBinding

class EditActivity : DiaryActivity<ActivityEditBinding>(ActivityEditBinding::inflate) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.back.setOnClickListener { finish() }
        if (gameId != 0L) {
            val game = db.game(gameId) ?: return finish()
            binding.heading.setText(R.string.edit_game)
            if (savedInstanceState == null) {
                binding.titleInput.setText(game.title)
                binding.world.setText(game.world)
                binding.partner.setText(game.partner)
                binding.status.setSelection(game.status)
            }
        }
        binding.save.setOnClickListener { saveGame() }
    }

    private fun saveGame() {
        val title = binding.titleInput.text.toString().trim()
        val world = binding.world.text.toString().trim()
        if (!Diary.validGame(title, world)) {
            required(if (title.isBlank()) binding.titleInput else binding.world)
            return
        }
        val id = db.saveGame(Game(gameId, title, world, binding.partner.text.toString().trim(),
            binding.status.selectedItemPosition, System.currentTimeMillis()))
        // После изменения возвращаемся в уже открытую карточку.
        if (gameId == 0L) open(DetailActivity::class.java, id)
        finish()
    }
}
