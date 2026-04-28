package com.sisyphe.framework.event

data class RealNameAuthorizationEvent(var eventType: RealNameAuthorizationEventType) {

    enum class RealNameAuthorizationEventType {
        CREATE,
        QUERY,
        UPDATE,
        DELETE
    }
}