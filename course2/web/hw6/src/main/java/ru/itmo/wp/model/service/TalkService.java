package ru.itmo.wp.model.service;

import com.google.common.base.Strings;
import ru.itmo.wp.model.domain.Talk;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.dto.SendTalkDto;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.TalkRepository;
import java.util.function.Predicate;

import java.util.*;

public class TalkService {
    private final TalkRepository talkRepository;
    private final UserService userService;

    public TalkService(TalkRepository talkRepository, UserService userService) {
        this.talkRepository = talkRepository;
        this.userService = userService;
    }

    public void send(Talk talk) {
        talkRepository.save(talk);
    }

    public void sendMessage(long sourceUserId, SendTalkDto sendTalkDto) throws ValidationException {
        Map<Predicate<SendTalkDto>, String> validators = new LinkedHashMap<>();

        validators.put(dto -> Strings.isNullOrEmpty(dto.getTargetUserId()), "Target user is required");
        validators.put(dto -> !Strings.isNullOrEmpty(dto.getTargetUserId()) && !isValidLong(dto.getTargetUserId()),
                "Invalid target user");
        validators.put(dto -> {
            Long targetUserId = convertToLong(dto.getTargetUserId());
            return targetUserId != null && targetUserId == sourceUserId;
        }, "You can't send message to yourself");
        validators.put(dto -> {
            Long targetUserId = convertToLong(dto.getTargetUserId());
            return targetUserId != null && userService.findAll().stream().noneMatch(u -> u.getId() == targetUserId);
        }, "Target user not found");
        validators.put(dto -> Strings.isNullOrEmpty(dto.getText()), "Message text is required");
        validators.put(dto -> !Strings.isNullOrEmpty(dto.getText()) && dto.getText().trim().isEmpty(),
                "Message text is required");

        for (Map.Entry<Predicate<SendTalkDto>, String> validator : validators.entrySet()) {
            if (validator.getKey().test(sendTalkDto)) {
                throw new ValidationException(validator.getValue());
            }
        }

        long targetUserId = Long.parseLong(sendTalkDto.getTargetUserId());
        String trimmedText = sendTalkDto.getText().trim();

        Talk talk = new Talk();
        talk.setSourceUserId(sourceUserId);
        talk.setTargetUserId(targetUserId);
        talk.setText(trimmedText);

        talkRepository.save(talk);
    }

    private boolean isValidLong(String value) {
        if (Strings.isNullOrEmpty(value)) {
            return false;
        }
        try {
            Long.parseLong(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private Long convertToLong(String value) {
        if (Strings.isNullOrEmpty(value)) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public List<Talk> findAllByUserId(long userId) {
        List<Talk> talks = talkRepository.findByUserInvolved(userId);

        if (talks.isEmpty()) {
            return talks;
        }

        Set<Long> userIds = new HashSet<>();
        for (Talk talk : talks) {
            userIds.add(talk.getSourceUserId());
            userIds.add(talk.getTargetUserId());
        }

        List<User> users = userService.findByIds(new ArrayList<>(userIds));
        Map<Long, User> loadedUsers = new HashMap<>();
        for (User user : users) {
            loadedUsers.put(user.getId(), user);
        }

        for (Talk talk : talks) {
            talk.setSourceUser(loadedUsers.get(talk.getSourceUserId()));
            talk.setTargetUser(loadedUsers.get(talk.getTargetUserId()));
        }

        return talks;
    }
}