package com.studlgu.vkbot.service.handler.command.impl;

import com.studlgu.vkbot.model.CallbackMessage;
import com.studlgu.vkbot.model.CallbackObject;
import com.studlgu.vkbot.model.CallbackRequest;
import com.studlgu.vkbot.service.handler.command.CommandType;
import com.studlgu.vkbot.service.handler.utils.CanteenTextRepository;
import com.studlgu.vkbot.service.handler.utils.RoleIdentifier;
import com.studlgu.vkbot.service.handler.utils.VkActorFactory;
import com.vk.api.sdk.client.VkApiClient;
import com.vk.api.sdk.client.actors.UserActor;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CanteenTextCommandHandlerTest {

    @Test
    void getTypeReturnsCanteenText() {
        CanteenTextCommandHandler handler = new CanteenTextCommandHandler(
                mock(VkApiClient.class, RETURNS_DEEP_STUBS),
                mock(VkActorFactory.class),
                mock(RoleIdentifier.class),
                mock(CanteenTextRepository.class)
        );

        assertThat(handler.getType()).isEqualTo(CommandType.CANTEEN_TEXT);
    }

    @Test
    void handleSendsStoredTextToUser() throws Exception {
        long userId = 123L;
        UserActor userActor = new UserActor(userId, "token");
        VkApiClient vkApiClient = mock(VkApiClient.class, RETURNS_DEEP_STUBS);
        VkActorFactory actorFactory = mock(VkActorFactory.class);
        RoleIdentifier roleIdentifier = mock(RoleIdentifier.class);
        CanteenTextRepository repository = mock(CanteenTextRepository.class);
        when(actorFactory.create(userId)).thenReturn(userActor);
        when(roleIdentifier.hasEditorRights(vkApiClient, userActor)).thenReturn(false);
        when(repository.findText()).thenReturn(Optional.of("Суп\nКаша"));
        CanteenTextCommandHandler handler = new CanteenTextCommandHandler(
                vkApiClient,
                actorFactory,
                roleIdentifier,
                repository
        );

        handler.handle(messageRequest(userId));

        verify(vkApiClient.messages().sendDeprecated(userActor))
                .message(contains("Суп\nКаша"));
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
