package com.mkm.myphonelistpro.utils

import com.mkm.myphonelistpro.data.Contact

object VcfUtils {

    // ✅ Parse .vcf text into list of contacts
    fun parseContactsFromVcf(vcfText: String): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val cards = vcfText.split("END:VCARD")

        for (card in cards) {
            val lines = card.lines()
            var name: String? = null
            var number: String? = null
            var email: String = ""

            for (line in lines) {
                when {
                    line.startsWith("FN:") -> name = line.substringAfter("FN:")
                    line.startsWith("TEL:") -> number = line.substringAfter("TEL:")
                    line.startsWith("EMAIL:") -> email = line.substringAfter("EMAIL:")
                }
            }

            if (!name.isNullOrBlank() && !number.isNullOrBlank()) {
                contacts.add(Contact(name = name.trim(), number = number.trim(), email = email))
            }
        }
        return contacts
    }

    // ✅ Generate .vcf from contact list
    fun generateVcf(contacts: List<Contact>): String {
        val builder = StringBuilder()
        for (contact in contacts) {
            builder.appendLine("BEGIN:VCARD")
            builder.appendLine("VERSION:3.0")
            builder.appendLine("FN:${contact.name}")
            builder.appendLine("TEL:${contact.number}")
            contact.email?.let { builder.appendLine("EMAIL:$it") }
            builder.appendLine("END:VCARD")
        }
        return builder.toString()
    }
}
