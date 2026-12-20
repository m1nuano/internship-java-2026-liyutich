package com.demo.senla.notification.feign;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

public class NotificationErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        HttpStatusCode status = HttpStatusCode.valueOf(response.status());
        if (status.is4xxClientError()) {
            return new HttpClientErrorException(status, "Notification request rejected");
        }
        if (status.is5xxServerError()) {
            return new HttpServerErrorException(status, "Notification service failed");
        }
        return defaultDecoder.decode(methodKey, response);
    }
}
