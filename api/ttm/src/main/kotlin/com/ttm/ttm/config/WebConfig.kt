package com.ttm.ttm.config

import com.ttm.ttm.repositories.UserRepository
import com.ttm.ttm.resolvers.CurrentUserArgumentResolver
import com.ttm.ttm.utils.Parser
import org.springframework.context.annotation.Configuration
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(
    private val userRepository: UserRepository,
    private val parser: Parser,
): WebMvcConfigurer {
    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver?>) {
        resolvers.add(
            CurrentUserArgumentResolver(userRepository, parser)
        )
    }
}
