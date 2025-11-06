package com.example.pert5_post_003

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pert5_post_003.databinding.ActivityMainBinding
import com.example.pert5_post_003.databinding.DialogAddPostBinding

class MainActivity : AppCompatActivity(), FeedAdapter.OnPostActionListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var feedAdapter: FeedAdapter

    private val stories = mutableListOf<Story>()
    private val posts = mutableListOf<Post>()

    private val defaultAvatars = listOf(
        R.drawable.x,
        R.drawable.dragonboy,
        R.drawable.e_soul,
        R.drawable.ghostblade,
        R.drawable.nice,
        R.drawable.linling
    )

    private val userProfileMap = mutableMapOf<String, Int>()

    private fun pickRandomAvatar(): Int = defaultAvatars.random()

    private var tempImageUri: Uri? = null
    private lateinit var dialogBinding: DialogAddPostBinding
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            tempImageUri = uri
            dialogBinding.ivPreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileMap["Hero X"] = R.drawable.x
        userProfileMap["Hero E-Soul"] = R.drawable.e_soul
        userProfileMap["Hero Dragon Boy"] = R.drawable.dragonboy
        userProfileMap["Hero Ghost Blade"] = R.drawable.ghostblade
        userProfileMap["Hero Nice"] = R.drawable.nice
        userProfileMap["Hero LinLing"] = R.drawable.linling

        stories.addAll(
            listOf(
                Story("Hero X", userProfileMap["Hero X"]!!),
                Story("Hero E-Soul", userProfileMap["Hero E-Soul"]!!),
                Story("Hero Dragon Boy", userProfileMap["Hero Dragon Boy"]!!),
                Story("Hero Ghost Blade", userProfileMap["Hero Ghost Blade"]!!),
                Story("Hero Nice", userProfileMap["Hero Nice"]!!),
                Story("Piyot", userProfileMap["Piyot"]!!)
            )
        )

        posts.addAll(
            listOf(
                Post("Hero X", userProfileMap["Hero X"]!!, R.drawable.pem1, caption = "To be Hero X"),
                Post("Hero E-Soul", userProfileMap["Hero E-Soul"]!!, R.drawable.pem2, caption = "To be Hero E-Soul"),
                Post("Hero Dragon Boy", userProfileMap["Hero Dragon Boy"]!!, R.drawable.pem3, caption = "To be Hero Dragon Boy"),
                Post("Hero Ghost Blade", userProfileMap["Hero Ghost Blade"]!!, R.drawable.pem4, caption = "To be Hero Ghost Blade"),
                Post("Hero Nice", userProfileMap["Hero Nice"]!!, R.drawable.pem5, caption = "To be Hero Nice")
            )
        )

        storyAdapter = StoryAdapter(stories)
        feedAdapter = FeedAdapter(posts, this) // 🔹 kirim listener

        binding.rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.adapter = storyAdapter

        binding.rvFeed.layoutManager = LinearLayoutManager(this)
        binding.rvFeed.adapter = feedAdapter

        binding.fabAdd.setOnClickListener { showAddPostDialog() }
    }

    private fun showAddPostDialog(editPosition: Int? = null) {
        dialogBinding = DialogAddPostBinding.inflate(layoutInflater)
        tempImageUri = null
        dialogBinding.ivPreview.setImageDrawable(null)

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (editPosition == null) "Tambah Postingan" else "Edit Postingan")
            .setView(dialogBinding.root)
            .setPositiveButton(if (editPosition == null) "Tambah" else "Simpan") { d, _ ->
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {
                    val profileImage = userProfileMap.getOrPut(username) { pickRandomAvatar() }

                    if (editPosition == null) {
                        val newPost = Post(username, profileImage, R.drawable.ic_launcher_background, tempImageUri, caption)
                        posts.add(0, newPost)
                        feedAdapter.notifyItemInserted(0)
                        if (stories.none { it.name == username }) {
                            stories.add(Story(username, profileImage))
                            storyAdapter.notifyItemInserted(stories.size - 1)
                        }
                    } else {
                        val post = posts[editPosition]
                        post.username = username
                        post.caption = caption
                        post.postImageUri = tempImageUri
                        feedAdapter.notifyItemChanged(editPosition)
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        editPosition?.let {
            val post = posts[it]
            dialogBinding.etUsername.setText(post.username)
            dialogBinding.etCaption.setText(post.caption)
            post.postImageUri?.let { uri -> dialogBinding.ivPreview.setImageURI(uri) }
        }

        dialog.show()
        dialogBinding.btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    override fun onEditPost(position: Int) {
        showAddPostDialog(position)
    }

    override fun onDeletePost(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Postingan")
            .setMessage("Yakin ingin menghapus postingan ini?")
            .setPositiveButton("Hapus") { d, _ ->
                posts.removeAt(position)
                feedAdapter.notifyItemRemoved(position)
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }
}