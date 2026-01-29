package com.example.order.logic;

import com.example.order.rest.KitchenOrderItemEvent;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class KitchenOrderItemBroadcaster {

    private final BroadcastProcessor<KitchenOrderItemEvent> processor =
            BroadcastProcessor.create();

    public void publish(KitchenOrderItemEvent event) {
        processor.onNext(event);
    }

    public Multi<KitchenOrderItemEvent> stream() {
        return processor
                .onOverflow().buffer(256)
                .runSubscriptionOn(Infrastructure.getDefaultExecutor());
    }
}
