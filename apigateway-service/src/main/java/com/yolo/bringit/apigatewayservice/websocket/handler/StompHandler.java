package com.yolo.bringit.apigatewayservice.websocket.handler;

import org.springframework.messaging.support.ChannelInterceptor;

//@Component
//@RequiredArgsConstructor
public class StompHandler implements ChannelInterceptor {

/*    @Value("${app.jwt.secret}")
    private String key;

    private final TokenProvider tokenProvider;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        final StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (StompCommand.CONNECT == accessor.getCommand()) {
            // connect 요청시 토큰 유효성 검증
            String bearerToken = accessor.getFirstNativeHeader("Authorization");

            if (StringUtils.hasText(bearerToken) && !bearerToken.equalsIgnoreCase("null")) {
                String token = bearerToken.replace("Bearer ", "");

                if (!tokenProvider.validateToken(token)) {
                    throw new IllegalArgumentException("유효하지 않은 토큰입니다.");
                }
            }

        }

        return message;
    }*/
}
