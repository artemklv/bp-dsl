package com.example.bpdsl.server

import com.example.bpdsl.BaseNode
import com.example.bpdsl.LiteralValue
import com.example.bpdsl.SimpleExpressionNode
import com.example.bpdsl.SimpleLiteralNode
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
@JsonSubTypes(
        JsonSubTypes.Type(SimpleExpressionNode::class),
        JsonSubTypes.Type(SimpleLiteralNode::class)
)
interface BaseNodeMixIn

@WebMvcTest(GraphController::class)
class GraphControllerTest {

    @Autowired private lateinit var mockMvc: MockMvc

    @Autowired private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        objectMapper.addMixIn(BaseNode::class.java, BaseNodeMixIn::class.java)
    }

    @Test
    fun `getGraph returns initial graph`() {
        mockMvc.perform(get("/api/graph"))
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        // We could verify the JSON structure here, but for now just checking status and content
        // type is a good start.
        // The initial graph is hardcoded in the controller.
    }

    @Test
    fun `updateGraph updates the graph`() {
        val newGraph =
                SimpleExpressionNode(
                        children =
                                arrayOf(
                                        SimpleLiteralNode(LiteralValue("New")),
                                        SimpleLiteralNode(LiteralValue("Graph"))
                                )
                )

        mockMvc.perform(
                        post("/api/graph")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(newGraph))
                )
                .andExpect(status().isOk)

        // Verify the update by fetching it again
        mockMvc.perform(get("/api/graph"))
                .andExpect(status().isOk)
                .andExpect(content().json(objectMapper.writeValueAsString(newGraph)))
    }
}
