package com.cosmosboard.gohealth.event;

import com.cosmosboard.gohealth.entity.User;
import org.springframework.context.ApplicationEvent;

public class UserEmailActivationSendEvent extends ApplicationEvent {
    private final User user;

    public UserEmailActivationSendEvent(Object source, User user) {
        super(source);
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}
