package com.juniorscenter.minikadimlar.service.concretes;

import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class ResetPasswordLinkPageRenderer {

    private final MessageSource messageSource;

    public ResetPasswordLinkPageRenderer(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String render(Locale locale) throws IOException {
        ClassPathResource resource = new ClassPathResource("static/reset-password-link.html");
        String html = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);

        html = html.replace("__LANG__", locale.getLanguage());
        html = html.replace("__PAGE_TITLE__", msg("resetPassword.page.title", locale));
        html = html.replace("__HEADING__", msg("resetPassword.page.heading", locale));
        html = html.replace("__OPENING_MESSAGE__", msg("resetPassword.page.openingMessage", locale));
        html = html.replace("__OPEN_APP_BUTTON__", msg("resetPassword.page.openAppButton", locale));
        html = html.replace("__FALLBACK_QUESTION__", msg("resetPassword.page.fallbackQuestion", locale));
        html = html.replace("__FALLBACK_HINT__", msg("resetPassword.page.fallbackHint", locale));
        html = html.replace("__APP_NOT_OPENED__", escapeJsSingleQuoted(msg("resetPassword.page.appNotOpened", locale)));
        html = html.replace("__INVALID_LINK__", escapeJsSingleQuoted(msg("resetPassword.page.invalidLink", locale)));
        html = html.replace("__EXPIRED_MESSAGE__", escapeJsSingleQuoted(msg("resetPassword.page.expiredMessage", locale)));
        html = html.replace("__EXPIRED_HINT__", escapeJsSingleQuoted(msg("resetPassword.page.expiredHint", locale)));

        return html;
    }

    private String escapeJsSingleQuoted(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private String msg(String key, Locale locale) {
        try {
            return messageSource.getMessage(key, null, locale);
        } catch (NoSuchMessageException ex) {
            try {
                return messageSource.getMessage(key, null, Locale.ENGLISH);
            } catch (NoSuchMessageException ex2) {
                return key;
            }
        }
    }
}
