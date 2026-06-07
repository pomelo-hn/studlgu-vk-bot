package com.studlgu.vkbot.service.handler.callback.impl;

import com.studlgu.vkbot.model.CallbackMessage;
import com.studlgu.vkbot.model.CallbackObject;
import com.studlgu.vkbot.model.CallbackRequest;
import com.studlgu.vkbot.service.handler.utils.CanteenTextRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CanteenTextInputHandlerTest {

    @Test
    void handleStoresTextAndClearsStateForEditor() throws Exception {
        TestContext ctx = context();
        when(ctx.roleIdentifier.hasEditorRights(ctx.vkApiClient, ctx.userActor)).thenReturn(true);

        ctx.handler.handle(messageRequest(ctx.userId, "  Суп\nКаша  "));

        verify(ctx.repository).replace("  Суп\nКаша  ");
        assertThat(ctx.userStateCache.getState(ctx.userId)).isEmpty();
    }

    @Test
    void handleKeepsStateWhenEditorSendsBlankText() throws Exception {
        TestContext ctx = context();
        when(ctx.roleIdentifier.hasEditorRights(ctx.vkApiClient, ctx.userActor)).thenReturn(true);

        ctx.handler.handle(messageRequest(ctx.userId, "   "));

        verify(ctx.repository, never()).replace(org.mockito.ArgumentMatchers.anyString());
        assertThat(ctx.userStateCache.getState(ctx.userId)).contains(UserState.AWAITING_CANTEEN_TEXT);
    }

    private TestContext context() {
        long userId = 123L;
        UserActor userActor = new UserActor(userId, "token");
        VkApiClient vkApiClient = mock(VkApiClient.class, RETURNS_DEEP_STUBS);
        VkActorFactory actorFactory = mock(VkActorFactory.class);
        RoleIdentifier roleIdentifier = mock(RoleIdentifier.class);
        UserStateCache userStateCache = new UserStateCache();
        CanteenTextRepository repository = mock(CanteenTextRepository.class);
        userStateCache.setState(userId, UserState.AWAITING_CANTEEN_TEXT);
        when(actorFactory.create(userId)).thenReturn(userActor);
        CanteenTextInputHandler handler = new CanteenTextInputHandler(
                vkApiClient,
                actorFactory,
                roleIdentifier,
                userStateCache,
                repository
        );
        return new TestContext(
                userId,
                userActor,
                vkApiClient,
                roleIdentifier,
                userStateCache,
                repository,
                handler
        );
    }

    private CallbackRequest messageRequest(long userId, String text) {
        CallbackMessage message = new CallbackMessage();
        message.setFromId(userId);
        message.setText(text);

        CallbackObject object = new CallbackObject();
        object.setMessage(message);

        CallbackRequest request = new CallbackRequest();
        request.setType("message_new");
        request.setObject(object);
        return request;
    }

    private record TestContext(
            long userId,
            UserActor userActor,
            VkApiClient vkApiClient,
            RoleIdentifier roleIdentifier,
            UserStateCache userStateCache,
            CanteenTextRepository repository,
            CanteenTextInputHandler handler
    ) {}
}
