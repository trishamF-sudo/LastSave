package ru.lastsave.diary

import android.content.Intent
import android.os.Bundle
import androidx.core.view.isVisible
import ru.lastsave.diary.databinding.ActivityMainBinding

class MainActivity : DiaryActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.author.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        binding.library.setOnClickListener { open(LibraryActivity::class.java) }
        binding.add.setOnClickListener { open(EditActivity::class.java) }
    }

    // Данные могут измениться на соседнем экране.
    override fun onResume() {
        super.onResume()
        val games = db.games()
        val latest = games.firstOrNull()
        with(binding) {
            total.text = games.size.toString()
            playing.text = games.count { it.status == Diary.ACTIVE }.toString()
            completed.text = games.count { it.status == Diary.DONE }.toString()
            empty.isVisible = latest == null
            recentLabel.isVisible = latest != null
            recent.isVisible = latest != null
            if (latest != null) {
                val last = db.sessions(latest.id).firstOrNull()
                gameName.text = latest.title
                worldName.text = latest.world
                planLabel.isVisible = last != null
                plan.text = if (last == null) getString(R.string.no_session)
                    else last.plan.ifBlank { getString(R.string.no_plan) }
                recent.setOnClickListener { open(DetailActivity::class.java, latest.id) }
            }
        }
    }
}
