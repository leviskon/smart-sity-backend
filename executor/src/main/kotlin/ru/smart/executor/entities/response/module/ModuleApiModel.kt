package ru.smart.executor.entities.response.module

import io.swagger.v3.oas.annotations.media.Schema

data class ModuleApiModel(

    @Schema(description = "Module fullName", required = true)
    val displayName: String,

    @Schema(description = "Module code", required = true)
    val moduleCode: String

) {
    override fun toString(): String {
        return "ModuleApiModel(displayName='$displayName', moduleCode='$moduleCode')"
    }
}

