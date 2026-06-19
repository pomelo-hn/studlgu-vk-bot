package com.studlgu.vkbot.service.handler.command.impl;

import com.studlgu.vkbot.model.CallbackMessage;
import com.studlgu.vkbot.model.CallbackObject;
import com.studlgu.vkbot.model.CallbackRequest;
import com.studlgu.vkbot.service.handler.command.CommandType;
import com.studlgu.vkbot.service.handler.utils.RoleIdentifier;
import com.studlgu.vkbot.service.handler.utils.UserState;
import com.studlgu.vkbot.service.handler.utils.UserStateCache;
import com.studlgu.vkbot.service.handler.utils.VkActorFactory;
import com.vk.api.sdk.client.VkApiClient;
import com.vk.api.sdk.client.actors.UserActor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CanteenTextEditCommandHandlerTest {

    @Test
    void getTypeReturnsCanteenTextEdit() {
        CanteenTextEditCommandHandler handler = new CanteenTextEditCommandHandler(
                mock(VkApiClient.class, RETURNS_DEEP_STUBS),
                mock(VkActorFactory.class),
                mock(RoleIdentifier.class),
                new UserStateCache()
        );

        assertThat(handler.getType()).isEqualTo(CommandType.CANTEEN_TEXT_EDIT);
    }

    @Test
    void handleSetsInputStateForEditor() throws Exception {
        long userId = 123L;
        UserActor userActor = new UserActor(userId, "token");
        VkApiClient vkApiClient = mock(VkApiClient.class, RETURNS_DEEP_STUBS);
        VkActorFactory actorFactory = mock(VkActorFactory.class);
        RoleIdentifier roleIdentifier = mock(RoleIdentifier.class);
        UserStateCache userStateCache = new UserStateCache();
        when(actorFactory.create(userId)).thenReturn(userActor);
        when(roleIdentifier.hasEditorRights(vkApiClient, userActor)).thenReturn(true);
        CanteenTextEditCommandHandler handler = new CanteenTextEditCommandHandler(
                vkApiClient,
                actorFactory,
                roleIdentifier,
                userStateCache
        );

        handler.handle(messageRequest(userId));

        assertThat(userStateCache.getState(userId)).contains(UserState.AWAITING_CANTEEN_TEXT);
    }

    private CallbackRequest messageRequest(long userId) {
        CallbackMessage message = new CallbackMessage();
        message.setFromId(userId);

        CallbackObject object = new CallbackObject();
        object.setMessage(message);

        CallbackRequest request = new CallbackRequest();
        request.setType("message_new");
        request.setObject(object);
        return request;
    }
}
