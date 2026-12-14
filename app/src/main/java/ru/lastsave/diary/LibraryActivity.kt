package ru.lastsave.diary

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import ru.lastsave.diary.databinding.ActivityLibraryBinding
import ru.lastsave.diary.databinding.ItemGameBinding

class LibraryActivity : DiaryActivity<ActivityLibraryBinding>(ActivityLibraryBinding::inflate) {
    private var allGames = emptyList<Game>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.back.setOnClickListener { finish() }
        binding.add.setOnClickListener { open(EditActivity::class.java) }
        binding.search.doAfterTextChanged { display() }
        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) = display()
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        binding.filter.onItemSelectedListener = listener
        binding.sort.onItemSelectedListener = listener
    }

    override fun onResume() {
        super.onResume()
        allGames = db.games()
        display()
    }

    private fun display() = with(binding) {
        // В списке фильтров перед статусами есть пункт «Все статусы».
        val found = Diary.select(allGames, search.text.toString(),
            filter.selectedItemPosition - 1, sort.selectedItemPosition == 1)
        empty.isVisible = found.isEmpty()
        games.removeAllViews()
        for (game in found) {
            val item = ItemGameBinding.inflate(layoutInflater, games, false)
            item.title.text = game.title
            item.world.text = game.world
            item.status.showStatus(game.status)
            item.root.setOnClickListener { open(DetailActivity::class.java, game.id) }
            games.addView(item.root)
        }
    }
}
