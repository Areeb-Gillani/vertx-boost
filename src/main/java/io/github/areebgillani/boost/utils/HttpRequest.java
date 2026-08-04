package io.github.areebgillani.boost.utils;

import io.vertx.core.Future;
import io.vertx.core.eventbus.Message;
import io.vertx.ext.web.RoutingContext;

public class HttpRequest {
    RoutingContext routingContext;

    public HttpRequest(RoutingContext routingContext) {
        this.routingContext = routingContext;
    }

    public RoutingContext getRoutingContext() {
        return routingContext;
    }

    /**
     * Writes an EventBus reply as the HTTP JSON response, or fails the
     * routing context if the reply future completes with an error.
     */
    public void reply(Future<Message<Object>> reply) {
        reply.onSuccess(message -> routingContext.json(message.body()))
                .onFailure(routingContext::fail);
    }
}
