package com.experience.demo.client;

import com.experience.demo.dto.GorestUserResponse;
import com.experience.demo.exception.SupportServiceException;
import com.experience.demo.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class GorestUserClient {

    private final WebClient gorestWebClient;

    public Mono<GorestUserResponse> findById(Long userId) {
        return gorestWebClient.get()
                .uri("/users/{id}", userId)
                .retrieve()
                .bodyToMono(GorestUserResponse.class)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return new UserNotFoundException("We could not find information about your user");
                    }
                    return new SupportServiceException("gorest call failed: " + ex.getStatusCode());
                });
    }
}
