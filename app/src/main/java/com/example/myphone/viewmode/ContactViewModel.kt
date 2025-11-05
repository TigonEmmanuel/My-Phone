package com.example.myphone.viewmodel

import android.app.Application
import android.provider.ContactsContract
import androidx.lifecycle.AndroidViewModel
import com.example.myphone.data.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

    init {
        loadContactsFromPhone()
    }

    private fun loadContactsFromPhone() {
        val phoneContacts = mutableListOf<Contact>()
        val context = getApplication<Application>().applicationContext

        val contentResolver = context.contentResolver
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
            val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            // Note: In a real app, you might also load a photo URI from ContactsContract

            while (it.moveToNext()) {
                val id = it.getLong(idIndex).toString()
                val name = it.getString(nameIndex)
                val number = it.getString(numberIndex)

                phoneContacts.add(Contact(id = id, name = name, phoneNumber = number))
            }
        }
        _contacts.value = phoneContacts
    }

    // ✅ FIXED: The function signature now matches the call from the UI
    fun addContact(name: String, phone: String, email: String?, photoUri: String?) {
        val newId = System.currentTimeMillis().toString()
        val newContact = Contact(
            id = newId,
            name = name,
            phoneNumber = phone,
            email = email,
            photoUri = photoUri // The new photo URI is now included when creating the contact
        )
        // Add the newly created contact to the beginning of the list
        _contacts.value = listOf(newContact) + _contacts.value
    }
}
