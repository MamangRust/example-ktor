package com.sanedge.exception

open class AppException(message: String) : RuntimeException(message)

class NotFoundError(message: String) : AppException(message)
class ValidationError(message: String) : AppException(message)