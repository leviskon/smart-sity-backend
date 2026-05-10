package ru.smart.common.identity

import ru.smart.common.DictionaryItem

enum class UserGroupEnum(private val localeCode: String) : DictionaryItem {

    ADMIN("group.admin"),
    USER( "group.user"),
    DASHBOARD("group.dashboard"),
    CLIENT("group.client"),
    GUEST("group.guest"),
    SYSTEM("group.system");

    override val dictName = name
    override val dictLocaleCode = localeCode

}
