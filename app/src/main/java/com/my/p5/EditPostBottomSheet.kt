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
import com.my.p5.databinding.BottomsheetEditPostBinding

class EditPostBottomSheet : BottomSheetDialogFragment() {

    private lateinit var binding: BottomsheetEditPostBinding
    private var selectedImageUri: Uri? = null

    private var postId: Int = 0
    private var username: String? = null
    private var caption: String? = null
    private var imageUri: String? = null

    private var listener: OnPostUpdatedListener? = null

    interface OnPostUpdatedListener {
        fun onPostUpdated(id: Int, newUsername: String, newCaption: String, newImageUri: String)
    }

    companion object {
        fun newInstance(id: Int, username: String, caption: String, imageUri: String): EditPostBottomSheet {
            val fragment = EditPostBottomSheet()
            val args = Bundle()
            args.putInt("id", id)
            args.putString("username", username)
            args.putString("caption", caption)
            args.putString("imageUri", imageUri)
            fragment.arguments = args
            return fragment
        }

        private const val REQUEST_CODE_PICK_IMAGE = 2001
    }

    fun setOnPostUpdatedListener(listener: OnPostUpdatedListener) {
        this.listener = listener
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            postId = it.getInt("id")
            username = it.getString("username")
            caption = it.getString("caption")
            imageUri = it.getString("imageUri")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = BottomsheetEditPostBinding.inflate(inflater, container, false)

        binding.etUsername.setText(username)
        binding.etCaption.setText(caption)
        if (!imageUri.isNullOrEmpty()) {
            binding.imgPreview.setImageURI(Uri.parse(imageUri))
        }

        binding.btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
            startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE)
        }

        binding.btnSave.setOnClickListener {
            val newUsername = binding.etUsername.text.toString()
            val newCaption = binding.etCaption.text.toString()
            val finalImageUri = selectedImageUri?.toString() ?: imageUri

            if (newUsername.isEmpty() || newCaption.isEmpty() || finalImageUri.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            listener?.onPostUpdated(postId, newUsername, newCaption, finalImageUri)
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
