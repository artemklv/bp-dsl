package com.example.bpdsl.server

import com.example.bpdsl.*
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/graph")
@CrossOrigin(origins = ["*"]) // Allow all origins for development
class GraphController {

    // Mock store
    private var root: BaseNode =
            SimpleExpressionNode(
                    children =
                            arrayOf(
                                    SimpleLiteralNode(LiteralValue("Hello")),
                                    SimpleLiteralNode(LiteralValue("World"))
                            )
            )

    @GetMapping
    fun getGraph(): BaseNode {
        return root
    }

    @PostMapping
    fun updateGraph(@RequestBody newGraph: SimpleExpressionNode) {
        // In a real app, we'd need proper polymorphic deserialization configuration
        // For this mock, we accept SimpleExpressionNode
        root = newGraph
    }
}
