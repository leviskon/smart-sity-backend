@file:Suppress("ClassName")
package buildsrc

object MobileDependencies {

    const val common = ":common"
    const val common_api = ":common_api"
    const val common_domain = ":common_domain"

    object permissions {
        const val permissions = ":permissions:permissions"
        const val permissions_api = ":permissions:permissions_api"
    }

    const val jwt_authentication = ":jwt_authentication"
    const val executor = ":executor"
    const val identifier = ":identifier"
    const val mailer = ":mailer"

    const val common_proto = ":proto:common_proto"
    const val executor_proto = ":proto:executor_proto"
    const val identifier_proto = ":proto:identifier_proto"
    const val file_storage_proto = ":proto:file_storage_proto"

}
