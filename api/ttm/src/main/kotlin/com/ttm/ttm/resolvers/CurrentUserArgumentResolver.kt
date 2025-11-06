package com.ttm.ttm.resolvers

import com.ttm.ttm.annotations.CurrentActiveUser
import org.springframework.core.MethodParameter
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import org.springframework.web.server.ResponseStatusException
import com.ttm.ttm.repositories.UserRepository
import com.ttm.ttm.models.User
import com.ttm.ttm.utils.Parser

class CurrentUserArgumentResolver(
    private val userRepository: UserRepository,
    private val parser: Parser
) : HandlerMethodArgumentResolver {

    override fun supportsParameter(p: MethodParameter): Boolean =
        p.hasParameterAnnotation(CurrentActiveUser::class.java) &&
                p.parameterType == User::class.java

    override fun resolveArgument(
        p: MethodParameter, mav: ModelAndViewContainer?, req: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Any {
        val auth = SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        val userId = auth.principal as String
        return userRepository.findById(parser.parseId(userId)).orElseThrow {
            ResponseStatusException(HttpStatus.UNAUTHORIZED)
        }
    }
}
