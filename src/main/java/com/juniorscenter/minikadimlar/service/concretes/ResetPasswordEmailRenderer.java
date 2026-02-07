package com.juniorscenter.minikadimlar.service.concretes;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class ResetPasswordEmailRenderer {

    private static final String LOGO_CONTENT_ID = "minikadimlar-logo";
    private static final String LOGO_CLASSPATH_LOCATION = "templates/assets/logo.png";

    private final MessageSource messageSource;

    public ResetPasswordEmailRenderer(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String render(String link) throws IOException {
        Locale locale = LocaleContextHolder.getLocale();
        String template = readTemplate("templates/reset-password-email.html");

        return template
                .replace("__TITLE__", escapeHtml(msg("email.password.reset.subject", locale)))
                .replace("__HEADING__", escapeHtml(msg("email.password.reset.heading", locale)))
                .replace("__LINE_1__", escapeHtml(msg("email.password.reset.line1", locale)))
                .replace("__LINE_2__", escapeHtml(msg("email.password.reset.line2", locale)))
                .replace("__BUTTON_TEXT__", escapeHtml(msg("email.password.reset.button", locale)))
                .replace("__FOOTER__", escapeHtml(msg("email.password.reset.footer", locale)))
                .replace("__LINK__", escapeHtmlAttribute(link));
    }

    public String logoContentId() {
        return LOGO_CONTENT_ID;
    }

    public byte[] logoPngBytes() {
        try {
            ClassPathResource resource = new ClassPathResource(LOGO_CLASSPATH_LOCATION);
            return resource.getInputStream().readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read reset password email logo from classpath: " + LOGO_CLASSPATH_LOCATION, e);
        }
    }

    public String logoPngContentType() {
        return "image/png";
    }

    private String msg(String key, Locale locale) {
        return messageSource.getMessage(key, null, locale);
    }

    private String readTemplate(String classpathLocation) throws IOException {
        ClassPathResource resource = new ClassPathResource(classpathLocation);
        byte[] bytes = resource.getInputStream().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeHtmlAttribute(String s) {
        return escapeHtml(s);
    }
}
