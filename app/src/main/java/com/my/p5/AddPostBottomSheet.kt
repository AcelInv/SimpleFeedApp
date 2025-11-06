package com.my.p5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.my.p5.databinding.BottomsheetAddPostBinding

class AddPostBottomSheet : BottomSheetDialogFragment() {

    private lateinit var binding: BottomsheetAddPostBinding
    private var selectedImageUri: Uri? = null

    private var listener: OnPostAddedListener? = null

    interface OnPostAddedListener {
        fun onPostAdded(username: String, caption: String, imageUri: String)
    }

    companion object {
        private const val REQUEST_CODE_PICK_IMAGE = 1001
    }

    fun setOnPostAddedListener(listener: OnPostAddedListener) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = BottomsheetAddPostBinding.inflate(inflater, container, false)

        // Pilih gambar dari galeri
        binding.btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
            startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE)
        }

        // Tombol simpan postingan
        binding.btnSave.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val caption = binding.etCaption.text.toString().trim()
            val imageUri = selectedImageUri?.toString()

            if (username.isEmpty() || caption.isEmpty() || imageUri.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Kirim data ke MainActivity
            listener?.onPostAdded(username, caption, imageUri)
            dismiss()
        }

        return binding.root
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            binding.imgPreview.setImageURI(selectedImageUri)
        }
    }
}
