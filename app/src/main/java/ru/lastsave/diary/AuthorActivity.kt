package ru.lastsave.diary

import android.os.Bundle
import ru.lastsave.diary.databinding.ActivityAuthorBinding

class AuthorActivity : DiaryActivity<ActivityAuthorBinding>(ActivityAuthorBinding::inflate) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.back.setOnClickListener { finish() }
        binding.returnHome.setOnClickListener { finish() }
    }
}
