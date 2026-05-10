package ru.smart.identifier.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RestController

@Controller
@RequestMapping("/")
class RootController {

    @RequestMapping(method = [RequestMethod.GET])
    fun swaggerUi(): String {
        return "redirect:/swagger-ui.html";
    }

}


@RestController
@Tag(name = "Sample API")
class SampleController {

    @Operation(summary = "Get sample message")
    @GetMapping("/sample")
    fun getSample(): String = "Hello World"
}