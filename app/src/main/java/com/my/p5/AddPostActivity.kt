package com.my.p5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.my.p5.databinding.ActivityAddPostBinding

class AddPostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPostBinding
    private var selectedImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ganti judul agar sesuai konteks
        binding.tvTitle.text = "Tambah Postingan"

        // Tombol pilih gambar dari galeri
        binding.btnTambahGambar.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, 101)
        }

        // Tombol simpan postingan
        binding.btnSimpan.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val caption = binding.etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Kirim hasil ke MainActivity
            val resultIntent = Intent()
            resultIntent.putExtra("username", username)
            resultIntent.putExtra("caption", caption)
            resultIntent.putExtra("imageUri", selectedImageUri.toString())
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    // Ambil gambar dari galeri
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            binding.imgPreview.setImageURI(selectedImageUri)
        }
    }
}
