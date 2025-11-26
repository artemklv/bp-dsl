package com.example.bpdsl.server

import com.example.bpdsl.BaseNode
import com.example.bpdsl.SimpleExpressionNode
import com.example.bpdsl.SimpleLiteralNode
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder

@Configuration
class JacksonConfig {

    @Bean
    fun objectMapper(builder: Jackson2ObjectMapperBuilder): ObjectMapper {
        val objectMapper = builder.build<ObjectMapper>()
        objectMapper.addMixIn(BaseNode::class.java, BaseNodeMixin::class.java)
        return objectMapper
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
    @JsonSubTypes(
            JsonSubTypes.Type(value = SimpleExpressionNode::class),
            JsonSubTypes.Type(value = SimpleLiteralNode::class)
    )
    interface BaseNodeMixin
}
